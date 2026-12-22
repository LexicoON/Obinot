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

@delegate:ResourceContentHash(800_117_290)
internal val Res.string.settings_auto_compression: StringResource by lazy {
      StringResource("string:settings_auto_compression", "settings_auto_compression", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 28894, 49),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 27878, 49),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 26294, 49),
      ))
    }

@delegate:ResourceContentHash(-1_655_894_331)
internal val Res.string.settings_auto_compression_desc: StringResource by lazy {
      StringResource("string:settings_auto_compression_desc", "settings_auto_compression_desc", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 28791, 102),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 27779, 98),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 26203, 90),
      ))
    }

@delegate:ResourceContentHash(200_002_799)
internal val Res.string.settings_auto_process: StringResource by lazy {
      StringResource("string:settings_auto_process", "settings_auto_process", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29047, 53),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28019, 49),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 26443, 45),
      ))
    }

@delegate:ResourceContentHash(-1_186_963_638)
internal val Res.string.settings_auto_process_desc: StringResource by lazy {
      StringResource("string:settings_auto_process_desc", "settings_auto_process_desc", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 28944, 102),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 27928, 90),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 26344, 98),
      ))
    }

@delegate:ResourceContentHash(-1_817_524_839)
internal val Res.string.settings_backup: StringResource by lazy {
      StringResource("string:settings_backup", "settings_backup", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29304, 31),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28300, 35),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 26680, 31),
      ))
    }

@delegate:ResourceContentHash(2_077_060_763)
internal val Res.string.settings_backup_about_summary: StringResource by lazy {
      StringResource("string:settings_backup_about_summary", "settings_backup_about_summary", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29101, 73),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28069, 101),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 26489, 73),
      ))
    }

@delegate:ResourceContentHash(155_212_151)
internal val Res.string.settings_backup_card_title: StringResource by lazy {
      StringResource("string:settings_backup_card_title", "settings_backup_card_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29175, 70),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28171, 66),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 26563, 58),
      ))
    }

@delegate:ResourceContentHash(-537_049_729)
internal val Res.string.settings_backup_legacy_button: StringResource by lazy {
      StringResource("string:settings_backup_legacy_button", "settings_backup_legacy_button", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29246, 57),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28238, 61),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 26622, 57),
      ))
    }

@delegate:ResourceContentHash(-1_987_135_075)
internal val Res.string.settings_blur: StringResource by lazy {
      StringResource("string:settings_blur", "settings_blur", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29483, 49),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28507, 49),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 26855, 37),
      ))
    }

@delegate:ResourceContentHash(59_131_747)
internal val Res.string.settings_blur_desc: StringResource by lazy {
      StringResource("string:settings_blur_desc", "settings_blur_desc", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29336, 146),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28336, 170),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 26712, 142),
      ))
    }

@delegate:ResourceContentHash(547_009_328)
internal val Res.string.settings_check_update: StringResource by lazy {
      StringResource("string:settings_check_update", "settings_check_update", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29533, 49),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28557, 57),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 26893, 45),
      ))
    }

@delegate:ResourceContentHash(-516_764_853)
internal val Res.string.settings_color_palette: StringResource by lazy {
      StringResource("string:settings_color_palette", "settings_color_palette", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29659, 46),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28699, 54),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 27019, 50),
      ))
    }

@delegate:ResourceContentHash(1_575_573_153)
internal val Res.string.settings_color_palette_desc: StringResource by lazy {
      StringResource("string:settings_color_palette_desc", "settings_color_palette_desc", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29583, 75),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28615, 83),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 26939, 79),
      ))
    }

@delegate:ResourceContentHash(-78_381_523)
internal val Res.string.settings_color_style: StringResource by lazy {
      StringResource("string:settings_color_style", "settings_color_style", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29706, 36),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28754, 36),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 27070, 36),
      ))
    }

@delegate:ResourceContentHash(-2_015_350_613)
internal val Res.string.settings_compression_balanced: StringResource by lazy {
      StringResource("string:settings_compression_balanced", "settings_compression_balanced", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29743, 53),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28791, 53),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 27107, 49),
      ))
    }

@delegate:ResourceContentHash(1_506_519_620)
internal val Res.string.settings_compression_max: StringResource by lazy {
      StringResource("string:settings_compression_max", "settings_compression_max", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29797, 44),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28845, 44),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 27157, 36),
      ))
    }

@delegate:ResourceContentHash(-380_445_958)
internal val Res.string.settings_compression_off: StringResource by lazy {
      StringResource("string:settings_compression_off", "settings_compression_off", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29842, 36),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28890, 44),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 27194, 36),
      ))
    }

