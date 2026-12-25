package com.obinot.app.data

import com.obinot.app.data.providers.PlatformLock
import com.obinot.app.data.providers.platformHttpClientEngine
import com.obinot.app.data.providers.providerLogDebug
import com.obinot.app.data.providers.providerLogWarn
import com.obinot.app.data.providers.synchronized
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.readRawBytes
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

/**
 * Imagen derivada de una nota, obtenida desde la API pública de Wikipedia /
 * Wikimedia Commons. Nunca se persiste en Room ni en `.binot`/`.binotbak`:
 * es contenido efímero cacheado en memoria + caché de imágenes de Coil.
 *
 * Vive en commonMain: la red usa Ktor (engine por plataforma) y el JSON se
 * parsea con kotlinx.serialization.
 */
@Serializable
data class NoteImage(
    val id: String,
    val thumbUrl: String,
    val fullUrl: String,
    val pageUrl: String,
    val caption: String,
    val author: String,
    val license: String,
    val width: Int,
    val height: Int
)

/**
 * Plan de búsqueda derivado de una nota (todo local, sin red):
 *
 * @property exactTitle título limpio de la nota para intentar el lookup exacto
 *   del artículo (`titles=...`). Es la señal más fuerte: una nota llamada
 *   "Fotosíntesis" resuelve directamente el artículo Fotosíntesis.
 * @property contentQuery frase inicial del resumen (contexto real de la nota),
 *   usada como consulta de búsqueda de artículos cuando el título no resuelve.
 *   Incluir el contexto evita ambigüedades como "reproducción" → chinches.
 * @property keywordQuery frase de palabras clave extraídas localmente
 *   (bigramas/trigramas incluidos) para la búsqueda de archivos de respaldo.
 */
internal data class SearchPlan(
    val exactTitle: String?,
    val contentQuery: String?,
    val keywordQuery: String?,
    val keywords: List<String> = emptyList()
) {
    val isEmpty: Boolean get() = exactTitle == null && contentQuery == null && keywordQuery == null

    fun cacheKey(): String = listOf(exactTitle, contentQuery, keywordQuery)
        .joinToString("\u0001") { it ?: "" }

    /** Términos para bonificar imágenes cuyo título/descripción los menciona. */
    fun matchTerms(): List<String> =
        (keywordQuery ?: contentQuery ?: exactTitle ?: "")
            .lowercase()
            .split(' ')
            .filter { it.length >= 3 }
            .distinct()
}

/** Artículo de Wikipedia resuelto, con el nombre de su imagen principal (pageimage). */
internal data class ArticleHit(
    val title: String,
    val leadImage: String?
)

object NoteImagesRepository {

    const val USER_AGENT = "Obinot/3.2 (Android & iOS; https://github.com/LexicoON/Obinot)"
    private const val TAG = "NoteImagesRepository"
    private const val MAX_RESULTS = 8
    private const val MAX_KEYWORDS = 5
    private const val MAX_KEYWORD_TOKENS = 6
    private const val MAX_PHRASE_WORDS = 3
    private const val MAX_ARTICLES = 3
    /** Artículos cuya galería completa se examina (además de su imagen principal). */
    private const val MAX_ARTICLE_SCAN = 2
    private const val MAX_IMAGES_PER_ARTICLE = 24
    /** Con esta cantidad de imágenes ya no hace falta buscar más artículos. */
    private const val ENOUGH_IMAGES = 3
    private const val MAX_RESULTS_PER_KEYWORD = 10
    private const val MAX_CACHE_ENTRIES = 32
    private const val MIN_WIDTH = 320
    private const val MIN_HEIGHT = 200
    private const val SUMMARY_KEYWORD_CHARS = 1200
    private const val MAX_CONTENT_QUERY_WORDS = 10
    private const val MAX_CONTENT_QUERY_CHARS = 120
    private const val MIN_CLAUSE_CHARS = 8
    private const val MAX_TITLE_WORDS = 8
    private const val HEADING_LIMIT = 16
    private const val BOLD_LIMIT = 16

    private val client: HttpClient by lazy {
        HttpClient(platformHttpClientEngine()) {
            install(HttpTimeout) {
                requestTimeoutMillis = 8_000
                connectTimeoutMillis = 5_000
                socketTimeoutMillis = 8_000
            }
        }
    }

    private val json = Json { isLenient = true }

    /** LRU en memoria (access-order manual: `LinkedHashMap` de common no lo soporta). */
    private val cache = LinkedHashMap<String, List<NoteImage>>()
    private val cacheLock = PlatformLock()
    private val imageBytesLock = PlatformLock()
    private val imageBytesMemory = LinkedHashMap<String, ByteArray>()

    private fun putImageBytesInMemory(url: String, bytes: ByteArray) {
        imageBytesMemory.remove(url)
        imageBytesMemory[url] = bytes
        while (imageBytesMemory.size > 12) {
            val eldest = imageBytesMemory.keys.firstOrNull() ?: break
            imageBytesMemory.remove(eldest)
        }
    }

    /** Bytes ya cargados en memoria (para pintar sin parpadeo al recomponer). */
    fun cachedImageBytesSync(url: String): ByteArray? = imageBytesLock.synchronized {
        val bytes = imageBytesMemory.remove(url)
        if (bytes != null) imageBytesMemory[url] = bytes
        bytes
    }

    /**
     * Descarga la imagen con Ktor (mismo cliente/UA que la búsqueda, que ya
     * funciona) y la guarda en memoria + disco. Evita depender del fetcher de
     * red de Coil, que devolvía el recuadro gris en release.
     */
    suspend fun loadImageBytes(url: String): ByteArray? {
        cachedImageBytesSync(url)?.let { return it }
        val key = "img_${url.hashCode().toUInt().toString(16)}_${url.length}"
        com.obinot.core.platformImageCacheRead(key)?.let { bytes ->
            imageBytesLock.synchronized { putImageBytesInMemory(url, bytes) }
            return bytes
        }
        val bytes = download(url) ?: return null
        imageBytesLock.synchronized { putImageBytesInMemory(url, bytes) }
        com.obinot.core.platformImageCacheWrite(key, bytes)
        return bytes
    }

    private suspend fun diskMetaRead(key: String): List<NoteImage>? {
        return try {
            val bytes = com.obinot.core.platformImageCacheRead("meta_$key") ?: return null
            json.decodeFromString<List<NoteImage>>(bytes.decodeToString())
        } catch (_: Exception) { null }
    }

    private suspend fun diskMetaWrite(key: String, images: List<NoteImage>) {
        try {
            val text = json.encodeToString(images)
            com.obinot.core.platformImageCacheWrite("meta_$key", text.encodeToByteArray())
        } catch (_: Exception) { }
    }

    private fun cacheGet(key: String): List<NoteImage>? = cacheLock.synchronized {
        val value = cache.remove(key)
        if (value != null) cache[key] = value
        value
    }

