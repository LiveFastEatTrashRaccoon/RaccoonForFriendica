package com.livefast.eattrash.raccoonforfriendica.core.l10n

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.LayoutDirection

private val LANGUAGE_NAMES: Map<String, @Composable Strings.() -> String> = mapOf(
    Locales.EN to { languageEn },
    Locales.DE to { languageDe },
    Locales.ES to { languageEs },
    Locales.FI to { languageFi },
    Locales.FR to { languageFr },
    Locales.IT to { languageIt },
    Locales.PL to { languagePl },
    Locales.PT to { languagePt },
    Locales.PT_BR to { languagePtBr },
    Locales.RO to { languageRo },
    Locales.RU to { languageRu },
    Locales.TA to { languageTa },
    Locales.UK to { languageUk },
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
    val nameProvider = this?.let { LANGUAGE_NAMES[it] }
    return if (nameProvider != null) {
        LocalStrings.current.nameProvider()
    } else {
        null
    }
}

fun String.toLanguageDirection(): LayoutDirection = when (this) {
    "ar" -> LayoutDirection.Rtl
    else -> LayoutDirection.Ltr
}

fun String?.toLanguageFlag(): String? = this?.let { LANGUAGE_FLAGS[it] }
