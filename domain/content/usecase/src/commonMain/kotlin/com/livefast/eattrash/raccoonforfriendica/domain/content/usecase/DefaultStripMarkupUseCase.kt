package com.livefast.eattrash.raccoonforfriendica.domain.content.usecase

import com.livefast.eattrash.raccoonforfriendica.core.htmlparse.stripHtml
import com.livefast.eattrash.raccoonforfriendica.domain.content.usecase.converters.BBCodeConverter
import com.livefast.eattrash.raccoonforfriendica.domain.content.usecase.converters.MarkdownConverter
import com.livefast.eattrash.raccoonforfriendica.domain.identity.data.MarkupMode
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class DefaultStripMarkupUseCase(
    private val bbCodeConverter: BBCodeConverter,
    private val markdownConverter: MarkdownConverter,
) : StripMarkupUseCase {
    override fun invoke(text: String, mode: MarkupMode): String {
        val rendered =
            when (mode) {
                MarkupMode.BBCode -> bbCodeConverter.toHtml(text)
                MarkupMode.Markdown -> markdownConverter.toHtml(text)
                else -> text
            }
        return rendered.stripHtml()
    }
}