    private fun cachePut(key: String, value: List<NoteImage>) = cacheLock.synchronized {
        cache.remove(key)
        cache[key] = value
        while (cache.size > MAX_CACHE_ENTRIES) {
            val eldest = cache.keys.firstOrNull() ?: break
            cache.remove(eldest)
        }
    }

    private val BINOT_META_REGEX = Regex("<!--BINOT_META:.*?-->")
    private val BINOT_META_CONTENT_REGEX = Regex("<!--BINOT_META:([^>]*?)-->")
    private val NON_WORD_REGEX = Regex("[^\\p{L}\\p{N}\\s]+")
    private val WHITESPACE_REGEX = Regex("\\s+")
    private val HTML_TAG_REGEX = Regex("<[^>]*>")
    private val NUMERIC_ENTITY_REGEX = Regex("&#(?:x([0-9a-fA-F]+)|([0-9]+));")
    private val MD_HEADING_PREFIX_REGEX = Regex("^#{1,6}\\s+")
    private val MD_LIST_PREFIX_REGEX = Regex("^(?:[-*+·]\\s+|>\\s*|\\d+\\.\\s+)")
    private val MD_CODE_FENCE_REGEX = Regex("```[\\s\\S]*?```")
    private val MD_LINK_REGEX = Regex("\\[([^\\]]+)]\\([^)]*\\)")
    private val URL_REGEX = Regex("https?://\\S+|www\\.\\S+", RegexOption.IGNORE_CASE)
    private val BOLD_REGEX = Regex("\\*\\*([^*]+)\\*\\*|__([^_]+)__")
    private val WORD_REGEX = Regex("[\\p{L}][\\p{L}\\p{N}]*")

    /**
     * Palabras vacías (artículos, preposiciones, conectores) y términos
     * estructurales típicos de un resumen. No aportan nada a una búsqueda de
     * imágenes y contaminan los resultados de Wikipedia/Commons.
     */
    private val KEYWORD_STOP_WORDS = setOf(
        // Inglés
        "the", "and", "for", "that", "this", "with", "from", "into", "onto", "about", "over",
        "under", "between", "through", "during", "before", "after", "above", "below", "such",
        "than", "then", "them", "they", "their", "there", "these", "those", "have", "has",
        "had", "was", "were", "are", "is", "be", "been", "being", "can", "could", "should",
        "would", "will", "shall", "may", "might", "must", "not", "but", "also", "more", "most",
        "some", "any", "all", "each", "every", "other", "another", "using", "used", "use",
        "uses", "via", "per", "its", "it", "as", "at", "by", "in", "of", "on", "or", "to",
        "an", "we", "you", "your", "our", "us", "he", "she", "his", "her", "who", "whom",
        "which", "what", "when", "where", "why", "how",
        // Español
        "que", "qué", "los", "las", "una", "unos", "unas", "del", "por", "para", "con", "sin",
        "como", "cómo", "más", "mas", "pero", "este", "esta", "estos", "estas", "ese", "esa",
        "esos", "esas", "sus", "son", "fue", "fueron", "ser", "han", "hay", "cada", "todo",
        "toda", "todos", "todas", "entre", "sobre", "desde", "hasta", "cuando", "cuándo",
        "donde", "dónde", "porque", "sino", "también", "tambien", "según", "segun", "hace",
        "puede", "pueden", "debe", "deben", "tiene", "tienen", "mediante", "través", "traves",
        "otro", "otra", "otros", "otras", "muy", "nos", "les", "ello", "ellos", "ellas",
        // Portugués
        "os", "as", "um", "uma", "uns", "umas", "de", "do", "da", "dos", "das", "e", "é",
        "em", "no", "na", "nos", "nas", "com", "ao", "aos", "à", "às", "se", "seu", "sua",
        // Francés
        "le", "la", "les", "des", "du", "et", "est", "pour", "dans", "avec", "sur", "par",
        "au", "aux", "ce", "cette", "ces", "qui", "dont", "où", "une", "un",
        // Alemán
        "der", "die", "das", "den", "dem", "ein", "eine", "einen", "einem", "einer", "und",
        "ist", "für", "mit", "von", "zu", "im", "auf", "aus", "als", "auch", "nicht",
        // Italiano
        "il", "lo", "gli", "di", "del", "della", "dei", "delle", "è", "per", "con", "da",
        "che",
        // Estructura de notas/resúmenes
        "summary", "resumen", "introduction", "introduccion", "introducción", "conclusion",
        "conclusión", "conclusiones", "overview", "example", "examples", "ejemplo", "ejemplos",
        "note", "notes", "nota", "notas", "point", "points", "punto", "puntos", "key", "clave",
        "claves", "main", "principal", "principales", "important", "importante", "importantes",
        "concept", "concepts", "concepto", "conceptos", "definition", "definicion", "definición",
        "characteristic", "characteristics", "caracteristica", "caracteristicas",
        "característica", "características", "advantage", "advantages", "ventaja", "ventajas",
        "disadvantage", "disadvantages", "desventaja", "desventajas", "application",
        "applications", "aplicacion", "aplicación", "aplicaciones", "function", "functions",
        "funcion", "función", "funciones", "type", "types", "tipo", "tipos", "process",
        "processes", "proceso", "procesos", "section", "seccion", "sección"
    )

    private val SUPPORTED_WIKI_LANGUAGES = setOf(
        "en", "es", "de", "fr", "pt", "it", "ja", "ko", "zh", "ar", "ru",
        "hi", "bn", "ur", "tr", "vi", "th", "nl", "pl", "sv", "ms", "id"
    )

    private val LANGUAGE_NAMES = mapOf(
        "english" to "en", "spanish" to "es", "german" to "de", "french" to "fr",
        "portuguese" to "pt", "italian" to "it", "japanese" to "ja", "korean" to "ko",
        "russian" to "ru", "arabic" to "ar", "hindi" to "hi", "turkish" to "tr",
        "vietnamese" to "vi", "thai" to "th", "dutch" to "nl", "polish" to "pl",
        "swedish" to "sv", "malay" to "ms", "indonesia" to "id"
    )

    private val UNWANTED_TITLE_KEYWORDS = listOf(
        "logo", "icon", "flag", "symbol", "question_book", "ambox", "edit-",
        "disambig", "padlock", "commons-", "wiki-letter", "sound-icon", "folder"
    )

    /** true si hay al menos una consulta útil (título, labels o resumen). */
    fun canSearch(title: String, labels: List<String>, summary: String): Boolean =
        !buildSearchPlan(title, labels, summary).isEmpty

    private fun noteKey(lang: String, plan: SearchPlan): String =
        "$lang|note|" + plan.cacheKey()

    private fun keywordKey(lang: String, query: String): String =
        "$lang|kw|${query.lowercase()}"

