package com.livefast.eattrash.raccoonforfriendica.core.utils.appinfo

import android.content.Context
import android.content.pm.ApplicationInfo
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCall
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultAppInfoRepository(private val context: Context) : AppInfoRepository {
    override val appInfo: StateFlow<AppInfo?> field = MutableStateFlow(geInfo())

    private fun geInfo(): AppInfo? = safeCall {
        with(context) {
            val packageInfo = packageManager.getPackageInfo(packageName, 0)
            AppInfo(
                versionCode =
                buildString {
                    append(packageInfo.versionName)
                    append(" (")
                    append(packageInfo.longVersionCode)
                    append(")")
                },
                isDebug = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0,
            )
        }
    }
}