@delegate:ResourceContentHash(-1_974_624_322)
internal val Res.string.settings_dialog_accurate_body: StringResource by lazy {
      StringResource("string:settings_dialog_accurate_body", "settings_dialog_accurate_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 29879, 333),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 28935, 293),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 27231, 293),
      ))
    }

@delegate:ResourceContentHash(-1_644_734_906)
internal val Res.string.settings_dialog_accurate_title: StringResource by lazy {
      StringResource("string:settings_dialog_accurate_title", "settings_dialog_accurate_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 30213, 58),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 29229, 54),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 27525, 58),
      ))
    }

@delegate:ResourceContentHash(-1_115_805_249)
internal val Res.string.settings_dialog_analyze_body: StringResource by lazy {
      StringResource("string:settings_dialog_analyze_body", "settings_dialog_analyze_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 30272, 228),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 29284, 248),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 27584, 200),
      ))
    }

@delegate:ResourceContentHash(-1_438_814_735)
internal val Res.string.settings_dialog_analyze_title: StringResource by lazy {
      StringResource("string:settings_dialog_analyze_title", "settings_dialog_analyze_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 30501, 53),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 29533, 49),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 27785, 49),
      ))
    }

@delegate:ResourceContentHash(2_098_632_824)
internal val Res.string.settings_dialog_apply_body: StringResource by lazy {
      StringResource("string:settings_dialog_apply_body", "settings_dialog_apply_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 30555, 414),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 29583, 390),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 27835, 354),
      ))
    }

@delegate:ResourceContentHash(1_154_051_472)
internal val Res.string.settings_dialog_apply_button: StringResource by lazy {
      StringResource("string:settings_dialog_apply_button", "settings_dialog_apply_button", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 30970, 64),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 29974, 60),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 28190, 52),
      ))
    }

@delegate:ResourceContentHash(-1_449_208_826)
internal val Res.string.settings_dialog_apply_title: StringResource by lazy {
      StringResource("string:settings_dialog_apply_title", "settings_dialog_apply_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 31035, 87),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 30035, 87),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 28243, 71),
      ))
    }

@delegate:ResourceContentHash(46_187_457)
internal val Res.string.settings_dialog_backup: StringResource by lazy {
      StringResource("string:settings_dialog_backup", "settings_dialog_backup", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 31965, 46),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 30901, 54),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 29077, 46),
      ))
    }

@delegate:ResourceContentHash(-418_135_294)
internal val Res.string.settings_dialog_backup_full_body: StringResource by lazy {
      StringResource("string:settings_dialog_backup_full_body", "settings_dialog_backup_full_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 31123, 368),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 30123, 332),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 28315, 332),
      ))
    }

@delegate:ResourceContentHash(426_238_187)
internal val Res.string.settings_dialog_backup_full_title: StringResource by lazy {
      StringResource("string:settings_dialog_backup_full_title", "settings_dialog_backup_full_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 31492, 89),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 30456, 81),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 28648, 73),
      ))
    }

@delegate:ResourceContentHash(-1_630_469_044)
internal val Res.string.settings_dialog_backup_legacy_body: StringResource by lazy {
      StringResource("string:settings_dialog_backup_legacy_body", "settings_dialog_backup_legacy_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 31582, 302),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 30538, 278),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 28722, 274),
      ))
    }

@delegate:ResourceContentHash(-642_903_176)
internal val Res.string.settings_dialog_backup_legacy_title: StringResource by lazy {
      StringResource("string:settings_dialog_backup_legacy_title", "settings_dialog_backup_legacy_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 31885, 79),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 30817, 83),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 28997, 79),
      ))
    }

@delegate:ResourceContentHash(1_629_792_095)
internal val Res.string.settings_dialog_bullets_body: StringResource by lazy {
      StringResource("string:settings_dialog_bullets_body", "settings_dialog_bullets_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 32012, 208),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 30956, 208),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 29124, 180),
      ))
    }

@delegate:ResourceContentHash(533_266_659)
internal val Res.string.settings_dialog_bullets_title: StringResource by lazy {
      StringResource("string:settings_dialog_bullets_title", "settings_dialog_bullets_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 32221, 53),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 31165, 45),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 29305, 49),
      ))
    }

@delegate:ResourceContentHash(-516_764_853)
internal val Res.string.settings_dialog_color_palette: StringResource by lazy {
      StringResource("string:settings_dialog_color_palette", "settings_dialog_color_palette", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 33126, 53),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 32030, 61),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 30118, 57),
      ))
    }

@delegate:ResourceContentHash(727_774_752)
internal val Res.string.settings_dialog_color_palette_body: StringResource by lazy {
      StringResource("string:settings_dialog_color_palette_body", "settings_dialog_color_palette_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 32275, 850),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 31211, 818),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 29355, 762),
      ))
    }

