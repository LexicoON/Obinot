@file:OptIn(InternalResourceApi::class)

package com.obinot.app.resources

import kotlin.OptIn
import kotlin.String
import kotlin.collections.MutableMap
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.LanguageQualifier
import org.jetbrains.compose.resources.ResourceContentHash
import org.jetbrains.compose.resources.ResourceItem
import org.jetbrains.compose.resources.StringResource

private const val MD: String = "composeResources/com.obinot.app.resources/"

@delegate:ResourceContentHash(-439_805_402)
internal val Res.string.app_name: StringResource by lazy {
      StringResource("string:app_name", "app_name", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 474, 24),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 442, 24),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 390, 24),
      ))
    }

@delegate:ResourceContentHash(1_844_193_436)
internal val Res.string.backup_failed: StringResource by lazy {
      StringResource("string:backup_failed", "backup_failed", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 499, 57),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 467, 53),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 415, 49),
      ))
    }

@delegate:ResourceContentHash(-1_075_326_054)
internal val Res.string.backup_legacy_failed: StringResource by lazy {
      StringResource("string:backup_legacy_failed", "backup_legacy_failed", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 557, 76),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 521, 72),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 465, 64),
      ))
    }

@delegate:ResourceContentHash(-688_341_733)
internal val Res.string.backup_legacy_successful: StringResource by lazy {
      StringResource("string:backup_legacy_successful", "backup_legacy_successful", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 634, 68),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 594, 72),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 530, 68),
      ))
    }

@delegate:ResourceContentHash(-31_832_973)
internal val Res.string.backup_successful: StringResource by lazy {
      StringResource("string:backup_successful", "backup_successful", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 703, 53),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 667, 53),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 599, 49),
      ))
    }

@delegate:ResourceContentHash(674_470_743)
internal val Res.string.chat_clear_cd: StringResource by lazy {
      StringResource("string:chat_clear_cd", "chat_clear_cd", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 757, 49),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 721, 49),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 649, 45),
      ))
    }

@delegate:ResourceContentHash(-892_122_000)
internal val Res.string.chat_clear_confirm_body: StringResource by lazy {
      StringResource("string:chat_clear_confirm_body", "chat_clear_confirm_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 807, 151),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 771, 139),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 695, 143),
      ))
    }

@delegate:ResourceContentHash(-878_752_068)
internal val Res.string.chat_clear_confirm_title: StringResource by lazy {
      StringResource("string:chat_clear_confirm_title", "chat_clear_confirm_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 959, 64),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 911, 68),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 839, 60),
      ))
    }

@delegate:ResourceContentHash(211_445_979)
internal val Res.string.chat_clear_confirm_yes: StringResource by lazy {
      StringResource("string:chat_clear_confirm_yes", "chat_clear_confirm_yes", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1024, 42),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 980, 42),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 900, 38),
      ))
    }

@delegate:ResourceContentHash(-1_252_581_860)
internal val Res.string.chat_empty_state: StringResource by lazy {
      StringResource("string:chat_empty_state", "chat_empty_state", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1067, 116),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1023, 120),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 939, 108),
      ))
    }

@delegate:ResourceContentHash(481_607_350)
internal val Res.string.chat_limit_reached: StringResource by lazy {
      StringResource("string:chat_limit_reached", "chat_limit_reached", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1184, 142),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1144, 150),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1048, 126),
      ))
    }

@delegate:ResourceContentHash(-1_149_645_729)
internal val Res.string.chat_menu_item: StringResource by lazy {
      StringResource("string:chat_menu_item", "chat_menu_item", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1327, 58),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1295, 70),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1175, 54),
      ))
    }

@delegate:ResourceContentHash(914_943_977)
internal val Res.string.chat_placeholder: StringResource by lazy {
      StringResource("string:chat_placeholder", "chat_placeholder", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1386, 52),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1366, 52),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1230, 48),
      ))
    }

@delegate:ResourceContentHash(1_212_722_496)
internal val Res.string.chat_send_cd: StringResource by lazy {
      StringResource("string:chat_send_cd", "chat_send_cd", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1439, 28),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1419, 28),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1279, 28),
      ))
    }