    /** Devuelve el resultado ya cacheado en memoria para esta nota, si existe. */
    fun cached(
        title: String,
        labels: List<String>,
        summary: String,
        language: String
    ): List<NoteImage>? {
        val plan = buildSearchPlan(title, labels, summary)
        if (plan.isEmpty) return null
        for (lang in candidateLanguages(language)) {
            cacheGet(noteKey(lang, plan))?.let { return it }
        }
        cacheGet(noteKey("openverse", plan))?.let { return it }
        cacheGet(noteKey("commons", plan))?.let { return it }
        cacheGet(noteKey("artic", plan))?.let { return it }
        return null
    }

    private fun candidateLanguages(language: String): List<String> =
        listOf(mapToWikiLanguage(language), "en").distinct()

    /**
     * Busca imágenes relacionadas con la nota.
     *
     * Estrategia (3-4 requests por idioma, contra 5-10 del motor anterior):
     *
     * 1. Resolver artículos de Wikipedia (namespace 0) en vez de buscar
     *    directamente archivos por palabra suelta. Ese era el fallo de fondo:
     *    `reproducción` en el namespace File devuelve reproducciones de arte o
     *    de chinches, sin contexto.
     *    - Primero se intenta el artículo con el título exacto de la nota
     *      ("Fotosíntesis" → artículo Fotosíntesis).
     *    - Si no existe (o da pocas imágenes), se busca con la primera
     *      cláusula del resumen, que aporta contexto ("Los hongos se
     *      reproducen mediante esporas" → artículo Fungi).
     * 2. Tomar la imagen principal (`pageimage`) de cada artículo, que es la
     *    elegida por los editores para representar el tema. De la galería del
     *    artículo solo se agregan imágenes cuyo título o descripción menciona
     *    términos de la nota (evita ejemplos tangenciales como una radiografía
     *    de artritis reumatoide en una nota de inmunología).
     * 3. Fallback: si no hubo imágenes, búsqueda clásica de archivos con las
     *    palabras clave locales (ahora frases de varias palabras).
     *
     * Nunca lanza: si no hay red o la API falla devuelve lista vacía y la UI
     * oculta el carrusel.
     */
    suspend fun fetch(
        title: String,
        labels: List<String>,
        summary: String,
        language: String
    ): List<NoteImage> {
        val plan = buildSearchPlan(title, labels, summary)
        if (plan.isEmpty) return emptyList()

        for (lang in candidateLanguages(language)) {
            val noteCacheKey = noteKey(lang, plan)
            cacheGet(noteCacheKey)?.let { return it }
            // Caché de metadatos en disco: permite reconstruir el carrusel offline
            // aunque la app se haya cerrado (las imágenes ya están en disco).
            diskMetaRead(noteCacheKey)?.let { cached ->
                cachePut(noteCacheKey, cached)
                return cached
            }

            val images = searchLanguage(lang, plan)
            if (images.isNotEmpty()) {
                cachePut(noteCacheKey, images)
                diskMetaWrite(noteCacheKey, images)
                return images
            }
        }
        val primaryDiskKey = noteKey(candidateLanguages(language).first(), plan)
        // Proveedor extra: Openverse (imágenes CC de múltiples fuentes) cuando
        // Wikipedia/Wikimedia no tienen nada relevante.
        val openverseKey = noteKey("openverse", plan)
        cacheGet(openverseKey)?.let { return it }
        diskMetaRead(openverseKey)?.let { cachePut(openverseKey, it); diskMetaWrite(primaryDiskKey, it); return it }
        val extra = searchOpenverse(plan)
        if (extra.isNotEmpty()) {
            cachePut(openverseKey, extra)
            diskMetaWrite(openverseKey, extra)
            diskMetaWrite(primaryDiskKey, extra)
            return extra
        }
        // Proveedor extra 2: búsqueda directa en Wikimedia Commons (archivos de todos los wikis).
        val commonsKey = noteKey("commons", plan)
        cacheGet(commonsKey)?.let { return it }
        diskMetaRead(commonsKey)?.let { cachePut(commonsKey, it); diskMetaWrite(primaryDiskKey, it); return it }
        val commons = searchCommons(plan)
        if (commons.isNotEmpty()) {
            cachePut(commonsKey, commons)
            diskMetaWrite(commonsKey, commons)
            diskMetaWrite(primaryDiskKey, commons)
            return commons
        }
        // Proveedor extra 3: Art Institute of Chicago (obras en dominio público, CC0).
        val articKey = noteKey("artic", plan)
        cacheGet(articKey)?.let { return it }
        diskMetaRead(articKey)?.let { cachePut(articKey, it); diskMetaWrite(primaryDiskKey, it); return it }
        val artic = searchArtInstitute(plan)
        if (artic.isNotEmpty()) {
            cachePut(articKey, artic)
            diskMetaWrite(articKey, artic)
            diskMetaWrite(primaryDiskKey, artic)
        }
        return artic
    }

    private fun providerQuery(plan: SearchPlan): String? =
        plan.keywords.take(3).joinToString(" ").takeIf { it.isNotBlank() }
            ?: plan.keywordQuery ?: plan.exactTitle

    /** Wikimedia Commons: búsqueda de archivos bitmap con filtro por términos de la nota. */
    private suspend fun searchCommons(plan: SearchPlan): List<NoteImage> {
        val query = providerQuery(plan) ?: return emptyList()
        val terms = planTerms(plan)
        val body = try {
            val response = client.get("https://commons.wikimedia.org/w/api.php") {
                header("User-Agent", USER_AGENT)
                header("Accept", "application/json")
                parameter("action", "query")
                parameter("format", "json")
                parameter("generator", "search")
                parameter("gsrnamespace", "6")
                parameter("gsrsearch", "$query filetype:bitmap")
                parameter("gsrlimit", (MAX_RESULTS_PER_KEYWORD + 6).toString())
                parameter("prop", "imageinfo")
                parameter("iiprop", "url|extmetadata|mime|size")
                parameter("iiurlwidth", "1280")
            }
            if (!response.status.isSuccess()) {
                providerLogWarn(TAG, "Commons HTTP ${response.status.value} q=\"$query\"")
                return emptyList()
            }
            response.bodyAsText()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            providerLogWarn(TAG, "Commons failed q=\"$query\": ${e.message}")
            return emptyList()
        }
        val parsed = parseWikipediaResponse(body)
            .filter { image -> terms.isEmpty() || imageMatchesTerms(image, terms) }
            .take(MAX_RESULTS)
        providerLogDebug(TAG, "Commons q=\"$query\" -> ${parsed.size}")
        return parsed
    }