@delegate:ResourceContentHash(-483_904_007)
internal val Res.string.settings_dialog_compression_balanced_body: StringResource by lazy {
      StringResource("string:settings_dialog_compression_balanced_body", "settings_dialog_compression_balanced_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 33180, 141),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 32092, 149),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 30176, 137),
      ))
    }

@delegate:ResourceContentHash(-1_152_804_202)
internal val Res.string.settings_dialog_compression_balanced_title: StringResource by lazy {
      StringResource("string:settings_dialog_compression_balanced_title", "settings_dialog_compression_balanced_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 33322, 74),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 32242, 78),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 30314, 74),
      ))
    }

@delegate:ResourceContentHash(1_256_832_183)
internal val Res.string.settings_dialog_compression_body: StringResource by lazy {
      StringResource("string:settings_dialog_compression_body", "settings_dialog_compression_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 33397, 280),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 32321, 308),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 30389, 264),
      ))
    }

@delegate:ResourceContentHash(355_671_752)
internal val Res.string.settings_dialog_compression_max_body: StringResource by lazy {
      StringResource("string:settings_dialog_compression_max_body", "settings_dialog_compression_max_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 33678, 160),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 32630, 152),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 30654, 132),
      ))
    }

@delegate:ResourceContentHash(1_734_744_506)
internal val Res.string.settings_dialog_compression_max_title: StringResource by lazy {
      StringResource("string:settings_dialog_compression_max_title", "settings_dialog_compression_max_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 33839, 65),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 32783, 65),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 30787, 65),
      ))
    }

@delegate:ResourceContentHash(33_225_527)
internal val Res.string.settings_dialog_compression_off_body: StringResource by lazy {
      StringResource("string:settings_dialog_compression_off_body", "settings_dialog_compression_off_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 33905, 128),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 32849, 128),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 30853, 112),
      ))
    }

@delegate:ResourceContentHash(-380_445_958)
internal val Res.string.settings_dialog_compression_off_title: StringResource by lazy {
      StringResource("string:settings_dialog_compression_off_title", "settings_dialog_compression_off_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 34034, 49),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 32978, 57),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 30966, 49),
      ))
    }

@delegate:ResourceContentHash(-1_023_175_170)
internal val Res.string.settings_dialog_compression_tip: StringResource by lazy {
      StringResource("string:settings_dialog_compression_tip", "settings_dialog_compression_tip", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 34084, 243),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 33036, 239),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 31016, 203),
      ))
    }

@delegate:ResourceContentHash(-942_430_655)
internal val Res.string.settings_dialog_dynamic_body: StringResource by lazy {
      StringResource("string:settings_dialog_dynamic_body", "settings_dialog_dynamic_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 34328, 244),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 33276, 216),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 31220, 192),
      ))
    }

@delegate:ResourceContentHash(1_841_393_405)
internal val Res.string.settings_dialog_dynamic_title: StringResource by lazy {
      StringResource("string:settings_dialog_dynamic_title", "settings_dialog_dynamic_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 34573, 49),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 33493, 49),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 31413, 49),
      ))
    }

@delegate:ResourceContentHash(-677_137_900)
internal val Res.string.settings_dialog_fast_body: StringResource by lazy {
      StringResource("string:settings_dialog_fast_body", "settings_dialog_fast_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 34623, 257),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 33543, 269),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 31463, 221),
      ))
    }

@delegate:ResourceContentHash(308_692_126)
internal val Res.string.settings_dialog_fast_title: StringResource by lazy {
      StringResource("string:settings_dialog_fast_title", "settings_dialog_fast_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 34881, 54),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 33813, 50),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 31685, 46),
      ))
    }

@delegate:ResourceContentHash(395_742_276)
internal val Res.string.settings_dialog_formats: StringResource by lazy {
      StringResource("string:settings_dialog_formats", "settings_dialog_formats", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 35172, 51),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 34060, 55),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 31924, 51),
      ))
    }

@delegate:ResourceContentHash(737_381_834)
internal val Res.string.settings_dialog_formats_tip: StringResource by lazy {
      StringResource("string:settings_dialog_formats_tip", "settings_dialog_formats_tip", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 34936, 235),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 33864, 195),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 31732, 191),
      ))
    }

@delegate:ResourceContentHash(420_542_085)
internal val Res.string.settings_dialog_gemini_body: StringResource by lazy {
      StringResource("string:settings_dialog_gemini_body", "settings_dialog_gemini_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 35224, 335),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 34116, 359),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 31976, 307),
      ))
    }

