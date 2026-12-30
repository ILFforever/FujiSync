package com.ilfforever.fujisync.domain.model

/** Wire values of [FujiPropertyCode.DynamicRange] that are not a plain percentage. */
object DynamicRangeValue {
    /**
     * DR Auto as the cameras store it: read from slots set to DR Auto on an X100VI, an X-T30 III
     * and an X-T30 II, and accepted as a write by the X-T30 II.
     */
    const val AUTO = 0xFFFF

    /** What the app used to send for DR Auto. Kept as a second try for bodies that refuse [AUTO]. */
    const val AUTO_LEGACY = 0

    fun isAuto(value: Int?): Boolean = value == AUTO || value == AUTO_LEGACY
}
