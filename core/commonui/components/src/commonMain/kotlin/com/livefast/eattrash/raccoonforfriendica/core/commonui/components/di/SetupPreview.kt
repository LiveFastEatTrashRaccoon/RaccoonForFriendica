package com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.DummyUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.ProvideAppCompositionLocals
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.UiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.Locales

@Composable
fun PreviewWrapper(
    uiDeps: UiDeps = remember { DummyUiDeps() },
    lang: String = Locales.EN,
    content: @Composable () -> Unit,
) {
    ProvideAppCompositionLocals(
        uiDeps = uiDeps,
        lang = lang,
        content = content,
    )
}