@delegate:ResourceContentHash(512_861_150)
internal val Res.string.chat_thinking: StringResource by lazy {
      StringResource("string:chat_thinking", "chat_thinking", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1468, 41),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1448, 37),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1308, 37),
      ))
    }

@delegate:ResourceContentHash(-680_426_849)
internal val Res.string.chat_title: StringResource by lazy {
      StringResource("string:chat_title", "chat_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1510, 46),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1486, 54),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1346, 46),
      ))
    }

@delegate:ResourceContentHash(-1_847_825_378)
internal val Res.string.chat_tooltip_body: StringResource by lazy {
      StringResource("string:chat_tooltip_body", "chat_tooltip_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1557, 177),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1541, 169),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1393, 145),
      ))
    }

@delegate:ResourceContentHash(472_724_310)
internal val Res.string.chat_tooltip_got_it: StringResource by lazy {
      StringResource("string:chat_tooltip_got_it", "chat_tooltip_got_it", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1735, 43),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1711, 39),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1539, 35),
      ))
    }

@delegate:ResourceContentHash(1_496_767_411)
internal val Res.string.chat_tooltip_title: StringResource by lazy {
      StringResource("string:chat_tooltip_title", "chat_tooltip_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1779, 70),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1751, 78),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1575, 62),
      ))
    }

@delegate:ResourceContentHash(-1_254_617_206)
internal val Res.string.clone: StringResource by lazy {
      StringResource("string:clone", "clone", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1850, 29),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1830, 25),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1638, 21),
      ))
    }

@delegate:ResourceContentHash(705_083_255)
internal val Res.string.common_back: StringResource by lazy {
      StringResource("string:common_back", "common_back", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1880, 31),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1856, 27),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1660, 27),
      ))
    }

@delegate:ResourceContentHash(1_256_515_541)
internal val Res.string.common_cancel: StringResource by lazy {
      StringResource("string:common_cancel", "common_cancel", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1912, 33),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1884, 33),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1688, 29),
      ))
    }

@delegate:ResourceContentHash(1_489_861_646)
internal val Res.string.common_delete: StringResource by lazy {
      StringResource("string:common_delete", "common_delete", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1946, 33),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1918, 33),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1718, 29),
      ))
    }

@delegate:ResourceContentHash(-2_117_755_791)
internal val Res.string.common_options_cd: StringResource by lazy {
      StringResource("string:common_options_cd", "common_options_cd", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 1980, 37),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1952, 37),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1748, 37),
      ))
    }

@delegate:ResourceContentHash(896_182_892)
internal val Res.string.common_restore: StringResource by lazy {
      StringResource("string:common_restore", "common_restore", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2018, 46),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 1990, 34),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1786, 34),
      ))
    }

@delegate:ResourceContentHash(-1_360_550_556)
internal val Res.string.common_search: StringResource by lazy {
      StringResource("string:common_search", "common_search", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2065, 29),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2025, 29),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1821, 29),
      ))
    }

@delegate:ResourceContentHash(1_448_770_601)
internal val Res.string.common_selected_cd: StringResource by lazy {
      StringResource("string:common_selected_cd", "common_selected_cd", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2095, 42),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2055, 42),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1851, 38),
      ))
    }

@delegate:ResourceContentHash(-1_569_232_595)
internal val Res.string.common_undo: StringResource by lazy {
      StringResource("string:common_undo", "common_undo", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2138, 35),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2098, 31),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1890, 27),
      ))
    }

@delegate:ResourceContentHash(1_641_042_913)
internal val Res.string.crash_close: StringResource by lazy {
      StringResource("string:crash_close", "crash_close", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2174, 39),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2130, 35),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1918, 31),
      ))
    }

@delegate:ResourceContentHash(-1_986_620_720)
internal val Res.string.crash_copied: StringResource by lazy {
      StringResource("string:crash_copied", "crash_copied", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2214, 72),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2166, 56),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 1950, 52),
      ))
    }

@delegate:ResourceContentHash(422_865_722)
internal val Res.string.crash_copy: StringResource by lazy {
      StringResource("string:crash_copy", "crash_copy", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2287, 42),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2223, 34),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2003, 30),
      ))
    }

@delegate:ResourceContentHash(139_707_381)
internal val Res.string.crash_no_log: StringResource by lazy {
      StringResource("string:crash_no_log", "crash_no_log", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2330, 64),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2258, 64),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2034, 52),
      ))
    }