@delegate:ResourceContentHash(-230_732_293)
internal val Res.string.settings_dialog_gemini_title: StringResource by lazy {
      StringResource("string:settings_dialog_gemini_title", "settings_dialog_gemini_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 35560, 56),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 34476, 56),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 32284, 56),
      ))
    }

@delegate:ResourceContentHash(472_724_310)
internal val Res.string.settings_dialog_got_it: StringResource by lazy {
      StringResource("string:settings_dialog_got_it", "settings_dialog_got_it", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 35617, 46),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 34533, 42),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 32341, 38),
      ))
    }

@delegate:ResourceContentHash(1_669_679_194)
internal val Res.string.settings_dialog_groq_body: StringResource by lazy {
      StringResource("string:settings_dialog_groq_body", "settings_dialog_groq_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 35664, 357),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 34576, 345),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 32380, 333),
      ))
    }

@delegate:ResourceContentHash(-872_899_077)
internal val Res.string.settings_dialog_groq_title: StringResource by lazy {
      StringResource("string:settings_dialog_groq_title", "settings_dialog_groq_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 36022, 46),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 34922, 46),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 32714, 46),
      ))
    }

@delegate:ResourceContentHash(748_347_013)
internal val Res.string.settings_dialog_paragraphs_body: StringResource by lazy {
      StringResource("string:settings_dialog_paragraphs_body", "settings_dialog_paragraphs_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 36069, 227),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 34969, 195),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 32761, 191),
      ))
    }

@delegate:ResourceContentHash(-203_452_339)
internal val Res.string.settings_dialog_paragraphs_title: StringResource by lazy {
      StringResource("string:settings_dialog_paragraphs_title", "settings_dialog_paragraphs_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 36297, 52),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 35165, 52),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 32953, 56),
      ))
    }

@delegate:ResourceContentHash(2_026_184_155)
internal val Res.string.settings_dialog_providers: StringResource by lazy {
      StringResource("string:settings_dialog_providers", "settings_dialog_providers", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 36350, 49),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 35218, 57),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 33010, 49),
      ))
    }

@delegate:ResourceContentHash(199_975_154)
internal val Res.string.settings_dialog_summary_body: StringResource by lazy {
      StringResource("string:settings_dialog_summary_body", "settings_dialog_summary_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 36400, 216),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 35276, 188),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 33060, 184),
      ))
    }

@delegate:ResourceContentHash(638_215_104)
internal val Res.string.settings_dialog_summary_title: StringResource by lazy {
      StringResource("string:settings_dialog_summary_title", "settings_dialog_summary_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 36617, 57),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 35465, 49),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 33245, 49),
      ))
    }

@delegate:ResourceContentHash(-187_122_565)
internal val Res.string.settings_dialog_tasks: StringResource by lazy {
      StringResource("string:settings_dialog_tasks", "settings_dialog_tasks", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 36675, 57),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 35515, 61),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 33295, 53),
      ))
    }

@delegate:ResourceContentHash(-1_496_807_691)
internal val Res.string.settings_dialog_tidy_body: StringResource by lazy {
      StringResource("string:settings_dialog_tidy_body", "settings_dialog_tidy_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 36733, 233),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 35577, 221),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 33349, 201),
      ))
    }

@delegate:ResourceContentHash(1_215_566_969)
internal val Res.string.settings_dialog_tidy_title: StringResource by lazy {
      StringResource("string:settings_dialog_tidy_title", "settings_dialog_tidy_title", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 36967, 50),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 35799, 46),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 33551, 46),
      ))
    }

@delegate:ResourceContentHash(-136_677_843)
internal val Res.string.settings_dialog_warning: StringResource by lazy {
      StringResource("string:settings_dialog_warning", "settings_dialog_warning", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 37184, 43),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 36012, 47),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 33756, 43),
      ))
    }

@delegate:ResourceContentHash(-1_775_912_539)
internal val Res.string.settings_dialog_warning_body: StringResource by lazy {
      StringResource("string:settings_dialog_warning_body", "settings_dialog_warning_body", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 37018, 108),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 35846, 112),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 33598, 104),
      ))
    }

@delegate:ResourceContentHash(593_654_575)
internal val Res.string.settings_dialog_warning_continue: StringResource by lazy {
      StringResource("string:settings_dialog_warning_continue", "settings_dialog_warning_continue", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 37127, 56),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 35959, 52),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 33703, 52),
      ))
    }

@delegate:ResourceContentHash(917_221_863)
internal val Res.string.settings_downloading: StringResource by lazy {
      StringResource("string:settings_downloading", "settings_downloading", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 37306, 56),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 36126, 44),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 33866, 44),
      ))
    }

