package com.lsh.weather

/**
 * 实时天气（第一界面用）
 */
data class RealTimeWeather(
    val city: String,
    val weather: String,
    val temperature: String,
    val winddirection: String,
    val windpower: String,
    val humidity : String
    //val weatherNight : String,
    //val windDay: String,
    //val windNight: String
)

/**
 * 未来天气（第二界面用）
 */
data class FutureWeather(
    val city: String,
    val date: String,
    val week: String,
    val dayweather: String,
    //val nightweather: String,
    val daytemp : String,
    val nighttemp: String
    //val tempMax: String,
    //val tempMin: String
)