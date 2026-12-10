package com.elgen.rakshak.util

/**
 * Seasonal launcher-icon variants, each backed by an `<activity-alias>` in AndroidManifest.xml.
 * [aliasSuffix] must match the suffix used in that alias's `android:name` (".MainActivityIcon<suffix>").
 */
enum class AppIconTheme(val aliasSuffix: String) {
    DEFAULT("Default"),
    DIWALI("Diwali"),
    HOLI("Holi"),
    CHRISTMAS("Christmas"),
    NEW_YEAR("NewYear"),
    ;

    companion object {
        fun fromKey(key: String?): AppIconTheme =
            entries.firstOrNull { it.name == key } ?: DEFAULT
    }
}
