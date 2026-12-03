package com.music.bitchord

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/**
 * The home-screen icon choices. Each is an `<activity-alias>` in the manifest
 * carrying the launcher intent filter; exactly one is enabled at a time.
 *
 * The glass icons are adaptive icons whose foreground already holds the finished
 * icon in its own shape (Apple squircle, Samsung squircle or Pixel circle), so
 * [previewRes] — that foreground — shows the variant as designed rather than
 * through the device's launcher mask. The first two keep yesterday's alias
 * names so a choice made before the update stays enabled.
 */
/** VELORA's seven launcher icons, the same seven the iOS app offers. */
enum class AppIcon(val alias: String, val iconRes: Int, val labelRes: Int, val previewRes: Int? = null) {
    Original("LauncherDefault", R.mipmap.ic_velora_original, R.string.velora_icon_original, R.drawable.velora_icon_original),
    Monochrome("LauncherMonochrome", R.mipmap.ic_velora_monochrome, R.string.velora_icon_monochrome, R.drawable.velora_icon_monochrome),
    LiquidGlass("LauncherLiquidGlass", R.mipmap.ic_velora_liquid_glass, R.string.velora_icon_liquid_glass, R.drawable.velora_icon_liquid_glass),
    OledBlack("LauncherOled", R.mipmap.ic_velora_oled, R.string.velora_icon_oled, R.drawable.velora_icon_oled),
    Light("LauncherLight", R.mipmap.ic_velora_light, R.string.velora_icon_light, R.drawable.velora_icon_light),
    Aurora("LauncherAurora", R.mipmap.ic_velora_aurora, R.string.velora_icon_aurora, R.drawable.velora_icon_aurora),
    Gradient("LauncherGradient", R.mipmap.ic_velora_gradient, R.string.velora_icon_gradient, R.drawable.velora_icon_gradient);

    private fun component(context: Context) =
        ComponentName(context.packageName, "com.music.bitchord.$alias")

    companion object {
        fun current(context: Context): AppIcon {
            val pm = context.packageManager
            return entries.firstOrNull {
                pm.getComponentEnabledSetting(it.component(context)) ==
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } ?: Original
        }

        /** Enables [icon] before disabling the rest so there is never a moment with no launcher entry. */
        fun apply(context: Context, icon: AppIcon) {
            val pm = context.packageManager
            pm.setComponentEnabledSetting(
                icon.component(context),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
            entries.filter { it != icon }.forEach {
                pm.setComponentEnabledSetting(
                    it.component(context),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
    }
}