    /** Art Institute of Chicago: obras en dominio público (CC0) con imagen IIIF. */
    private suspend fun searchArtInstitute(plan: SearchPlan): List<NoteImage> {
        val query = providerQuery(plan) ?: return emptyList()
        val terms = planTerms(plan)
        val body = try {
            val response = client.get("https://api.artic.edu/api/v1/artworks/search") {
                header("User-Agent", USER_AGENT)
                header("Accept", "application/json")
                parameter("q", query)
                parameter("limit", "12")
                parameter("fields", "id,title,image_id,artist_title,is_public_domain,term_titles")
            }
            if (!response.status.isSuccess()) {
                providerLogWarn(TAG, "AIC HTTP ${response.status.value} q=\"$query\"")
                return emptyList()
            }
            response.bodyAsText()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            providerLogWarn(TAG, "AIC failed q=\"$query\": ${e.message}")
            return emptyList()
        }
        val root = parseJsonObjectOrNull(body) ?: return emptyList()
        val data = root["data"] as? JsonArray ?: return emptyList()
        val out = mutableListOf<NoteImage>()
        for (el in data) {
            val item = el as? JsonObject ?: continue
            if ((item["is_public_domain"] as? JsonPrimitive)?.booleanOrNull != true) continue
            val imageId = item["image_id"].asString()
            if (imageId.isBlank()) continue
            val title = item["title"].asString()
            val artist = item["artist_title"].asString()
            val tags = (item["term_titles"] as? JsonArray)?.joinToString(" ") { it.asString() }.orEmpty()
            if (terms.isNotEmpty()) {
                val haystack = termsFromText("$title $artist $tags", minLen = 3).toSet()
                if (haystack.none { it in terms }) continue
            }
            val id = item["id"].asString().ifBlank { imageId }
            out += NoteImage(
                id = "artic:$id",
                thumbUrl = "https://www.artic.edu/iiif/2/$imageId/full/843,/0/default.jpg",
                fullUrl = "https://www.artic.edu/iiif/2/$imageId/full/1686,/0/default.jpg",
                pageUrl = "https://www.artic.edu/artworks/$id",
                caption = title.ifBlank { "Art Institute of Chicago" },
                author = artist,
                license = "CC0",
                width = 843,
                height = 843
            )
            if (out.size >= MAX_RESULTS) break
        }
        providerLogDebug(TAG, "AIC q=\"$query\" -> ${out.size}")
        return out
    }

    /**
     * Búsqueda en la API pública de Openverse (WordPress) como fuente extra de
     * imágenes con licencia CC. Se filtra por términos de la nota para evitar
     * resultados sin relación.
     */
    private suspend fun searchOpenverse(plan: SearchPlan): List<NoteImage> {
        val query = plan.keywords.take(3).joinToString(" ").takeIf { it.isNotBlank() }
            ?: plan.keywordQuery ?: plan.exactTitle ?: return emptyList()
        val terms = planTerms(plan)
        val body = try {
            val response = client.get("https://api.openverse.org/v1/images/") {
                header("User-Agent", USER_AGENT)
                header("Accept", "application/json")
                parameter("q", query)
                parameter("page_size", "12")
                parameter("license_type", "all-cc")
                parameter("mature", "false")
            }
            if (!response.status.isSuccess()) {
                providerLogWarn(TAG, "Openverse HTTP ${response.status.value} q=\"$query\"")
                return emptyList()
            }
            response.bodyAsText()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            providerLogWarn(TAG, "Openverse failed q=\"$query\": ${e.message}")
            return emptyList()
        }
        val parsed = parseOpenverseResponse(body, terms).take(MAX_RESULTS)
        providerLogDebug(TAG, "Openverse q=\"$query\" -> ${parsed.size}")
        return parsed
    }

    internal fun parseOpenverseResponse(rawJson: String, terms: List<String> = emptyList()): List<NoteImage> {
        val root = parseJsonObjectOrNull(rawJson) ?: return emptyList()
        val results = root["results"] as? JsonArray ?: return emptyList()
        val out = mutableListOf<NoteImage>()
        for (element in results) {
            val item = element as? JsonObject ?: continue
            val title = item["title"].asString()
            val thumb = item["thumbnail"].asString().ifBlank { item["url"].asString() }
            val full = item["url"].asString().ifBlank { thumb }
            val pageUrl = item["foreign_landing_url"].asString().ifBlank { full }
            if (thumb.isBlank() || pageUrl.isBlank()) continue
            val width = item["width"].asIntOrNull() ?: 0
            val height = item["height"].asIntOrNull() ?: 0
            if (width > 0 && width < MIN_WIDTH) continue
            if (height > 0 && height < MIN_HEIGHT) continue
            val titleLower = title.lowercase()
            if (UNWANTED_TITLE_KEYWORDS.any { titleLower.contains(it) }) continue
            if (terms.isNotEmpty()) {
                val tags = (item["tags"] as? JsonArray)?.joinToString(" ") { tag ->
                    ((tag as? JsonObject)?.get("name")).asString()
                }.orEmpty()
                val haystack = termsFromText("$title $tags", minLen = 3).toSet()
                if (haystack.none { it in terms }) continue
            }
            val id = item["id"].asString().ifBlank { pageUrl }
            val license = listOf(item["license"].asString(), item["license_version"].asString())
                .filter { it.isNotBlank() }.joinToString(" ").uppercase()
            out += NoteImage(
                id = "openverse:$id",
                thumbUrl = thumb,
                fullUrl = full,
                pageUrl = pageUrl,
                caption = title.ifBlank { "Openverse" },
                author = item["creator"].asString(),
                license = license,
                width = width,
                height = height
            )
        }
        return out.distinctBy { it.pageUrl }
    }

