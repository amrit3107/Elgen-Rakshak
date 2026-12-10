package com.elgen.rakshak.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/**
 * Switches the launcher icon by enabling one `<activity-alias>` and disabling the rest —
 * Android has no API to swap a launcher icon's bitmap at runtime, only to toggle which
 * manifest-declared alias (each with its own android:icon) is the active one.
 *
 * All aliases target the real `MainActivity`, so this never changes what launches, only
 * which icon/label the launcher shows. Call [applyTheme] only when the resolved theme
 * differs from the last-applied one (see SessionManager.appliedIconTheme) — toggling a
 * component's enabled state is not free and unnecessary repeats add no value.
 */
object AppIconManager {

    private const val NAMESPACE = "com.elgen.rakshak"

    fun applyTheme(context: Context, theme: AppIconTheme) {
        val pm = context.packageManager
        AppIconTheme.entries.forEach { candidate ->
            val state = if (candidate == theme) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            pm.setComponentEnabledSetting(
                aliasComponent(context, candidate),
                state,
                // Avoid killing the current process mid-session (e.g. right after the splash
                // version-config fetch) — the home-screen icon still refreshes via the
                // package-changed broadcast the launcher receives regardless of this flag.
                PackageManager.DONT_KILL_APP,
            )
        }
    }

    private fun aliasComponent(context: Context, theme: AppIconTheme): ComponentName =
        ComponentName(context.packageName, "$NAMESPACE.MainActivityIcon${theme.aliasSuffix}")
}
