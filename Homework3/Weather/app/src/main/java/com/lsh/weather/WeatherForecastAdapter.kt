package com.lsh.weather

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WeatherForecastAdapter(private val list: List<FutureWeather>) :
    RecyclerView.Adapter<WeatherForecastAdapter.WeatherForecastViewHolder>() {

    inner class WeatherForecastViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val week : TextView = itemView.findViewById<TextView>(R.id.tvWeek)
        val date : TextView = itemView.findViewById<TextView>(R.id.tvDate)
        val weatherIcon : ImageView = itemView.findViewById<ImageView>(R.id.ivWeatherIcon)
        val weatherText : TextView = itemView.findViewById<TextView>(R.id.tvWeatherText)
        val tempHigh : TextView = itemView.findViewById<TextView>(R.id.tvTempHigh)
        val tempLow : TextView = itemView.findViewById<TextView>(R.id.tvTempLow)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeatherForecastViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_weather_day, parent, false)
        return WeatherForecastViewHolder(view)
    }

    override fun onBindViewHolder(holder: WeatherForecastViewHolder, position: Int) {
        val item = list[position]
        holder.week.text = numberToWeek(item.week)
        holder.date.text = item.date
        holder.weatherText.text = item.dayweather
        holder.tempHigh.text = item.daytemp + "°"
        holder.tempLow.text = item.nighttemp + "°"

        // ✨ 使用天气文本选择图标
        holder.weatherIcon.setImageResource(
            getWeatherIcon(item.dayweather)
        )
    }

    override fun getItemCount(): Int = list.size


    private fun numberToWeek(weekValue: String?): String {
        if (weekValue.isNullOrBlank()) return ""
        val num = weekValue.toIntOrNull() ?: return weekValue
        val adjusted = if (num % 7 == 0) 7 else num % 7
        return when (adjusted) {
            1 -> "星期一"
            2 -> "星期二"
            3 -> "星期三"
            4 -> "星期四"
            5 -> "星期五"
            6 -> "星期六"
            7 -> "星期日"
            else -> weekValue
        }
    }
    private fun getWeatherIcon(weatherText: String): Int {
        return when {
            weatherText.contains("晴") -> R.drawable.weather_sunny
            weatherText.contains("多云") -> R.drawable.weather_cloudy_1
            weatherText.contains("阴") -> R.drawable.weather_cloudy_2
            weatherText.contains("雨") -> R.drawable.weather_rainy
            weatherText.contains("雪") -> R.drawable.weather_snowy
            else -> R.drawable.weather_unknown
        }
    }

}
