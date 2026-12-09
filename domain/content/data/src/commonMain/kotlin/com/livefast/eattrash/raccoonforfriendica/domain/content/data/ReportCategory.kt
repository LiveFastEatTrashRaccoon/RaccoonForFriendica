package com.livefast.eattrash.raccoonforfriendica.domain.content.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.item_other
import com.livefast.eattrash.raccoonforfriendica.core.resources.report_category_legal
import com.livefast.eattrash.raccoonforfriendica.core.resources.report_category_spam
import com.livefast.eattrash.raccoonforfriendica.core.resources.report_category_violation
import org.jetbrains.compose.resources.stringResource

sealed interface ReportCategory {
    data object Spam : ReportCategory

    data object Legal : ReportCategory

    data object Violation : ReportCategory

    data object Other : ReportCategory
}

@Composable
fun ReportCategory.toReadableName(): String = when (this) {
    ReportCategory.Legal -> stringResource(CoreRes.string.report_category_legal)
    ReportCategory.Other -> stringResource(CoreRes.string.item_other)
    ReportCategory.Spam -> stringResource(CoreRes.string.report_category_spam)
    ReportCategory.Violation -> stringResource(CoreRes.string.report_category_violation)
}
