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
            safeArea = prefs.getBoolean(SAFE_AREA, d.safeArea),
            desqueeze = enumOr(prefs.getString(DESQUEEZE, null), d.desqueeze),
            exposure = enumOr(prefs.getString(EXPOSURE, null), d.exposure),
            zebraLevel = prefs.getInt(ZEBRA, d.zebraLevel).takeIf { it in MonitorTools.ZEBRA_LEVELS } ?: d.zebraLevel,
            scope = enumOr(prefs.getString(SCOPE, null), d.scope),
            peaking = prefs.getBoolean(PEAKING, d.peaking),
            peakingColor = enumOr(prefs.getString(PEAKING_COLOR, null), d.peakingColor),
            peakingLevel = enumOr(prefs.getString(PEAKING_LEVEL, null), d.peakingLevel),
            peakingMono = prefs.getBoolean(PEAKING_MONO, d.peakingMono),
            lut = prefs.getString(LUT, null),
            logCurve = enumOr(prefs.getString(LOG_CURVE, null), d.logCurve),
            scopesBeforeLut = prefs.getBoolean(SCOPES_BEFORE_LUT, d.scopesBeforeLut),
            referenceOpacity = prefs.getInt(REFERENCE, d.referenceOpacity).takeIf { it in MonitorTools.REFERENCE_OPACITIES } ?: d.referenceOpacity,
            recordBorder = prefs.getBoolean(RECORD_BORDER, d.recordBorder),
        )
    }

    fun save(tools: MonitorTools) {
        prefs.edit()
            .putString(GUIDE, tools.guide.name)
            .putBoolean(THIRDS, tools.thirds)
            .putBoolean(SAFE_AREA, tools.safeArea)
            .putString(DESQUEEZE, tools.desqueeze.name)
            .putString(EXPOSURE, tools.exposure.name)
            .putInt(ZEBRA, tools.zebraLevel)
            .putString(SCOPE, tools.scope.name)
            .putBoolean(PEAKING, tools.peaking)
            .putString(PEAKING_COLOR, tools.peakingColor.name)
            .putString(PEAKING_LEVEL, tools.peakingLevel.name)
            .putBoolean(PEAKING_MONO, tools.peakingMono)
            .putString(LUT, tools.lut)
            .putString(LOG_CURVE, tools.logCurve.name)
            .putBoolean(SCOPES_BEFORE_LUT, tools.scopesBeforeLut)
            .putInt(REFERENCE, tools.referenceOpacity)
            .putBoolean(RECORD_BORDER, tools.recordBorder)
            .apply()
    }

    private inline fun <reified E : Enum<E>> enumOr(name: String?, fallback: E): E =
        name?.let { n -> enumValues<E>().firstOrNull { it.name == n } } ?: fallback

    private companion object {
        const val GUIDE = "guide"
        const val THIRDS = "thirds"
        const val SAFE_AREA = "safe_area"
        const val DESQUEEZE = "desqueeze"
        const val EXPOSURE = "exposure"
        const val ZEBRA = "zebra_level"
        const val SCOPE = "scope"
        const val PEAKING = "peaking"
        const val PEAKING_COLOR = "peaking_color"
        const val PEAKING_LEVEL = "peaking_level"
        const val PEAKING_MONO = "peaking_mono"
        const val LUT = "lut"
        const val LOG_CURVE = "log_curve"
        const val SCOPES_BEFORE_LUT = "scopes_before_lut"
        const val REFERENCE = "reference_opacity"
        const val RECORD_BORDER = "record_border"
    }
}