@delegate:ResourceContentHash(-1_329_320_613)
internal val Res.string.crash_share: StringResource by lazy {
      StringResource("string:crash_share", "crash_share", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2395, 27),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2323, 31),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2087, 27),
      ))
    }

@delegate:ResourceContentHash(-2_041_462_401)
internal val Res.string.crash_subtitle: StringResource by lazy {
      StringResource("string:crash_subtitle", "crash_subtitle", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2423, 162),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2355, 142),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2115, 142),
      ))
    }

@delegate:ResourceContentHash(-1_027_859_831)
internal val Res.string.crash_title: StringResource by lazy {
      StringResource("string:crash_title", "crash_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2586, 47),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2498, 43),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2258, 35),
      ))
    }

@delegate:ResourceContentHash(-1_932_048_427)
internal val Res.string.delete_audio_confirm_body: StringResource by lazy {
      StringResource("string:delete_audio_confirm_body", "delete_audio_confirm_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2634, 149),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2542, 161),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2294, 141),
      ))
    }

@delegate:ResourceContentHash(669_240_376)
internal val Res.string.delete_audio_confirm_title: StringResource by lazy {
      StringResource("string:delete_audio_confirm_title", "delete_audio_confirm_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2784, 54),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2704, 58),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2436, 54),
      ))
    }

@delegate:ResourceContentHash(-2_057_017_944)
internal val Res.string.delete_audio_done: StringResource by lazy {
      StringResource("string:delete_audio_done", "delete_audio_done", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2839, 45),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2763, 45),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2491, 45),
      ))
    }

@delegate:ResourceContentHash(-538_690_958)
internal val Res.string.delete_audio_keep_text: StringResource by lazy {
      StringResource("string:delete_audio_keep_text", "delete_audio_keep_text", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2885, 70),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2809, 70),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2537, 62),
      ))
    }

@delegate:ResourceContentHash(972_924_777)
internal val Res.string.diagram_close: StringResource by lazy {
      StringResource("string:diagram_close", "diagram_close", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 2956, 49),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2880, 41),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2600, 41),
      ))
    }

@delegate:ResourceContentHash(1_611_242_825)
internal val Res.string.diagram_expand: StringResource by lazy {
      StringResource("string:diagram_expand", "diagram_expand", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 3006, 50),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2922, 46),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2642, 42),
      ))
    }

@delegate:ResourceContentHash(1_679_387_918)
internal val Res.string.diagram_render_error: StringResource by lazy {
      StringResource("string:diagram_render_error", "diagram_render_error", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 3057, 80),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 2969, 68),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2685, 68),
      ))
    }

@delegate:ResourceContentHash(-549_070_858)
internal val Res.string.duo_migration_current_theme: StringResource by lazy {
      StringResource("string:duo_migration_current_theme", "duo_migration_current_theme", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 3138, 59),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 3038, 51),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2754, 55),
      ))
    }

@delegate:ResourceContentHash(1_590_242_715)
internal val Res.string.duo_migration_duo_mode: StringResource by lazy {
      StringResource("string:duo_migration_duo_mode", "duo_migration_duo_mode", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 3198, 42),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 3090, 42),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2810, 42),
      ))
    }

@delegate:ResourceContentHash(805_490_888)
internal val Res.string.duo_migration_keep: StringResource by lazy {
      StringResource("string:duo_migration_keep", "duo_migration_keep", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 3241, 62),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 3133, 54),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2853, 50),
      ))
    }

@delegate:ResourceContentHash(512_271_701)
internal val Res.string.duo_migration_points: StringResource by lazy {
      StringResource("string:duo_migration_points", "duo_migration_points", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 3304, 212),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 3188, 216),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 2904, 204),
      ))
    }

@delegate:ResourceContentHash(-1_002_090_982)
internal val Res.string.duo_migration_subtitle: StringResource by lazy {
      StringResource("string:duo_migration_subtitle", "duo_migration_subtitle", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 3517, 106),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 3405, 106),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 3109, 102),
      ))
    }

@delegate:ResourceContentHash(2_140_878_246)
internal val Res.string.duo_migration_switch: StringResource by lazy {
      StringResource("string:duo_migration_switch", "duo_migration_switch", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 3624, 60),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 3512, 56),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 3212, 52),
      ))
    }

