@file:OptIn(InternalResourceApi::class)

package com.obinot.app.resources

import kotlin.OptIn
import kotlin.String
import kotlin.collections.MutableMap
import org.jetbrains.compose.resources.FontResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.ResourceContentHash
import org.jetbrains.compose.resources.ResourceItem

private const val MD: String = "composeResources/com.obinot.app.resources/"

@delegate:ResourceContentHash(-1_778_175_701)
internal val Res.font.bricolage_grotesque_bold: FontResource by lazy {
      FontResource("font:bricolage_grotesque_bold", setOf(
        ResourceItem(setOf(), "${MD}font/bricolage_grotesque_bold.ttf", -1, -1),
      ))
    }

@delegate:ResourceContentHash(1_344_808_367)
internal val Res.font.fraunces_bold: FontResource by lazy {
      FontResource("font:fraunces_bold", setOf(
        ResourceItem(setOf(), "${MD}font/fraunces_bold.ttf", -1, -1),
      ))
    }

@delegate:ResourceContentHash(1_922_476_424)
internal val Res.font.fraunces_extrabold: FontResource by lazy {
      FontResource("font:fraunces_extrabold", setOf(
        ResourceItem(setOf(), "${MD}font/fraunces_extrabold.ttf", -1, -1),
      ))
    }

@delegate:ResourceContentHash(-49_790_675)
internal val Res.font.fraunces_semibold: FontResource by lazy {
      FontResource("font:fraunces_semibold", setOf(
        ResourceItem(setOf(), "${MD}font/fraunces_semibold.ttf", -1, -1),
      ))
    }

@delegate:ResourceContentHash(-534_729_738)
internal val Res.font.gabarito_bold: FontResource by lazy {
      FontResource("font:gabarito_bold", setOf(
        ResourceItem(setOf(), "${MD}font/gabarito_bold.ttf", -1, -1),
      ))
    }

@delegate:ResourceContentHash(1_054_468_137)
internal val Res.font.instrument_serif: FontResource by lazy {
      FontResource("font:instrument_serif", setOf(
        ResourceItem(setOf(), "${MD}font/instrument_serif.ttf", -1, -1),
      ))
    }

@delegate:ResourceContentHash(-829_509_470)
internal val Res.font.lexend_bold: FontResource by lazy {
      FontResource("font:lexend_bold", setOf(
        ResourceItem(setOf(), "${MD}font/lexend_bold.ttf", -1, -1),
      ))
    }

@delegate:ResourceContentHash(-1_734_003_728)
internal val Res.font.lexend_medium: FontResource by lazy {
      FontResource("font:lexend_medium", setOf(
        ResourceItem(setOf(), "${MD}font/lexend_medium.ttf", -1, -1),
      ))
    }

@delegate:ResourceContentHash(2_104_368_674)
internal val Res.font.lexend_regular: FontResource by lazy {
      FontResource("font:lexend_regular", setOf(
        ResourceItem(setOf(), "${MD}font/lexend_regular.ttf", -1, -1),
      ))
    }

@delegate:ResourceContentHash(877_171_689)
internal val Res.font.lexend_semibold: FontResource by lazy {
      FontResource("font:lexend_semibold", setOf(
        ResourceItem(setOf(), "${MD}font/lexend_semibold.ttf", -1, -1),
      ))
    }

@delegate:ResourceContentHash(-445_515_630)
internal val Res.font.story_script: FontResource by lazy {
      FontResource("font:story_script", setOf(
        ResourceItem(setOf(), "${MD}font/story_script.ttf", -1, -1),
      ))
    }

@InternalResourceApi
internal fun _collectCommonMainFont0Resources(map: MutableMap<String, FontResource>) {
  map.put("bricolage_grotesque_bold", Res.font.bricolage_grotesque_bold)
  map.put("fraunces_bold", Res.font.fraunces_bold)
  map.put("fraunces_extrabold", Res.font.fraunces_extrabold)
  map.put("fraunces_semibold", Res.font.fraunces_semibold)
  map.put("gabarito_bold", Res.font.gabarito_bold)
  map.put("instrument_serif", Res.font.instrument_serif)
  map.put("lexend_bold", Res.font.lexend_bold)
  map.put("lexend_medium", Res.font.lexend_medium)
  map.put("lexend_regular", Res.font.lexend_regular)
  map.put("lexend_semibold", Res.font.lexend_semibold)
  map.put("story_script", Res.font.story_script)
}