@delegate:ResourceContentHash(1_936_902_694)
internal val Res.string.settings_downloading_progress: StringResource by lazy {
      StringResource("string:settings_downloading_progress", "settings_downloading_progress", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 37228, 77),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 36060, 65),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 33800, 65),
      ))
    }

@delegate:ResourceContentHash(469_966_587)
internal val Res.string.settings_dynamic_bullets: StringResource by lazy {
      StringResource("string:settings_dynamic_bullets", "settings_dynamic_bullets", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 37363, 304),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 36171, 320),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 33911, 288),
      ))
    }

@delegate:ResourceContentHash(-1_302_614_061)
internal val Res.string.settings_dynamic_desc: StringResource by lazy {
      StringResource("string:settings_dynamic_desc", "settings_dynamic_desc", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 37668, 213),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 36492, 185),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 34200, 189),
      ))
    }

@delegate:ResourceContentHash(-1_088_377_200)
internal val Res.string.settings_dynamic_gemini_status: StringResource by lazy {
      StringResource("string:settings_dynamic_gemini_status", "settings_dynamic_gemini_status", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 37882, 74),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 36678, 74),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 34390, 66),
      ))
    }

@delegate:ResourceContentHash(183_611_103)
internal val Res.string.settings_dynamic_groq_status: StringResource by lazy {
      StringResource("string:settings_dynamic_groq_status", "settings_dynamic_groq_status", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 37957, 72),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 36753, 68),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 34457, 60),
      ))
    }

@delegate:ResourceContentHash(-919_021_118)
internal val Res.string.settings_fast: StringResource by lazy {
      StringResource("string:settings_fast", "settings_fast", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38030, 33),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 36822, 33),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 34518, 29),
      ))
    }

@delegate:ResourceContentHash(-433_789_627)
internal val Res.string.settings_full_backup: StringResource by lazy {
      StringResource("string:settings_full_backup", "settings_full_backup", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38150, 56),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 36942, 52),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 34630, 44),
      ))
    }

@delegate:ResourceContentHash(-1_558_034_600)
internal val Res.string.settings_full_backup_desc: StringResource by lazy {
      StringResource("string:settings_full_backup_desc", "settings_full_backup_desc", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38064, 85),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 36856, 85),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 34548, 81),
      ))
    }

@delegate:ResourceContentHash(-869_051_496)
internal val Res.string.settings_gemini_key_label: StringResource by lazy {
      StringResource("string:settings_gemini_key_label", "settings_gemini_key_label", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38207, 61),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 36995, 61),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 34675, 53),
      ))
    }

@delegate:ResourceContentHash(-1_728_786_296)
internal val Res.string.settings_get_api_key_hint: StringResource by lazy {
      StringResource("string:settings_get_api_key_hint", "settings_get_api_key_hint", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38269, 97),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37057, 81),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 34729, 73),
      ))
    }

@delegate:ResourceContentHash(-1_727_879_970)
internal val Res.string.settings_github_repo: StringResource by lazy {
      StringResource("string:settings_github_repo", "settings_github_repo", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38445, 52),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37213, 56),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 34869, 52),
      ))
    }

@delegate:ResourceContentHash(-1_912_103_988)
internal val Res.string.settings_github_repo_desc: StringResource by lazy {
      StringResource("string:settings_github_repo_desc", "settings_github_repo_desc", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38367, 77),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37139, 73),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 34803, 65),
      ))
    }

@delegate:ResourceContentHash(1_848_827_265)
internal val Res.string.settings_global_ai_prefs: StringResource by lazy {
      StringResource("string:settings_global_ai_prefs", "settings_global_ai_prefs", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38592, 64),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37352, 68),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 34996, 60),
      ))
    }

@delegate:ResourceContentHash(-945_328_459)
internal val Res.string.settings_global_ai_prefs_desc: StringResource by lazy {
      StringResource("string:settings_global_ai_prefs_desc", "settings_global_ai_prefs_desc", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38498, 93),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37270, 81),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 34922, 73),
      ))
    }

@delegate:ResourceContentHash(-595_327_151)
internal val Res.string.settings_groq_key_label: StringResource by lazy {
      StringResource("string:settings_groq_key_label", "settings_groq_key_label", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38657, 59),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37421, 55),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35057, 47),
      ))
    }

@delegate:ResourceContentHash(-341_998_270)
internal val Res.string.settings_ia_subtitle: StringResource by lazy {
      StringResource("string:settings_ia_subtitle", "settings_ia_subtitle", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38717, 72),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37477, 76),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35105, 72),
      ))
    }

@delegate:ResourceContentHash(-970_999_603)
internal val Res.string.settings_import: StringResource by lazy {
      StringResource("string:settings_import", "settings_import", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38790, 39),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37554, 35),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35178, 31),
      ))
    }

