@file:OptIn(InternalResourceApi::class)

package com.obinot.app.resources

import kotlin.OptIn
import kotlin.String
import kotlin.collections.MutableMap
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.LanguageQualifier
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.ResourceContentHash
import org.jetbrains.compose.resources.ResourceItem

private const val MD: String = "composeResources/com.obinot.app.resources/"

@delegate:ResourceContentHash(-1_939_687_409)
internal val Res.plurals.history_results_count: PluralStringResource by lazy {
      PluralStringResource("plurals:history_results_count", "history_results_count", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 10, 77),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 10, 77),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 10, 69),
      ))
    }

@delegate:ResourceContentHash(141_262_495)
internal val Res.plurals.notes_moved_to_trash: PluralStringResource by lazy {
      PluralStringResource("plurals:notes_moved_to_trash", "notes_moved_to_trash", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 88, 144),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 88, 120),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 80, 104),
      ))
    }

@delegate:ResourceContentHash(-1_763_253_762)
internal val Res.plurals.notes_permanently_deleted: PluralStringResource by lazy {
      PluralStringResource("plurals:notes_permanently_deleted", "notes_permanently_deleted", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 233, 129),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 209, 141),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 185, 121),
      ))
    }

@delegate:ResourceContentHash(903_245_061)
internal val Res.plurals.notes_restored: PluralStringResource by lazy {
      PluralStringResource("plurals:notes_restored", "notes_restored", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 363, 110),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 351, 90),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 307, 82),
      ))
    }

@InternalResourceApi
internal fun _collectCommonMainPlurals0Resources(map: MutableMap<String, PluralStringResource>) {
  map.put("history_results_count", Res.plurals.history_results_count)
  map.put("notes_moved_to_trash", Res.plurals.notes_moved_to_trash)
  map.put("notes_permanently_deleted", Res.plurals.notes_permanently_deleted)
  map.put("notes_restored", Res.plurals.notes_restored)
}