@delegate:ResourceContentHash(2_064_947_409)
internal val Res.string.duo_migration_title: StringResource by lazy {
      StringResource("string:duo_migration_title", "duo_migration_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 3685, 55),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 3569, 55),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 3265, 47),
      ))
    }

@delegate:ResourceContentHash(-43_777_346)
internal val Res.string.error_ai_empty_text: StringResource by lazy {
      StringResource("string:error_ai_empty_text", "error_ai_empty_text", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 3741, 99),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 3625, 99),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 3313, 99),
      ))
    }

@delegate:ResourceContentHash(1_912_369_700)
internal val Res.string.error_ai_empty_transcript: StringResource by lazy {
      StringResource("string:error_ai_empty_transcript", "error_ai_empty_transcript", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 3841, 117),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 3725, 105),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 3413, 113),
      ))
    }

@delegate:ResourceContentHash(359_474_462)
internal val Res.string.error_api_key_missing: StringResource by lazy {
      StringResource("string:error_api_key_missing", "error_api_key_missing", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 3959, 97),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 3831, 89),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 3527, 77),
      ))
    }

@delegate:ResourceContentHash(-1_465_761_209)
internal val Res.string.error_api_key_required_engine: StringResource by lazy {
      StringResource("string:error_api_key_required_engine", "error_api_key_required_engine", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 4057, 113),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 3921, 97),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 3605, 89),
      ))
    }

@delegate:ResourceContentHash(-1_465_761_209)
internal val Res.string.error_api_key_required_transcribe: StringResource by lazy {
      StringResource("string:error_api_key_required_transcribe", "error_api_key_required_transcribe", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 4171, 117),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 4019, 101),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 3695, 93),
      ))
    }

@delegate:ResourceContentHash(804_444_223)
internal val Res.string.error_audio_cannot_fit_groq: StringResource by lazy {
      StringResource("string:error_audio_cannot_fit_groq", "error_audio_cannot_fit_groq", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 4289, 147),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 4121, 139),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 3789, 135),
      ))
    }

@delegate:ResourceContentHash(-1_362_607_810)
internal val Res.string.error_audio_not_found_pending: StringResource by lazy {
      StringResource("string:error_audio_not_found_pending", "error_audio_not_found_pending", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 4437, 73),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 4261, 73),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 3925, 65),
      ))
    }

@delegate:ResourceContentHash(701_254_789)
internal val Res.string.error_audio_too_long_groq: StringResource by lazy {
      StringResource("string:error_audio_too_long_groq", "error_audio_too_long_groq", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 4511, 129),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 4335, 121),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 3991, 125),
      ))
    }

@delegate:ResourceContentHash(2_141_319_365)
internal val Res.string.error_compression_failed: StringResource by lazy {
      StringResource("string:error_compression_failed", "error_compression_failed", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 4641, 76),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 4457, 76),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4117, 68),
      ))
    }

@delegate:ResourceContentHash(963_205_404)
internal val Res.string.error_explain_failed: StringResource by lazy {
      StringResource("string:error_explain_failed", "error_explain_failed", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 4718, 104),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 4534, 100),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4186, 92),
      ))
    }

@delegate:ResourceContentHash(2_087_251_250)
internal val Res.string.error_file_exceeds_groq: StringResource by lazy {
      StringResource("string:error_file_exceeds_groq", "error_file_exceeds_groq", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 4823, 119),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 4635, 115),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4279, 127),
      ))
    }

@delegate:ResourceContentHash(1_744_659_948)
internal val Res.string.error_file_ready: StringResource by lazy {
      StringResource("string:error_file_ready", "error_file_ready", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 4943, 44),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 4751, 48),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4407, 40),
      ))
    }

@delegate:ResourceContentHash(-370_497_755)
internal val Res.string.error_generate_binot_failed: StringResource by lazy {
      StringResource("string:error_generate_binot_failed", "error_generate_binot_failed", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 4988, 91),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 4800, 75),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4448, 75),
      ))
    }

@delegate:ResourceContentHash(360_352_061)
internal val Res.string.error_no_audio_to_reanalyze: StringResource by lazy {
      StringResource("string:error_no_audio_to_reanalyze", "error_no_audio_to_reanalyze", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5080, 83),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 4876, 75),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4524, 75),
      ))
    }

