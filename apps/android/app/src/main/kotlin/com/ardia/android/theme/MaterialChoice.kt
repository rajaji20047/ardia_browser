package com.ardia.android.theme

import com.ardia.mobile.SettingKey
import com.ardia.mobile.SettingValue

fun interfaceStyleOf(values: Map<SettingKey, SettingValue>): String {
    if ((values[SettingKey.MATERIAL_YOU] as? SettingValue.Bool)?.v1 == true) return "material"
    return when ((values[SettingKey.INTERFACE_STYLE] as? SettingValue.Text)?.v1) {
        "glass" -> "glass"
        "classic" -> "classic"
        else -> "material"
    }
}

fun materialYouOn(values: Map<SettingKey, SettingValue>): Boolean = interfaceStyleOf(values) == "material"
