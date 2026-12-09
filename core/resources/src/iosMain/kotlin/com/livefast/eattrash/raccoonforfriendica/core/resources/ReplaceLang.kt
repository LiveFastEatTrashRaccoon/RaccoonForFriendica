package com.livefast.eattrash.raccoonforfriendica.core.resources

import platform.Foundation.NSUserDefaults

internal actual fun replaceLang(lang: String) {
    NSUserDefaults.standardUserDefaults.setObject(arrayListOf(lang), "AppleLanguages")
}