@delegate:ResourceContentHash(-1_438_482_891)
internal val Res.string.error_no_speech_detected: StringResource by lazy {
      StringResource("string:error_no_speech_detected", "error_no_speech_detected", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5164, 92),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 4952, 88),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4600, 88),
      ))
    }

@delegate:ResourceContentHash(983_698_572)
internal val Res.string.error_note_empty: StringResource by lazy {
      StringResource("string:error_note_empty", "error_note_empty", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5257, 44),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5041, 56),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4689, 44),
      ))
    }

@delegate:ResourceContentHash(1_232_082_839)
internal val Res.string.history_all_notes: StringResource by lazy {
      StringResource("string:history_all_notes", "history_all_notes", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5302, 41),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5098, 45),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4734, 37),
      ))
    }

@delegate:ResourceContentHash(-1_774_868_306)
internal val Res.string.history_close_cd: StringResource by lazy {
      StringResource("string:history_close_cd", "history_close_cd", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5344, 40),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5144, 32),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4772, 32),
      ))
    }

@delegate:ResourceContentHash(-195_107_296)
internal val Res.string.history_create: StringResource by lazy {
      StringResource("string:history_create", "history_create", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5442, 34),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5234, 30),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4858, 30),
      ))
    }

@delegate:ResourceContentHash(236_418_240)
internal val Res.string.history_create_label: StringResource by lazy {
      StringResource("string:history_create_label", "history_create_label", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5385, 56),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5177, 56),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4805, 52),
      ))
    }

@delegate:ResourceContentHash(853_227_668)
internal val Res.string.history_delete_label: StringResource by lazy {
      StringResource("string:history_delete_label", "history_delete_label", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5692, 48),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5464, 52),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5072, 44),
      ))
    }

@delegate:ResourceContentHash(-1_310_600_734)
internal val Res.string.history_delete_labels_body: StringResource by lazy {
      StringResource("string:history_delete_labels_body", "history_delete_labels_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5477, 158),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5265, 138),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 4889, 126),
      ))
    }

@delegate:ResourceContentHash(1_000_770_333)
internal val Res.string.history_delete_labels_title: StringResource by lazy {
      StringResource("string:history_delete_labels_title", "history_delete_labels_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5636, 55),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5404, 59),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5016, 55),
      ))
    }

@delegate:ResourceContentHash(-1_071_908_033)
internal val Res.string.history_delete_notes_body: StringResource by lazy {
      StringResource("string:history_delete_notes_body", "history_delete_notes_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5741, 89),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5517, 89),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5117, 93),
      ))
    }

@delegate:ResourceContentHash(-1_979_073_342)
internal val Res.string.history_delete_notes_title: StringResource by lazy {
      StringResource("string:history_delete_notes_title", "history_delete_notes_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5831, 58),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5607, 54),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5211, 50),
      ))
    }

@delegate:ResourceContentHash(-1_763_544_796)
internal val Res.string.history_drawer_subtitle: StringResource by lazy {
      StringResource("string:history_drawer_subtitle", "history_drawer_subtitle", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5890, 95),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5662, 83),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5262, 83),
      ))
    }

@delegate:ResourceContentHash(-1_018_727_210)
internal val Res.string.history_drawer_title: StringResource by lazy {
      StringResource("string:history_drawer_title", "history_drawer_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 5986, 52),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5746, 48),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5346, 44),
      ))
    }

@delegate:ResourceContentHash(1_904_172_603)
internal val Res.string.history_drop_subtitle: StringResource by lazy {
      StringResource("string:history_drop_subtitle", "history_drop_subtitle", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6039, 73),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5795, 77),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5391, 69),
      ))
    }

@delegate:ResourceContentHash(-1_548_739_495)
internal val Res.string.history_drop_to_import: StringResource by lazy {
      StringResource("string:history_drop_to_import", "history_drop_to_import", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6113, 70),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5873, 70),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5461, 58),
      ))
    }

@delegate:ResourceContentHash(-1_525_606_864)
internal val Res.string.history_edit_label: StringResource by lazy {
      StringResource("string:history_edit_label", "history_edit_label", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6184, 50),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5944, 46),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5520, 42),
      ))
    }

