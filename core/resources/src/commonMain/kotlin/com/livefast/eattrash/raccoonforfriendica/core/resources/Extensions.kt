package com.livefast.eattrash.raccoonforfriendica.core.resources

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.LayoutDirection
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val LANGUAGE_NAMES: Map<String, StringResource> = mapOf(
    Locales.EN to CoreRes.string.language_en,
    Locales.DE to CoreRes.string.language_de,
    Locales.ES to CoreRes.string.language_es,
    Locales.FI to CoreRes.string.language_fi,
    Locales.FR to CoreRes.string.language_fr,
    Locales.IT to CoreRes.string.language_it,
    Locales.PL to CoreRes.string.language_pl,
    Locales.PT to CoreRes.string.language_pt,
    Locales.PT_BR to CoreRes.string.language_pt_br,
    Locales.RO to CoreRes.string.language_ro,
    Locales.RU to CoreRes.string.language_ru,
    Locales.TA to CoreRes.string.language_ta,
    Locales.UK to CoreRes.string.language_uk,
)

private val LANGUAGE_FLAGS: Map<String, String> = mapOf(
    Locales.EN to "🇬🇧",
    Locales.DE to "🇩🇪",
    Locales.ES to "🇪🇸",
    Locales.FI to "🇫🇮",
    Locales.FR to "🇫🇷",
    Locales.IT to "🇮🇹",
    Locales.PL to "🇵🇱",
    Locales.PT to "🇵🇹",
    Locales.PT_BR to "🇧🇷",
    Locales.RO to "🇷🇴",
    Locales.RU to "🇷🇺",
    Locales.TA to "🇮🇳",
    Locales.UK to "🇺🇦",
)

@Composable
fun String?.toLanguageName(): String? {
    val resource = this?.let { LANGUAGE_NAMES[it] }
    return if (resource != null) {
        stringResource(resource)
    } else {
        null
    }
}

fun String.toLanguageDirection(): LayoutDirection = when (this) {
    "ar" -> LayoutDirection.Rtl
    else -> LayoutDirection.Ltr
}

fun String?.toLanguageFlag(): String? = this?.let { LANGUAGE_FLAGS[it] }
