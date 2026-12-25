package com.obinot.app

import android.app.Application
import androidx.room.Room
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.svg.SvgDecoder
import com.obinot.app.data.AppDatabase
import com.obinot.app.data.FolderRepository
import com.obinot.app.data.LabelRepository
import com.obinot.app.data.NoteImagesRepository
import com.obinot.app.data.NoteRepository
import com.obinot.app.data.SettingsRepository
import com.obinot.app.data.dataStore
import com.obinot.app.utils.AudioRecorderManager
import com.obinot.app.utils.CrashHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okio.Path.Companion.toPath

class BinotApplication : Application(), SingletonImageLoader.Factory {

    lateinit var container: AppContainer

    // Scope de aplicación, vive lo que dura el proceso. Se usa para migraciones
    // one-time que no deben bloquear el arranque de la UI.
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Coil global con User-Agent descriptivo: Wikimedia/Wikipedia puede
     * rechazar el UA genérico de OkHttp en sus CDN de thumbnails.
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", NoteImagesRepository.USER_AGENT)
                    .build()
                chain.proceed(request)
            }
            .build()
        return ImageLoader.Builder(context)
            .components {
                add(SvgDecoder.Factory())
                add(OkHttpNetworkFetcherFactory(callFactory = { client }))
            }
            // 12% de la RAM máxima (Coil usa 25% por defecto): suficiente para
            // las imágenes de notas y deja más heap para las pantallas pesadas.
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, 0.12)
                    .build()
            }
            // Caché en disco de imágenes (Wikimedia/Wikipedia): evita bajarlas de
            // nuevo al reabrir una nota y se refleja en Ajustes -> Almacenamiento.
            .diskCache {
                DiskCache.Builder()
                    .directory(java.io.File(context.filesDir, "image_cache").absolutePath.toPath())
                    .maxSizeBytes(128L * 1024 * 1024)
                    .build()
            }
            .build()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        // Android 17/18: límites de memoria más estrictos en segundo plano
        // (incluido el servicio de grabación). Soltamos cachés y modelos al
        // ocultar la UI o si la memoria está baja.
        if (level < android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) return
        applicationScope.launch {
            runCatching { SingletonImageLoader.get(this@BinotApplication).memoryCache?.clear() }
            runCatching { com.obinot.core.DiagramRenderer.trimMemory() }
            if (level >= android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
                runCatching { com.obinot.app.data.NotePreloadCache.clear() }
                runCatching { com.obinot.app.data.local.LocalAiEngine.trimMemory(releaseModels = true) }
            }
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        onTrimMemory(android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
    }

    override fun onCreate() {
        super.onCreate()

        // Instalar el handler de crashes lo antes posible. Si algo falla en
        // AppContainer (Room, DataStore, etc.), queremos que el usuario vea
        // una pantalla útil en vez de un cierre silencioso.
        CrashHandler(this).install()

        container = AppContainer(this)

        // Migración one-time del native picker: lo activa para usuarios que
        // vienen de versiones anteriores. Idempotente.
        applicationScope.launch {
            container.settingsRepository.migrateNativePickerIfNeeded()
        }
    }
}

class AppContainer(private val application: Application) {
    val database: AppDatabase by lazy {
        Room.databaseBuilder(application, AppDatabase::class.java, "binot_db")
        .addMigrations(
            AppDatabase.MIGRATION_3_4,
            AppDatabase.MIGRATION_4_5,
            AppDatabase.MIGRATION_5_6,
            AppDatabase.MIGRATION_6_7,
            AppDatabase.MIGRATION_7_8,
            AppDatabase.MIGRATION_8_9,
            AppDatabase.MIGRATION_9_10, AppDatabase.MIGRATION_10_11,
            AppDatabase.MIGRATION_11_12,
            AppDatabase.MIGRATION_12_13,
            AppDatabase.MIGRATION_13_14
        )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
    }

    val noteRepository: NoteRepository by lazy {
        NoteRepository(database.noteDao())
    }

    val labelRepository: LabelRepository by lazy {
        LabelRepository(database.labelDao())
    }

    val folderRepository: FolderRepository by lazy {
        FolderRepository(database.folderDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(application.dataStore)
    }

    val audioRecorderManager: AudioRecorderManager by lazy {
        AudioRecorderManager(application)
    }
}