@delegate:ResourceContentHash(-2_042_585_833)
internal val Res.string.history_empty_subtitle: StringResource by lazy {
      StringResource("string:history_empty_subtitle", "history_empty_subtitle", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6235, 102),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 5991, 98),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5563, 106),
      ))
    }

@delegate:ResourceContentHash(727_728_252)
internal val Res.string.history_empty_title: StringResource by lazy {
      StringResource("string:history_empty_title", "history_empty_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6338, 51),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6090, 55),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5670, 43),
      ))
    }

@delegate:ResourceContentHash(-219_017_044)
internal val Res.string.history_fab_import: StringResource by lazy {
      StringResource("string:history_fab_import", "history_fab_import", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6390, 50),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6146, 50),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5714, 42),
      ))
    }

@delegate:ResourceContentHash(-961_466_422)
internal val Res.string.history_label_color: StringResource by lazy {
      StringResource("string:history_label_color", "history_label_color", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6441, 35),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6197, 35),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5757, 35),
      ))
    }

@delegate:ResourceContentHash(-1_478_685_664)
internal val Res.string.history_label_edit_cd: StringResource by lazy {
      StringResource("string:history_label_edit_cd", "history_label_edit_cd", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6477, 65),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6233, 61),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5793, 57),
      ))
    }

@delegate:ResourceContentHash(895_610_512)
internal val Res.string.history_label_name: StringResource by lazy {
      StringResource("string:history_label_name", "history_label_name", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6543, 42),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6295, 54),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5851, 42),
      ))
    }

@delegate:ResourceContentHash(767_860_379)
internal val Res.string.history_labels_delete_cd: StringResource by lazy {
      StringResource("string:history_labels_delete_cd", "history_labels_delete_cd", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6586, 72),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6350, 76),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5894, 64),
      ))
    }

@delegate:ResourceContentHash(1_784_486_020)
internal val Res.string.history_labels_header: StringResource by lazy {
      StringResource("string:history_labels_header", "history_labels_header", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6659, 37),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6427, 41),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5959, 37),
      ))
    }

@delegate:ResourceContentHash(-466_284_389)
internal val Res.string.history_labels_multiselect_cd: StringResource by lazy {
      StringResource("string:history_labels_multiselect_cd", "history_labels_multiselect_cd", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6697, 73),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6469, 77),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 5997, 65),
      ))
    }

@delegate:ResourceContentHash(-1_649_807_001)
internal val Res.string.history_menu_cd: StringResource by lazy {
      StringResource("string:history_menu_cd", "history_menu_cd", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6771, 31),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6547, 31),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 6063, 31),
      ))
    }

@delegate:ResourceContentHash(-2_045_281_741)
internal val Res.string.history_no_results_subtitle: StringResource by lazy {
      StringResource("string:history_no_results_subtitle", "history_no_results_subtitle", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6803, 115),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6579, 99),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 6095, 103),
      ))
    }

@delegate:ResourceContentHash(-1_733_652_230)
internal val Res.string.history_no_results_title: StringResource by lazy {
      StringResource("string:history_no_results_title", "history_no_results_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6919, 56),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6679, 52),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 6199, 48),
      ))
    }

@delegate:ResourceContentHash(795_550_193)
internal val Res.string.history_save: StringResource by lazy {
      StringResource("string:history_save", "history_save", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 6976, 32),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6732, 32),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 6248, 28),
      ))
    }

@delegate:ResourceContentHash(-112_735_830)
internal val Res.string.history_search_placeholder: StringResource by lazy {
      StringResource("string:history_search_placeholder", "history_search_placeholder", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 7009, 58),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6765, 54),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 6277, 54),
      ))
    }

@delegate:ResourceContentHash(610_325_054)
internal val Res.string.history_section_collection: StringResource by lazy {
      StringResource("string:history_section_collection", "history_section_collection", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 7068, 46),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6820, 50),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 6332, 50),
      ))
    }

@delegate:ResourceContentHash(-342_836_226)
internal val Res.string.history_section_pinned: StringResource by lazy {
      StringResource("string:history_section_pinned", "history_section_pinned", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 7115, 46),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6871, 42),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 6383, 38),
      ))
    }