@delegate:ResourceContentHash(-1_141_977_773)
internal val Res.string.settings_install: StringResource by lazy {
      StringResource("string:settings_install", "settings_install", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38830, 40),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37590, 36),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35210, 36),
      ))
    }

@delegate:ResourceContentHash(-1_767_570_728)
internal val Res.string.settings_language_device: StringResource by lazy {
      StringResource("string:settings_language_device", "settings_language_device", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38871, 52),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37627, 64),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35247, 52),
      ))
    }

@delegate:ResourceContentHash(-1_640_372_588)
internal val Res.string.settings_language_english: StringResource by lazy {
      StringResource("string:settings_language_english", "settings_language_english", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38924, 45),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37692, 45),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35300, 45),
      ))
    }

@delegate:ResourceContentHash(-1_879_707_279)
internal val Res.string.settings_language_spanish: StringResource by lazy {
      StringResource("string:settings_language_spanish", "settings_language_spanish", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 38970, 45),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37738, 45),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35346, 45),
      ))
    }

@delegate:ResourceContentHash(1_378_432_882)
internal val Res.string.settings_legacy_backup: StringResource by lazy {
      StringResource("string:settings_legacy_backup", "settings_legacy_backup", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 39128, 50),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37884, 54),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35488, 50),
      ))
    }

@delegate:ResourceContentHash(-1_057_957_407)
internal val Res.string.settings_legacy_backup_desc: StringResource by lazy {
      StringResource("string:settings_legacy_backup_desc", "settings_legacy_backup_desc", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 39016, 111),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37784, 99),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35392, 95),
      ))
    }

@delegate:ResourceContentHash(2_089_053_266)
internal val Res.string.settings_live_transcript: StringResource by lazy {
      StringResource("string:settings_live_transcript", "settings_live_transcript", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 39289, 44),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 38045, 52),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35637, 44),
      ))
    }

@delegate:ResourceContentHash(-1_838_244_329)
internal val Res.string.settings_live_transcript_desc: StringResource by lazy {
      StringResource("string:settings_live_transcript_desc", "settings_live_transcript_desc", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 39179, 109),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 37939, 105),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35539, 97),
      ))
    }

@delegate:ResourceContentHash(-203_846_384)
internal val Res.string.settings_native_picker: StringResource by lazy {
      StringResource("string:settings_native_picker", "settings_native_picker", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 39422, 50),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 38178, 50),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35754, 50),
      ))
    }

@delegate:ResourceContentHash(-361_284_804)
internal val Res.string.settings_native_picker_desc: StringResource by lazy {
      StringResource("string:settings_native_picker_desc", "settings_native_picker_desc", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 39334, 87),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 38098, 79),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35682, 71),
      ))
    }

@delegate:ResourceContentHash(711_993_897)
internal val Res.string.settings_new_version_ready: StringResource by lazy {
      StringResource("string:settings_new_version_ready", "settings_new_version_ready", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 39473, 70),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 38229, 70),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35805, 66),
      ))
    }

@delegate:ResourceContentHash(-392_569_796)
internal val Res.string.settings_note_images: StringResource by lazy {
      StringResource("string:settings_note_images", "settings_note_images", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 39786, 52),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 38574, 60),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 36106, 48),
      ))
    }

@delegate:ResourceContentHash(-1_317_621_133)
internal val Res.string.settings_note_images_desc: StringResource by lazy {
      StringResource("string:settings_note_images_desc", "settings_note_images_desc", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 39544, 241),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 38300, 273),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 35872, 233),
      ))
    }

@delegate:ResourceContentHash(1_765_747_397)
internal val Res.string.settings_output_format: StringResource by lazy {
      StringResource("string:settings_output_format", "settings_output_format", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 39839, 50),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 38635, 54),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 36155, 50),
      ))
    }

@delegate:ResourceContentHash(1_514_162_101)
internal val Res.string.settings_output_language: StringResource by lazy {
      StringResource("string:settings_output_language", "settings_output_language", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 39890, 52),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 38690, 56),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 36206, 52),
      ))
    }

@delegate:ResourceContentHash(-106_538_126)
internal val Res.string.settings_personalization: StringResource by lazy {
      StringResource("string:settings_personalization", "settings_personalization", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 39943, 56),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 38747, 56),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 36259, 52),
      ))
    }

@delegate:ResourceContentHash(1_220_502_049)
internal val Res.string.settings_processing_task: StringResource by lazy {
      StringResource("string:settings_processing_task", "settings_processing_task", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 40000, 60),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 38804, 64),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 36312, 52),
      ))
    }