    private suspend fun searchLanguage(lang: String, plan: SearchPlan): List<NoteImage> {
        val triedArticles = mutableSetOf<String>()
        var collected: List<NoteImage> = emptyList()

        // 1) Articulo con el titulo exacto de la nota.
        plan.exactTitle?.let { wanted ->
            val hit = lookupArticle(lang, wanted)
            if (hit != null) {
                triedArticles += hit.title
                collected = imagesForArticles(lang, listOf(hit), plan)
            }
        }
        if (collected.size >= ENOUGH_IMAGES) return collected.take(MAX_RESULTS)

        // 2) Busqueda de articulos con contexto. Solo se aceptan resultados cuyo
        //    TITULO comparte un termino real con la nota: la busqueda de MediaWiki
        //    devuelve cualquier articulo que case con UNA palabra de la consulta,
        //    y antes se colaban temas sin relacion (p. ej. "reproducción" -> arte).
        val terms = planTerms(plan)
        val kw = plan.keywordQuery
        val queries = listOfNotNull(
            kw,
            plan.contentQuery,
            kw?.split(' ')?.take(3)?.joinToString(" ")
        ).distinct()
        for (query in queries) {
            val rawHits = searchArticles(lang, query, MAX_ARTICLES * 2)
            val hits = rawHits
                .filter { it.leadImage != null && it.title !in triedArticles }
                .filter { terms.isEmpty() || titleMatchesTerms(it.title, terms) }
                .sortedByDescending { titleMatchScore(it.title, terms) }
                .take(MAX_ARTICLES)
            if (hits.isEmpty()) continue
            triedArticles += hits.map { it.title }
            val more = imagesForArticles(lang, hits, plan)
            if (more.isEmpty()) continue
            val merged = (collected + more).distinctBy { it.id }.take(MAX_RESULTS)
            if (merged.isNotEmpty()) return merged
        }
        if (collected.isNotEmpty()) return collected.take(MAX_RESULTS)

        // 3) Fallback: busqueda de archivos con las palabras clave locales,
        //    acotadas a los 3 terminos mas importantes. Se filtra por terminos
        //    de la nota para no colar imagenes sin relacion.
        val fallbackQuery = plan.keywordQuery?.split(' ')?.take(3)?.joinToString(" ")
            ?: plan.contentQuery ?: plan.exactTitle
        if (fallbackQuery != null) {
            val kwKey = keywordKey(lang, "files|$fallbackQuery")
            cacheGet(kwKey)?.let { return it }
            val rawImages = searchFiles(lang, fallbackQuery)
            val images = if (terms.isEmpty()) rawImages.take(MAX_RESULTS)
            else rawImages.filter { imageRelevantToTerms(it, terms) }.take(MAX_RESULTS)
            if (images.isNotEmpty()) cachePut(kwKey, images)
            return images
        }
        return emptyList()
    }

    // ------------------------------------------------------------
    // Relevancia de resultados de Wikipedia (evita temas sin relacion)
    // ------------------------------------------------------------