@delegate:ResourceContentHash(-1_310_104_282)
internal val Res.string.history_selected_count: StringResource by lazy {
      StringResource("string:history_selected_count", "history_selected_count", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 7162, 54),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6914, 58),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 6422, 50),
      ))
    }

@delegate:ResourceContentHash(2_077_460_254)
internal val Res.string.history_sort_alpha: StringResource by lazy {
      StringResource("string:history_sort_alpha", "history_sort_alpha", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 7217, 34),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 6973, 34),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 6473, 34),
      ))
    }

@delegate:ResourceContentHash(-1_056_644_030)
internal val Res.string.history_sort_by: StringResource by lazy {
      StringResource("string:history_sort_by", "history_sort_by", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 7252, 43),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 7008, 39),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 6508, 35),
      ))
    }

@delegate:ResourceContentHash(-1_932_590_187)
internal val Res.string.history_toggle_view_cd: StringResource by lazy {
      StringResource("string:history_toggle_view_cd", "history_toggle_view_cd", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 7296, 62),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 7048, 62),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 6544, 54),
      ))
    }

@delegate:ResourceContentHash(745_850_593)
internal val Res.string.history_view_grid: StringResource by lazy {
      StringResource("string:history_view_grid", "history_view_grid", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 7359, 33),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 7111, 41),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 6599, 33),
      ))
    }

