package com.obinot.app.ui.theme

actual fun availableColorStyles(): List<ColorStyle> =
    listOf(ColorStyle.DUO_MODE) + ColorStyle.entries.filterNot { it == ColorStyle.DUO_MODE }

actual fun colorStyleLabel(style: ColorStyle): String = style.label
