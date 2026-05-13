package com.mikhail.luxmonitor.data.model

import com.google.gson.annotations.SerializedName

data class InverterStatus(
    @SerializedName("timestamp")
    val timestamp: String? = null,

    @SerializedName("connected")
    val connected: Boolean = false,

    @SerializedName("error")
    val error: String? = null,

    @SerializedName("normalized")
    val normalized: NormalizedStatus? = null,

    @SerializedName("input_registers")
    val inputRegisters: Map<String, Int> = emptyMap(),

    @SerializedName("hold_registers")
    val holdRegisters: Map<String, Int> = emptyMap()
)

data class NormalizedStatus(
    @SerializedName("mode")
    val mode: String? = null,

    @SerializedName("mode_code")
    val modeCode: Int? = null,

    @SerializedName("has_grid")
    val hasGrid: Boolean? = null,

    @SerializedName("grid_power_w")
    val gridPowerW: Int? = null,

    @SerializedName("grid_voltage_v")
    val gridVoltageV: Double? = null,

    @SerializedName("grid_frequency_hz")
    val gridFrequencyHz: Double? = null,

    @SerializedName("battery_soc_percent")
    val batterySocPercent: Int? = null,

    @SerializedName("battery_soh_percent")
    val batterySohPercent: Int? = null,

    @SerializedName("battery_voltage_v")
    val batteryVoltageV: Double? = null,

    @SerializedName("battery_power_w")
    val batteryPowerW: Int? = null,

    @SerializedName("battery_direction")
    val batteryDirection: String? = null,

    @SerializedName("battery_temp_c")
    val batteryTempC: Int? = null,

    @SerializedName("inverter_inner_temp_c")
    val inverterInnerTempC: Int? = null,

    @SerializedName("heatsink1_temp_c")
    val heatsink1TempC: Int? = null,

    @SerializedName("heatsink2_temp_c")
    val heatsink2TempC: Int? = null,

    @SerializedName("home_load_w")
    val homeLoadW: Int? = null,

    @SerializedName("pv1_power_w")
    val pv1PowerW: Int? = null,

    @SerializedName("pv2_power_w")
    val pv2PowerW: Int? = null,

    @SerializedName("export_power_w")
    val exportPowerW: Int? = null,

    @SerializedName("eps_voltage_v")
    val epsVoltageV: Double? = null,

    @SerializedName("eps_frequency_hz")
    val epsFrequencyHz: Double? = null,

    @SerializedName("eps_load_w")
    val epsLoadW: Int? = null
)