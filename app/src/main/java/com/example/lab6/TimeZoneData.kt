package com.example.lab6

data class TimeZoneOption(
    val city: String,
    val zoneId: String
)

object AppConstants {
    const val EXTRA_SELECTED_ZONES = "com.example.lab6.EXTRA_SELECTED_ZONES"

    val AVAILABLE_ZONES = listOf(
        TimeZoneOption("Warsaw", "Europe/Warsaw"),
        TimeZoneOption("New York", "America/New_York"),
        TimeZoneOption("Tokyo", "Asia/Tokyo"),
        TimeZoneOption("Sydney", "Australia/Sydney"),
        TimeZoneOption("Sao Paulo", "America/Sao_Paulo"),
        TimeZoneOption("Cairo", "Africa/Cairo")
    )
}