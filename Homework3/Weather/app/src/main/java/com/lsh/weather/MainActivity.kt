package com.lsh.weather

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvCity: TextView
    private lateinit var tvWeather: TextView
    private lateinit var tvTemp: TextView

    private lateinit var tvDayWeather: TextView

    private lateinit var tvDayTemp: TextView

    private lateinit var tvDayWind: TextView

    private lateinit var tvNightWeather : TextView

    private lateinit var tvNightTemp : TextView

    private lateinit var tvNightWind : TextView



    private lateinit var btnNanJing: Button
    private lateinit var btnShangHai: Button
    private lateinit var btnBeiJing: Button
    private lateinit var btnShenZhen: Button

    private lateinit var btnCity: Button
    private lateinit var btnPredict: Button

    private var currentCity = "南京"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nowweather)

        initViews()
        setCityButtonSelected("南京")
        setBottomNavSelected("city")
        loadRealTimeWeather(currentCity)
    }

    private fun initViews() {
        tvCity = findViewById(R.id.tvCity)
        tvWeather = findViewById(R.id.tvWeather)
        tvTemp = findViewById(R.id.tvTemp)
        tvDayWeather = findViewById(R.id.tvDayWeather)
        tvDayTemp = findViewById(R.id.tvDayTemp)
        tvDayWind = findViewById(R.id.tvDayWind)
        tvNightWeather = findViewById(R.id.tvNightWeather)
        tvNightTemp = findViewById(R.id.tvNightTemp)
        tvNightWind = findViewById(R.id.tvNightWind)

        btnNanJing = findViewById(R.id.btnNanJing)
        btnShangHai = findViewById(R.id.btnShangHai)
        btnBeiJing = findViewById(R.id.btnBeiJing)
        btnShenZhen = findViewById(R.id.btnShenZhen)

        btnCity = findViewById(R.id.btnCity)
        btnPredict = findViewById(R.id.btnPredict)


        // 设置按钮点击事件
        btnNanJing.setOnClickListener { switchCity("南京") }
        btnShangHai.setOnClickListener { switchCity("上海") }
        btnBeiJing.setOnClickListener { switchCity("北京") }
        btnShenZhen.setOnClickListener { switchCity("深圳") }

        btnCity.setOnClickListener {
            setBottomNavSelected("city")
        }


        // “预测”按钮跳转第二页面
        btnPredict.setOnClickListener {
            setBottomNavSelected("predict")
            val intent = Intent(this, FutureWeatherActivity::class.java)
            intent.putExtra("city", currentCity)
            startActivity(intent)
        }
    }

    /** 按钮选中和未选中状态 */
    private fun setCityButtonSelected(city: String) {

        val default = R.style.CityButtonStyle
        val selected = R.style.CityButtonStyle_Selected

        // 所有按钮先恢复默认
        btnNanJing.setTextAppearance(default)
        btnShangHai.setTextAppearance(default)
        btnBeiJing.setTextAppearance(default)
        btnShenZhen.setTextAppearance(default)

        // 设置选中按钮
        when (city) {
            "南京" -> btnNanJing.setTextAppearance(selected)
            "上海" -> btnShangHai.setTextAppearance(selected)
            "北京" -> btnBeiJing.setTextAppearance(selected)
            "深圳" -> btnShenZhen.setTextAppearance(selected)
        }
    }

    /** 按钮选中和未选中状态 */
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


    /** 点击城市按钮后执行 */
    private fun switchCity(city: String) {
        currentCity = city
        setCityButtonSelected(city)
        loadRealTimeWeather(city)
    }

    /** 调用 API 加载今日天气 */
    private fun loadRealTimeWeather(city: String) {
        WeatherApi.getRealTimeWeather(city, object : WeatherApi.WeatherCallback<RealTimeWeather> {
            override fun onSuccess(data: RealTimeWeather) {
                runOnUiThread {
                    tvCity.text = city
                    tvWeather.text = data.weather
                    tvTemp.text = data.temperature
                    tvDayWeather.text = data.weather
                    tvDayTemp.text = data.temperature
                    tvDayWind.text = data.winddirection + " " + data.windpower
                    tvNightWeather.text = data.weather
                    tvNightTemp.text = data.temperature
                    tvNightWind.text = data.winddirection + " " + data.windpower
                }
            }

            override fun onError(e: Exception) {

            }
        })
    }

}