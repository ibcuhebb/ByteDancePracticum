package com.lsh.weather

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FutureWeatherActivity : AppCompatActivity() {

    private lateinit var  weatherRecyclerView : RecyclerView

    private val futureWeatherList = mutableListOf<FutureWeather>()

    private lateinit var adapter: WeatherForecastAdapter

    private lateinit var btnCity: Button

    private lateinit var btnPredict: Button

    private lateinit var tvCity: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_future_weather)

        // 从 Intent 获取城市信息
        val city = intent.getStringExtra("city") ?: "南京"

        initViews(city)
        setupRecyclerView()
        setBottomNavSelected("predict")
        loadFutureWeatherData(city)
        setupBottomNavigation(city)
    }

    private fun initViews(city : String){
        weatherRecyclerView  = findViewById(R.id.rvWeather)
        tvCity = findViewById(R.id.tvCity)
        tvCity.text = city

        btnCity = findViewById(R.id.btnCity)
        btnPredict = findViewById(R.id.btnPredict)
    }

    private fun setupBottomNavigation(city: String) {

        // 点击城市按钮 → 返回主界面
        btnCity.setOnClickListener {
            setBottomNavSelected("predict")
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("city", city)
            startActivity(intent)
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = WeatherForecastAdapter(futureWeatherList)
        weatherRecyclerView.layoutManager = LinearLayoutManager(this)
        weatherRecyclerView.adapter = adapter
    }

    private fun setBottomNavSelected(tab: String) {

        val default = R.style.BottomNavStyle
        val selected = R.style.BottomNavStyle_Selected

        btnCity.setTextAppearance(default)
        btnPredict.setTextAppearance(default)

        if (tab == "city") {
            btnCity.setTextAppearance(selected)
        } else {
            btnPredict.setTextAppearance(selected)
        }
    }


    private fun loadFutureWeatherData(city: String){

        WeatherApi.getFutureWeather(city, object : WeatherApi.WeatherCallback<List<FutureWeather>> {
            override fun onSuccess(data: List<FutureWeather>) {
                futureWeatherList.clear()
                futureWeatherList.addAll(data)

                runOnUiThread {
                    // hideLoading()
                    if (futureWeatherList.isEmpty()) {
                        showEmpty()
                    } else {
                        showFutureWeatherData()
                    }
                }
            }

            override fun onError(e: Exception) {

            }

        })
    }


    private fun showEmpty() {
        weatherRecyclerView.visibility = View.GONE
    }

    private fun showFutureWeatherData(){
        weatherRecyclerView.visibility = View.VISIBLE
        adapter.notifyDataSetChanged()
    }
}