@delegate:ResourceContentHash(1_841_393_405)
internal val Res.string.settings_provider_dynamic: StringResource by lazy {
      StringResource("string:settings_provider_dynamic", "settings_provider_dynamic", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 40061, 45),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 38869, 45),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 36365, 45),
      ))
    }

@delegate:ResourceContentHash(1_247_678_863)
internal val Res.string.settings_provider_gemini: StringResource by lazy {
      StringResource("string:settings_provider_gemini", "settings_provider_gemini", setOf(
        ResourceItem(setOf(LanguageQualifier("de"), ), "${MD}values-de/strings.commonMain.cvr", 40107, 40),
        ResourceItem(setOf(LanguageQualifier("es"), ), "${MD}values-es/strings.commonMain.cvr", 38915, 40),
        ResourceItem(setOf(), "${MD}values/strings.commonMain.cvr", 36411, 40),
      ))
    }

@InternalResourceApi
internal fun _collectCommonMainString4Resources(map: MutableMap<String, StringResource>) {
  map.put("settings_auto_compression", Res.string.settings_auto_compression)
  map.put("settings_auto_compression_desc", Res.string.settings_auto_compression_desc)
  map.put("settings_auto_process", Res.string.settings_auto_process)
  map.put("settings_auto_process_desc", Res.string.settings_auto_process_desc)
  map.put("settings_backup", Res.string.settings_backup)
  map.put("settings_backup_about_summary", Res.string.settings_backup_about_summary)
  map.put("settings_backup_card_title", Res.string.settings_backup_card_title)
  map.put("settings_backup_legacy_button", Res.string.settings_backup_legacy_button)
  map.put("settings_blur", Res.string.settings_blur)
  map.put("settings_blur_desc", Res.string.settings_blur_desc)
  map.put("settings_check_update", Res.string.settings_check_update)
  map.put("settings_color_palette", Res.string.settings_color_palette)
  map.put("settings_color_palette_desc", Res.string.settings_color_palette_desc)
  map.put("settings_color_style", Res.string.settings_color_style)
  map.put("settings_compression_balanced", Res.string.settings_compression_balanced)
  map.put("settings_compression_max", Res.string.settings_compression_max)
  map.put("settings_compression_off", Res.string.settings_compression_off)
  map.put("settings_dialog_accurate_body", Res.string.settings_dialog_accurate_body)
  map.put("settings_dialog_accurate_title", Res.string.settings_dialog_accurate_title)
  map.put("settings_dialog_analyze_body", Res.string.settings_dialog_analyze_body)
  map.put("settings_dialog_analyze_title", Res.string.settings_dialog_analyze_title)
  map.put("settings_dialog_apply_body", Res.string.settings_dialog_apply_body)
  map.put("settings_dialog_apply_button", Res.string.settings_dialog_apply_button)
  map.put("settings_dialog_apply_title", Res.string.settings_dialog_apply_title)
  map.put("settings_dialog_backup", Res.string.settings_dialog_backup)
  map.put("settings_dialog_backup_full_body", Res.string.settings_dialog_backup_full_body)
  map.put("settings_dialog_backup_full_title", Res.string.settings_dialog_backup_full_title)
  map.put("settings_dialog_backup_legacy_body", Res.string.settings_dialog_backup_legacy_body)
  map.put("settings_dialog_backup_legacy_title", Res.string.settings_dialog_backup_legacy_title)
  map.put("settings_dialog_bullets_body", Res.string.settings_dialog_bullets_body)
  map.put("settings_dialog_bullets_title", Res.string.settings_dialog_bullets_title)
  map.put("settings_dialog_color_palette", Res.string.settings_dialog_color_palette)
  map.put("settings_dialog_color_palette_body", Res.string.settings_dialog_color_palette_body)
  map.put("settings_dialog_compression_balanced_body", Res.string.settings_dialog_compression_balanced_body)
  map.put("settings_dialog_compression_balanced_title", Res.string.settings_dialog_compression_balanced_title)
  map.put("settings_dialog_compression_body", Res.string.settings_dialog_compression_body)
  map.put("settings_dialog_compression_max_body", Res.string.settings_dialog_compression_max_body)
  map.put("settings_dialog_compression_max_title", Res.string.settings_dialog_compression_max_title)
  map.put("settings_dialog_compression_off_body", Res.string.settings_dialog_compression_off_body)
  map.put("settings_dialog_compression_off_title", Res.string.settings_dialog_compression_off_title)
  map.put("settings_dialog_compression_tip", Res.string.settings_dialog_compression_tip)
  map.put("settings_dialog_dynamic_body", Res.string.settings_dialog_dynamic_body)
  map.put("settings_dialog_dynamic_title", Res.string.settings_dialog_dynamic_title)
  map.put("settings_dialog_fast_body", Res.string.settings_dialog_fast_body)
  map.put("settings_dialog_fast_title", Res.string.settings_dialog_fast_title)
  map.put("settings_dialog_formats", Res.string.settings_dialog_formats)
  map.put("settings_dialog_formats_tip", Res.string.settings_dialog_formats_tip)
  map.put("settings_dialog_gemini_body", Res.string.settings_dialog_gemini_body)
  map.put("settings_dialog_gemini_title", Res.string.settings_dialog_gemini_title)
  map.put("settings_dialog_got_it", Res.string.settings_dialog_got_it)
  map.put("settings_dialog_groq_body", Res.string.settings_dialog_groq_body)
  map.put("settings_dialog_groq_title", Res.string.settings_dialog_groq_title)
  map.put("settings_dialog_paragraphs_body", Res.string.settings_dialog_paragraphs_body)
  map.put("settings_dialog_paragraphs_title", Res.string.settings_dialog_paragraphs_title)
  map.put("settings_dialog_providers", Res.string.settings_dialog_providers)
  map.put("settings_dialog_summary_body", Res.string.settings_dialog_summary_body)
  map.put("settings_dialog_summary_title", Res.string.settings_dialog_summary_title)
  map.put("settings_dialog_tasks", Res.string.settings_dialog_tasks)
  map.put("settings_dialog_tidy_body", Res.string.settings_dialog_tidy_body)
  map.put("settings_dialog_tidy_title", Res.string.settings_dialog_tidy_title)
  map.put("settings_dialog_warning", Res.string.settings_dialog_warning)
  map.put("settings_dialog_warning_body", Res.string.settings_dialog_warning_body)
  map.put("settings_dialog_warning_continue", Res.string.settings_dialog_warning_continue)
  map.put("settings_downloading", Res.string.settings_downloading)
  map.put("settings_downloading_progress", Res.string.settings_downloading_progress)
  map.put("settings_dynamic_bullets", Res.string.settings_dynamic_bullets)
  map.put("settings_dynamic_desc", Res.string.settings_dynamic_desc)
  map.put("settings_dynamic_gemini_status", Res.string.settings_dynamic_gemini_status)
  map.put("settings_dynamic_groq_status", Res.string.settings_dynamic_groq_status)
  map.put("settings_fast", Res.string.settings_fast)
  map.put("settings_full_backup", Res.string.settings_full_backup)
  map.put("settings_full_backup_desc", Res.string.settings_full_backup_desc)
  map.put("settings_gemini_key_label", Res.string.settings_gemini_key_label)
  map.put("settings_get_api_key_hint", Res.string.settings_get_api_key_hint)
  map.put("settings_github_repo", Res.string.settings_github_repo)
  map.put("settings_github_repo_desc", Res.string.settings_github_repo_desc)
  map.put("settings_global_ai_prefs", Res.string.settings_global_ai_prefs)
  map.put("settings_global_ai_prefs_desc", Res.string.settings_global_ai_prefs_desc)
  map.put("settings_groq_key_label", Res.string.settings_groq_key_label)
  map.put("settings_ia_subtitle", Res.string.settings_ia_subtitle)
  map.put("settings_import", Res.string.settings_import)
  map.put("settings_install", Res.string.settings_install)
  map.put("settings_language_device", Res.string.settings_language_device)
  map.put("settings_language_english", Res.string.settings_language_english)
  map.put("settings_language_spanish", Res.string.settings_language_spanish)
  map.put("settings_legacy_backup", Res.string.settings_legacy_backup)
  map.put("settings_legacy_backup_desc", Res.string.settings_legacy_backup_desc)
  map.put("settings_live_transcript", Res.string.settings_live_transcript)
  map.put("settings_live_transcript_desc", Res.string.settings_live_transcript_desc)
  map.put("settings_native_picker", Res.string.settings_native_picker)
  map.put("settings_native_picker_desc", Res.string.settings_native_picker_desc)
  map.put("settings_new_version_ready", Res.string.settings_new_version_ready)
  map.put("settings_note_images", Res.string.settings_note_images)
  map.put("settings_note_images_desc", Res.string.settings_note_images_desc)
  map.put("settings_output_format", Res.string.settings_output_format)
  map.put("settings_output_language", Res.string.settings_output_language)
  map.put("settings_personalization", Res.string.settings_personalization)
  map.put("settings_processing_task", Res.string.settings_processing_task)
  map.put("settings_provider_dynamic", Res.string.settings_provider_dynamic)
  map.put("settings_provider_gemini", Res.string.settings_provider_gemini)
}
