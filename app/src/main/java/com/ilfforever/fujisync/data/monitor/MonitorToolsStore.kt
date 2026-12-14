package com.ilfforever.fujisync.data.monitor

import android.content.Context

/** Keeps the Monitor tools as the user left them, between visits to the page. */
class MonitorToolsStore(context: Context) {
    private val prefs = context.getSharedPreferences("monitor_tools", Context.MODE_PRIVATE)

    fun load(): MonitorTools {
        val d = MonitorTools()
        return MonitorTools(
            guide = enumOr(prefs.getString(GUIDE, null), d.guide),
            thirds = prefs.getBoolean(THIRDS, d.thirds),
            exposure = enumOr(prefs.getString(EXPOSURE, null), d.exposure),
            zebraLevel = prefs.getInt(ZEBRA, d.zebraLevel).takeIf { it in MonitorTools.ZEBRA_LEVELS } ?: d.zebraLevel,
            scope = enumOr(prefs.getString(SCOPE, null), d.scope),
            peaking = prefs.getBoolean(PEAKING, d.peaking),
            peakingColor = enumOr(prefs.getString(PEAKING_COLOR, null), d.peakingColor),
            peakingLevel = enumOr(prefs.getString(PEAKING_LEVEL, null), d.peakingLevel),
            lut = prefs.getString(LUT, null),
        )
    }

    fun save(tools: MonitorTools) {
        prefs.edit()
            .putString(GUIDE, tools.guide.name)
            .putBoolean(THIRDS, tools.thirds)
            .putString(EXPOSURE, tools.exposure.name)
            .putInt(ZEBRA, tools.zebraLevel)
            .putString(SCOPE, tools.scope.name)
            .putBoolean(PEAKING, tools.peaking)
            .putString(PEAKING_COLOR, tools.peakingColor.name)
            .putString(PEAKING_LEVEL, tools.peakingLevel.name)
            .putString(LUT, tools.lut)
            .apply()
    }

    private inline fun <reified E : Enum<E>> enumOr(name: String?, fallback: E): E =
        name?.let { n -> enumValues<E>().firstOrNull { it.name == n } } ?: fallback

    private companion object {
        const val GUIDE = "guide"
        const val THIRDS = "thirds"
        const val EXPOSURE = "exposure"
        const val ZEBRA = "zebra_level"
        const val SCOPE = "scope"
        const val PEAKING = "peaking"
        const val PEAKING_COLOR = "peaking_color"
        const val PEAKING_LEVEL = "peaking_level"
        const val LUT = "lut"
    }
}