    private fun normalizeForMatch(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw.lowercase()) {
            val mapped = when (ch) {
                'á', 'à', 'ä', 'â', 'ã' -> 'a'
                'é', 'è', 'ë', 'ê' -> 'e'
                'í', 'ì', 'ï', 'î' -> 'i'
                'ó', 'ò', 'ö', 'ô', 'õ' -> 'o'
                'ú', 'ù', 'ü', 'û' -> 'u'
                'ñ' -> 'n'
                'ç' -> 'c'
                else -> ch
            }
            if (mapped.isLetterOrDigit()) sb.append(mapped) else sb.append(' ')
        }
        return sb.toString()
    }

    private fun stemWord(word: String): String = when {
        word.length > 5 && word.endsWith("es") -> word.dropLast(2)
        word.length > 4 && word.endsWith("s") -> word.dropLast(1)
        else -> word
    }

    private fun termsFromText(raw: String, minLen: Int = 3): List<String> =
        normalizeForMatch(raw).split(' ')
            .map { it.trim() }
            .filter { it.length >= minLen && it !in KEYWORD_STOP_WORDS }
            .map { stemWord(it) }
            .distinct()

    private fun planTerms(plan: SearchPlan): List<String> {
        val fromKeywords = plan.keywords.flatMap { termsFromText(it, minLen = 4) }
        val fromTitle = plan.exactTitle?.let { termsFromText(it, minLen = 4) }.orEmpty()
        val fromContent = plan.contentQuery?.let { termsFromText(it, minLen = 4) }.orEmpty()
        return (fromKeywords + fromTitle + fromContent).distinct()
    }

    private fun titleMatchScore(title: String, terms: List<String>): Int {
        if (terms.isEmpty()) return 0
        val titleTerms = termsFromText(title, minLen = 3).toSet()
        return titleTerms.count { it in terms }
    }

    private fun titleMatchesTerms(title: String, terms: List<String>): Boolean =
        titleMatchScore(title, terms) > 0

    private fun imageRelevantToTerms(image: NoteImage, terms: List<String>): Boolean {
        val haystack = termsFromText(image.id + " " + image.caption, minLen = 3).toSet()
        return haystack.any { it in terms }
    }

    /**
     * Imágenes de una lista ordenada de artículos.
     *
     * Se prioriza la **imagen principal del artículo** (`pageimage`): es la que
     * los editores eligen para representar el tema. Las imágenes sueltas de la
     * galería pueden ser ejemplos tangenciales (p. ej. una radiografía de
     * artritis reumatoide en un artículo de inmunología) aunque el texto de la
     * nota nunca las mencione, así que solo se agregan si su título o
     * descripción contiene algún término de la nota.
     */
    private suspend fun imagesForArticles(
        lang: String,
        hits: List<ArticleHit>,
        plan: SearchPlan
    ): List<NoteImage> {
        val result = mutableListOf<NoteImage>()

        // 1) Imagen principal de cada artículo (una sola petición para todas).
        val leadFiles = hits.mapNotNull { hit -> hit.leadImage?.takeIf { it.isNotBlank() } }.distinct()
        if (leadFiles.isNotEmpty()) {
            val leadImages = fetchFileImages(lang, leadFiles)
            for (hit in hits) {
                val name = hit.leadImage ?: continue
                val match = leadImages.firstOrNull { fileKey(it.id) == fileKey(name) } ?: continue
                if (result.none { it.id == match.id }) result += match
            }
        }

        // 2) Galería del artículo, solo imágenes que mencionan términos de la nota.
        val terms = plan.matchTerms()
        if (terms.isNotEmpty()) {
            for ((index, hit) in hits.withIndex()) {
                if (index >= MAX_ARTICLE_SCAN || result.size >= MAX_RESULTS) break
                val articleImages = fetchArticleImages(lang, hit.title)
                for (image in articleImages) {
                    if (result.size >= MAX_RESULTS) break
                    if (imageMatchesTerms(image, terms) && result.none { it.id == image.id }) {
                        result += image
                    }
                }
            }
        }
        return result
    }

    private suspend fun fetchFileImages(wikiLanguage: String, fileNames: List<String>): List<NoteImage> {
        val body = fetchJson(
            wikiLanguage,
            listOf(
                "action" to "query",
                "format" to "json",
                "titles" to fileNames.joinToString("|") { name -> "File:$name" },
                "prop" to "imageinfo",
                "iiprop" to "url|extmetadata|mime|size",
                "iiurlwidth" to "1280"
            ),
            "lead image info"
        ) ?: return emptyList()
        val parsed = parseWikipediaResponse(body).take(fileNames.size)
        providerLogDebug(TAG, "Lead images lang=$wikiLanguage files=$fileNames -> ${parsed.size}")
        return parsed
    }

    private suspend fun fetchJson(
        wikiLanguage: String,
        params: List<Pair<String, String>>,
        what: String
    ): String? {
        return try {
            val response = client.get("https://$wikiLanguage.wikipedia.org/w/api.php") {
                header("User-Agent", USER_AGENT)
                header("Accept", "application/json")
                params.forEach { (key, value) -> parameter(key, value) }
            }
            if (!response.status.isSuccess()) {
                providerLogWarn(TAG, "Wikipedia $what HTTP ${response.status.value} (lang=$wikiLanguage)")
                return null
            }
            response.bodyAsText()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            providerLogWarn(TAG, "Wikipedia $what failed (lang=$wikiLanguage): ${e.message}", e)
            null
        }
    }

    private suspend fun lookupArticle(wikiLanguage: String, title: String): ArticleHit? {
        val body = fetchJson(
            wikiLanguage,
            listOf(
                "action" to "query",
                "format" to "json",
                "titles" to title,
                "redirects" to "1",
                "prop" to "pageimages",
                "piprop" to "name"
            ),
            "title lookup \"$title\""
        ) ?: return null
        val hit = parseArticleLookup(body)
        providerLogDebug(TAG, "Title lookup lang=$wikiLanguage \"$title\" -> ${hit?.title ?: "(missing)"}")
        return hit
    }

    private suspend fun searchArticles(
        wikiLanguage: String,
        query: String,
        limit: Int
    ): List<ArticleHit> {
        val body = fetchJson(
            wikiLanguage,
            listOf(
                "action" to "query",
                "format" to "json",
                "generator" to "search",
                "gsrsearch" to query,
                "gsrnamespace" to "0",
                "gsrlimit" to limit.coerceIn(1, 10).toString(),
                "prop" to "pageimages",
                "piprop" to "name"
            ),
            "article search \"$query\""
        ) ?: return emptyList()
        val hits = parseSearchArticles(body).take(limit)
        providerLogDebug(TAG, "Article search lang=$wikiLanguage query=\"$query\" -> ${hits.map { it.title }}")
        return hits
    }

    private suspend fun fetchArticleImages(wikiLanguage: String, article: String): List<NoteImage> {
        val body = fetchJson(
            wikiLanguage,
            listOf(
                "action" to "query",
                "format" to "json",
                "titles" to article,
                "generator" to "images",
                "gimlimit" to MAX_IMAGES_PER_ARTICLE.toString(),
                "prop" to "imageinfo",
                "iiprop" to "url|extmetadata|mime|size",
                "iiurlwidth" to "1280"
            ),
            "article images \"$article\""
        ) ?: return emptyList()
        val parsed = parseWikipediaResponse(body).take(MAX_IMAGES_PER_ARTICLE)
        providerLogDebug(TAG, "Article images lang=$wikiLanguage article=\"$article\" -> ${parsed.size}")
        return parsed
    }

    /** Fallback: búsqueda directa en el namespace File (Commons/Wikipedia). */
    private suspend fun searchFiles(wikiLanguage: String, query: String): List<NoteImage> {
        val body = fetchJson(
            wikiLanguage,
            listOf(
                "action" to "query",
                "format" to "json",
                "generator" to "search",
                "gsrnamespace" to "6",
                "gsrlimit" to MAX_RESULTS_PER_KEYWORD.toString(),
                // Sin `filetype:bitmap`: filtramos MIME y tamaño en cliente para
                // no perder resultados por restricciones del motor de búsqueda.
                "gsrsearch" to query,
                "prop" to "imageinfo",
                "iiprop" to "url|extmetadata|mime|size",
                "iiurlwidth" to "1280"
            ),
            "file search \"$query\""
        ) ?: return emptyList()
        val parsed = parseWikipediaResponse(body).take(MAX_RESULTS_PER_KEYWORD)
        providerLogDebug(TAG, "File search lang=$wikiLanguage query=\"$query\" -> ${parsed.size}")
        return parsed
    }

    suspend fun download(url: String): ByteArray? {
        return try {
            val response = client.get(url) {
                header("User-Agent", USER_AGENT)
            }
            if (!response.status.isSuccess()) return null
            response.readRawBytes()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    private fun JsonElement?.asString(): String =
        (this as? JsonPrimitive)?.contentOrNull ?: ""

    private fun JsonElement?.asIntOrNull(): Int? =
        (this as? JsonPrimitive)?.intOrNull

    private fun parseJsonObjectOrNull(raw: String): JsonObject? =
        try {
            json.parseToJsonElement(raw) as? JsonObject
        } catch (_: Exception) {
            null
        }

    /**
     * Artículo resuelto por `titles=...`: título canónico (tras seguir
     * redirects) y nombre de su imagen principal; `null` si no existe o si la
     * respuesta no es válida.
     */
    internal fun parseArticleLookup(rawJson: String): ArticleHit? {
        val root = parseJsonObjectOrNull(rawJson) ?: return null
        val query = root["query"] as? JsonObject ?: return null
        val pages = query["pages"] as? JsonObject ?: return null
        for (pageElement in pages.values) {
            val page = pageElement as? JsonObject ?: continue
            if (page.containsKey("missing") || page.containsKey("invalid")) continue
            val pageId = page["pageid"].asIntOrNull() ?: continue
            if (pageId <= 0) continue
            val title = page["title"].asString()
            if (title.isBlank()) continue
            return parseArticleHit(page)
        }
        return null
    }

    /** Artículos devueltos por `generator=search`, en orden de relevancia. */
    internal fun parseSearchArticles(rawJson: String): List<ArticleHit> {
        val root = parseJsonObjectOrNull(rawJson) ?: return emptyList()
        val pages = (root["query"] as? JsonObject)?.get("pages") as? JsonObject ?: return emptyList()
        return pages.values
            .mapNotNull { element ->
                val page = element as? JsonObject ?: return@mapNotNull null
                if (page.containsKey("missing") || page.containsKey("invalid")) return@mapNotNull null
                val title = page["title"].asString()
                if (title.isBlank()) return@mapNotNull null
                (page["index"].asIntOrNull() ?: Int.MAX_VALUE) to parseArticleHit(page)
            }
            .sortedBy { it.first }
            .map { it.second }
            .distinctBy { it.title }
    }

    private fun parseArticleHit(page: JsonObject): ArticleHit =
        ArticleHit(
            title = page["title"].asString(),
            leadImage = page["pageimage"].asString().takeIf { it.isNotBlank() }
        )

    /** Normaliza el nombre de archivo para comparar `pageimage` con el título de página. */
    internal fun fileKey(title: String): String =
        title.substringAfter(':', title).replace('_', ' ').trim().lowercase()

    /** true si el título o la descripción de la imagen menciona algún término de la nota. */
    internal fun imageMatchesTerms(image: NoteImage, terms: List<String>): Boolean {
        val haystack = (image.id + " " + image.caption).lowercase()
        return terms.any { term -> term.length >= 3 && haystack.contains(term) }
    }

    internal fun parseWikipediaResponse(rawJson: String): List<NoteImage> {
        val root = parseJsonObjectOrNull(rawJson) ?: return emptyList()
        val pages = (root["query"] as? JsonObject)?.get("pages") as? JsonObject
            ?: return emptyList()

        val entries = mutableListOf<Pair<Int, NoteImage>>()
        for (pageElement in pages.values) {
            val page = pageElement as? JsonObject ?: continue
            val info = (page["imageinfo"] as? JsonArray)?.firstOrNull() as? JsonObject ?: continue
            val mime = info["mime"].asString().lowercase()
            if (mime != "image/jpeg" && mime != "image/png" && mime != "image/webp") continue

            val width = info["width"].asIntOrNull() ?: 0
            val height = info["height"].asIntOrNull() ?: 0
            if (width < MIN_WIDTH || height < MIN_HEIGHT) continue

            val title = page["title"].asString()
            if (title.isBlank() || isUnwantedImageTitle(title)) continue

            val thumb = info["thumburl"].asString().ifBlank { info["url"].asString() }
            val full = info["url"].asString().ifBlank { thumb }
            val pageUrl = info["descriptionurl"].asString()
            if (thumb.isBlank() || pageUrl.isBlank()) continue

            val meta = info["extmetadata"] as? JsonObject
            val caption = cleanMetadataText(
                (meta?.get("ImageDescription") as? JsonObject)?.get("value").asString()
            )
            val author = cleanMetadataText(
                (meta?.get("Artist") as? JsonObject)?.get("value").asString()
            )
            val license = cleanMetadataText(
                (meta?.get("LicenseShortName") as? JsonObject)?.get("value").asString()
            )
            val index = page["index"].asIntOrNull() ?: Int.MAX_VALUE
            entries.add(
                index to NoteImage(
                    id = title,
                    thumbUrl = thumb,
                    fullUrl = full,
                    pageUrl = pageUrl,
                    caption = caption.ifBlank { title.removePrefix("File:") },
                    author = author,
                    license = license,
                    width = width,
                    height = height
                )
            )
        }
        return entries.sortedBy { it.first }.map { it.second }
    }

    private fun cleanKeywordText(raw: String): String {
        var text = raw.replace(BINOT_META_REGEX, " ")
        text = text.replace(MD_CODE_FENCE_REGEX, " ")
        text = text.replace(URL_REGEX, " ")
        text = MD_LINK_REGEX.replace(text) { match -> match.groupValues[1] }
        text = text.replace(HTML_TAG_REGEX, " ")
        text = text.replace(NON_WORD_REGEX, " ")
        return text.replace(WHITESPACE_REGEX, " ").trim()
    }

    private fun hasLexicalSubstance(text: String): Boolean =
        text.count { it.isLetterOrDigit() } >= 3 && text.any { it.isLetter() }

    /** Corta la línea en la primera cláusula (coma, punto, dos puntos, paréntesis…). */
    private fun firstClause(line: String): String {
        val stripped = line
            .replace(MD_LINK_REGEX) { match -> match.groupValues[1] }
            .replace(MD_LIST_PREFIX_REGEX, "")
            .replace(URL_REGEX, " ")
        val cut = stripped.indexOfFirst { ch ->
            ch == ',' || ch == ';' || ch == '.' || ch == ':' || ch == '!' || ch == '?' ||
                ch == '—' || ch == '–' || ch == '('
        }
        return if (cut > 0) stripped.substring(0, cut) else stripped
    }

    /** Lee `|IMG:consulta1;consulta2...` del meta tag oculto de la nota. */
    internal fun extractAiImageQueries(summary: String?): List<String> {
        val content = BINOT_META_CONTENT_REGEX.find(summary ?: return emptyList())
            ?.groupValues?.getOrNull(1) ?: return emptyList()
        val field = content.split('|').firstOrNull { it.startsWith("IMG:") }
            ?.removePrefix("IMG:") ?: return emptyList()
        return field.split(';')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(6)
    }

    /**
     * Plan de búsqueda de una nota. Ver [SearchPlan].
     */
    internal fun buildSearchPlan(
        title: String,
        labels: List<String>,
        summary: String = ""
    ): SearchPlan {
        // Si la IA guardó 0..6 consultas visuales (tool set_image_queries), son
        // la fuente principal. Si no hay (nota vieja o tool vacía), seguimos
        // con el método local de siempre.
        val aiQueries = extractAiImageQueries(summary)
        if (aiQueries.isNotEmpty()) {
            return SearchPlan(
                exactTitle = aiQueries.first(),
                contentQuery = aiQueries.drop(1).joinToString(" ").takeIf { it.isNotBlank() },
                keywordQuery = aiQueries.joinToString(" "),
                keywords = aiQueries
            )
        }
        val cleanTitle = cleanKeywordText(title)
            .let { if (it.count { c -> c.isLetter() } >= 2) it else "" }
            .split(' ')
            .filter { it.isNotBlank() }
            .take(MAX_TITLE_WORDS)
            .joinToString(" ")
        val exactTitle = cleanTitle.takeIf { hasLexicalSubstance(it) }
        val contentQuery = buildContentQuery(summary)
        val keywordQuery = buildKeywordQuery(title, labels, summary)
        return SearchPlan(
            exactTitle = exactTitle,
            contentQuery = contentQuery ?: keywordQuery,
            keywordQuery = keywordQuery,
            keywords = extractKeyphrases(title, labels, summary)
        )
    }

    /**
     * Extracción local de frases clave (estilo RAKE/YAKE simplificado, sin IA
     * ni modelos): parte el texto en frases candidatas de 1 a 3 palabras usando
     * las stopwords como separadores, pondera su origen (título > labels >
     * encabezados/negritas > cuerpo) y penaliza palabras genéricas que aparecen
     * en muchos contextos distintos. Devuelve hasta 5 frases.
     */
    internal fun extractKeyphrases(
        title: String,
        labels: List<String>,
        summary: String = ""
    ): List<String> {
        val phraseScore = LinkedHashMap<String, Double>()
        val originals = HashMap<String, String>()
        val firstSeen = HashMap<String, Int>()
        val phraseWords = HashMap<String, List<String>>()
        val wordPhrases = HashMap<String, MutableSet<String>>()
        val boostablePhrase = HashMap<String, Boolean>()
        var order = 0

        fun isContentWord(word: String): Boolean {
            val key = word.lowercase()
            if (key in KEYWORD_STOP_WORDS) return false
            val isAcronym = word.length in 2..5 && word.all { it.isUpperCase() || it.isDigit() }
            return key.length >= 3 || isAcronym
        }

        fun addPhrase(
            words: List<String>,
            weight: Double,
            perZoneOccurrences: MutableMap<String, Int>,
            maxOccurrences: Int,
            boostable: Boolean
        ) {
            if (words.isEmpty()) return
            val key = words.joinToString(" ").lowercase()
            val count = (perZoneOccurrences[key] ?: 0) + 1
            if (count > maxOccurrences) return
            perZoneOccurrences[key] = count
            if (!originals.containsKey(key)) {
                originals[key] = words.joinToString(" ")
                firstSeen[key] = order++
                phraseWords[key] = words.map { it.lowercase() }
                boostablePhrase[key] = boostable
                words.forEach { word ->
                    wordPhrases.getOrPut(word.lowercase()) { mutableSetOf() }.add(key)
                }
            }
            phraseScore[key] = (phraseScore[key] ?: 0.0) + weight
        }

        fun addText(
            rawText: String,
            weight: Double,
            maxOccurrences: Int = Int.MAX_VALUE,
            boostable: Boolean = true
        ) {
            if (rawText.isBlank()) return
            val cleaned = cleanKeywordText(rawText)
            val perZoneOccurrences = HashMap<String, Int>()
            var current = mutableListOf<String>()
            fun flush() {
                if (current.isNotEmpty()) {
                    addPhrase(current, weight, perZoneOccurrences, maxOccurrences, boostable)
                    current = mutableListOf()
                }
            }
            for (match in WORD_REGEX.findAll(cleaned)) {
                val word = match.value
                if (!isContentWord(word)) {
                    flush()
                    continue
                }
                current += word
                if (current.size >= MAX_PHRASE_WORDS) flush()
            }
            flush()
        }

        // Título y labels: cada palabra vale igual; no se premia longitud para
        // que una frase larga de relleno no desplace al término principal.
        addText(title, 6.0, boostable = false)
        labels.forEach { addText(it, 5.0, boostable = false) }

        val summaryClean = summary.replace(BINOT_META_REGEX, " ")
        summaryClean.lineSequence()
            .map { it.trim() }
            .filter { it.startsWith("#") }
            .take(HEADING_LIMIT)
            .forEach { addText(it.replace(MD_HEADING_PREFIX_REGEX, ""), 3.5, maxOccurrences = 2) }
        BOLD_REGEX.findAll(summaryClean).take(BOLD_LIMIT).forEach { match ->
            val bold = match.groups[1]?.value ?: match.groups[2]?.value ?: ""
            addText(bold, 2.5)
        }
        addText(summaryClean.take(SUMMARY_KEYWORD_CHARS), 1.0, maxOccurrences = 3)

        return phraseScore.entries
            .map { entry ->
                val key = entry.key
                val words = phraseWords[key].orEmpty()
                val lengthBoost = if (boostablePhrase[key] == true) {
                    1.0 + 0.18 * (words.size - 1).coerceAtLeast(0)
                } else {
                    1.0
                }
                val specificity = if (words.isEmpty()) 1.0 else words.sumOf { word ->
                    val contexts = wordPhrases[word]?.size ?: 1
                    1.0 / (1.0 + 0.25 * (contexts - 1).coerceAtLeast(0))
                } / words.size
                Triple(key, entry.value * lengthBoost * (0.75 + 0.5 * specificity), firstSeen[key] ?: Int.MAX_VALUE)
            }
            .sortedWith(
                compareByDescending<Triple<String, Double, Int>> { it.second }
                    .thenBy { it.third }
            )
            .take(MAX_KEYWORDS)
            .map { originals[it.first] ?: it.first }
    }

    /**
     * Consulta de palabras clave para el fallback de búsqueda de archivos:
     * junta las frases clave más importantes en una sola consulta (máx. 6
     * tokens), en vez de consultas de una sola palabra por separado.
     */
    internal fun buildKeywordQuery(
        title: String,
        labels: List<String>,
        summary: String = ""
    ): String? {
        val tokens = extractKeyphrases(title, labels, summary)
            .flatMap { phrase -> phrase.split(' ') }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .take(MAX_KEYWORD_TOKENS)
        return tokens.joinToString(" ").takeIf { it.isNotBlank() }
    }

    /**
     * Consulta de contexto: primera cláusula de la primera línea de cuerpo del
     * resumen, limpia de Markdown y acotada a ~10 palabras. Es la que mejor
     * desambigua el tema en la búsqueda de artículos de Wikipedia: la búsqueda
     * de MediaWiki exige todos los términos, así que una frase larga puede dar
     * cero resultados y una cláusula corta con contexto ("los hongos se
     * reproducen mediante esporas") acierta el artículo principal.
     */
    internal fun buildContentQuery(summary: String): String? {
        if (summary.isBlank()) return null
        val withoutMeta = summary.replace(BINOT_META_REGEX, " ")
        val withoutCode = withoutMeta.replace(MD_CODE_FENCE_REGEX, " ")
        val lines = withoutCode.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()
        if (lines.isEmpty()) return null
        val bodyLines = lines.filterNot { it.startsWith("#") }.ifEmpty { lines }

        val clause = bodyLines
            .asSequence()
            .map { cleanKeywordText(firstClause(it)) }
            .firstOrNull { it.length >= MIN_CLAUSE_CHARS && it.count { c -> c.isLetter() } >= 4 }
            ?: return null
        val words = clause.split(' ').filter { it.isNotBlank() }
        if (words.size < 2) return null
        var query = words.take(MAX_CONTENT_QUERY_WORDS).joinToString(" ")
        if (query.length > MAX_CONTENT_QUERY_CHARS) {
            val cut = query.take(MAX_CONTENT_QUERY_CHARS)
            query = cut.substringBeforeLast(' ', cut).trim()
        }
        return query.takeIf { hasLexicalSubstance(it) }
    }

    internal fun mapToWikiLanguage(language: String): String {
        val normalized = if (language.isBlank() || language.equals("device", ignoreCase = true)) {
            platformDefaultLanguage()
        } else {
            language
        }
        val lower = normalized.lowercase()
        LANGUAGE_NAMES[lower]?.let { return it }
        val code = lower.substringBefore('-').substringBefore('_')
        return if (code in SUPPORTED_WIKI_LANGUAGES) code else "en"
    }

    internal fun cleanMetadataText(raw: String): String {
        if (raw.isBlank()) return ""
        var text = raw.replace(HTML_TAG_REGEX, " ")
        text = text
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
        text = NUMERIC_ENTITY_REGEX.replace(text) { match ->
            val code = match.groupValues[1].toIntOrNull(16)
                ?: match.groupValues[2].toIntOrNull(10)
            if (code != null && code in 0..0x10FFFF) codePointToString(code) else ""
        }
        return text.replace(WHITESPACE_REGEX, " ").trim()
    }

    /** Portable replacement for JVM's `Character.toChars(codePoint)`. */
    private fun codePointToString(code: Int): String =
        if (code <= 0xFFFF) {
            code.toChar().toString()
        } else {
            val offset = code - 0x10000
            charArrayOf(
                (0xD800 + (offset shr 10)).toChar(),
                (0xDC00 + (offset and 0x3FF)).toChar()
            ).concatToString()
        }

    internal fun isUnwantedImageTitle(title: String): Boolean {
        val lower = title.lowercase()
        return UNWANTED_TITLE_KEYWORDS.any { lower.contains(it) }
    }
}