@InternalResourceApi
internal fun _collectCommonMainString0Resources(map: MutableMap<String, StringResource>) {
  map.put("app_name", Res.string.app_name)
  map.put("backup_failed", Res.string.backup_failed)
  map.put("backup_legacy_failed", Res.string.backup_legacy_failed)
  map.put("backup_legacy_successful", Res.string.backup_legacy_successful)
  map.put("backup_successful", Res.string.backup_successful)
  map.put("chat_clear_cd", Res.string.chat_clear_cd)
  map.put("chat_clear_confirm_body", Res.string.chat_clear_confirm_body)
  map.put("chat_clear_confirm_title", Res.string.chat_clear_confirm_title)
  map.put("chat_clear_confirm_yes", Res.string.chat_clear_confirm_yes)
  map.put("chat_empty_state", Res.string.chat_empty_state)
  map.put("chat_limit_reached", Res.string.chat_limit_reached)
  map.put("chat_menu_item", Res.string.chat_menu_item)
  map.put("chat_placeholder", Res.string.chat_placeholder)
  map.put("chat_send_cd", Res.string.chat_send_cd)
  map.put("chat_thinking", Res.string.chat_thinking)
  map.put("chat_title", Res.string.chat_title)
  map.put("chat_tooltip_body", Res.string.chat_tooltip_body)
  map.put("chat_tooltip_got_it", Res.string.chat_tooltip_got_it)
  map.put("chat_tooltip_title", Res.string.chat_tooltip_title)
  map.put("clone", Res.string.clone)
  map.put("common_back", Res.string.common_back)
  map.put("common_cancel", Res.string.common_cancel)
  map.put("common_delete", Res.string.common_delete)
  map.put("common_options_cd", Res.string.common_options_cd)
  map.put("common_restore", Res.string.common_restore)
  map.put("common_search", Res.string.common_search)
  map.put("common_selected_cd", Res.string.common_selected_cd)
  map.put("common_undo", Res.string.common_undo)
  map.put("crash_close", Res.string.crash_close)
  map.put("crash_copied", Res.string.crash_copied)
  map.put("crash_copy", Res.string.crash_copy)
  map.put("crash_no_log", Res.string.crash_no_log)
  map.put("crash_share", Res.string.crash_share)
  map.put("crash_subtitle", Res.string.crash_subtitle)
  map.put("crash_title", Res.string.crash_title)
  map.put("delete_audio_confirm_body", Res.string.delete_audio_confirm_body)
  map.put("delete_audio_confirm_title", Res.string.delete_audio_confirm_title)
  map.put("delete_audio_done", Res.string.delete_audio_done)
  map.put("delete_audio_keep_text", Res.string.delete_audio_keep_text)
  map.put("diagram_close", Res.string.diagram_close)
  map.put("diagram_expand", Res.string.diagram_expand)
  map.put("diagram_render_error", Res.string.diagram_render_error)
  map.put("duo_migration_current_theme", Res.string.duo_migration_current_theme)
  map.put("duo_migration_duo_mode", Res.string.duo_migration_duo_mode)
  map.put("duo_migration_keep", Res.string.duo_migration_keep)
  map.put("duo_migration_points", Res.string.duo_migration_points)
  map.put("duo_migration_subtitle", Res.string.duo_migration_subtitle)
  map.put("duo_migration_switch", Res.string.duo_migration_switch)
  map.put("duo_migration_title", Res.string.duo_migration_title)
  map.put("error_ai_empty_text", Res.string.error_ai_empty_text)
  map.put("error_ai_empty_transcript", Res.string.error_ai_empty_transcript)
  map.put("error_api_key_missing", Res.string.error_api_key_missing)
  map.put("error_api_key_required_engine", Res.string.error_api_key_required_engine)
  map.put("error_api_key_required_transcribe", Res.string.error_api_key_required_transcribe)
  map.put("error_audio_cannot_fit_groq", Res.string.error_audio_cannot_fit_groq)
  map.put("error_audio_not_found_pending", Res.string.error_audio_not_found_pending)
  map.put("error_audio_too_long_groq", Res.string.error_audio_too_long_groq)
  map.put("error_compression_failed", Res.string.error_compression_failed)
  map.put("error_explain_failed", Res.string.error_explain_failed)
  map.put("error_file_exceeds_groq", Res.string.error_file_exceeds_groq)
  map.put("error_file_ready", Res.string.error_file_ready)
  map.put("error_generate_binot_failed", Res.string.error_generate_binot_failed)
  map.put("error_no_audio_to_reanalyze", Res.string.error_no_audio_to_reanalyze)
  map.put("error_no_speech_detected", Res.string.error_no_speech_detected)
  map.put("error_note_empty", Res.string.error_note_empty)
  map.put("history_all_notes", Res.string.history_all_notes)
  map.put("history_close_cd", Res.string.history_close_cd)
  map.put("history_create", Res.string.history_create)
  map.put("history_create_label", Res.string.history_create_label)
  map.put("history_delete_label", Res.string.history_delete_label)
  map.put("history_delete_labels_body", Res.string.history_delete_labels_body)
  map.put("history_delete_labels_title", Res.string.history_delete_labels_title)
  map.put("history_delete_notes_body", Res.string.history_delete_notes_body)
  map.put("history_delete_notes_title", Res.string.history_delete_notes_title)
  map.put("history_drawer_subtitle", Res.string.history_drawer_subtitle)
  map.put("history_drawer_title", Res.string.history_drawer_title)
  map.put("history_drop_subtitle", Res.string.history_drop_subtitle)
  map.put("history_drop_to_import", Res.string.history_drop_to_import)
  map.put("history_edit_label", Res.string.history_edit_label)
  map.put("history_empty_subtitle", Res.string.history_empty_subtitle)
  map.put("history_empty_title", Res.string.history_empty_title)
  map.put("history_fab_import", Res.string.history_fab_import)
  map.put("history_label_color", Res.string.history_label_color)
  map.put("history_label_edit_cd", Res.string.history_label_edit_cd)
  map.put("history_label_name", Res.string.history_label_name)
  map.put("history_labels_delete_cd", Res.string.history_labels_delete_cd)
  map.put("history_labels_header", Res.string.history_labels_header)
  map.put("history_labels_multiselect_cd", Res.string.history_labels_multiselect_cd)
  map.put("history_menu_cd", Res.string.history_menu_cd)
  map.put("history_no_results_subtitle", Res.string.history_no_results_subtitle)
  map.put("history_no_results_title", Res.string.history_no_results_title)
  map.put("history_save", Res.string.history_save)
  map.put("history_search_placeholder", Res.string.history_search_placeholder)
  map.put("history_section_collection", Res.string.history_section_collection)
  map.put("history_section_pinned", Res.string.history_section_pinned)
  map.put("history_selected_count", Res.string.history_selected_count)
  map.put("history_sort_alpha", Res.string.history_sort_alpha)
  map.put("history_sort_by", Res.string.history_sort_by)
  map.put("history_toggle_view_cd", Res.string.history_toggle_view_cd)
  map.put("history_view_grid", Res.string.history_view_grid)
}
