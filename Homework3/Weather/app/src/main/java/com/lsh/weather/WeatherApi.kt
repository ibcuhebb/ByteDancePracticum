package com.lsh.weather

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonParser
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException


/**
 * 高德天气 API 工具类
 * 使用 OkHttp 进行网络请求
 */
object WeatherApi {

    // TAG 用于日志打印
    private const val TAG = "WorldBankApi"

    // API 基础地址
    private const val BASE_URL = "https://api.worldbank.org/v2/"

    // API KEY
    private const val KEY = "a47f044aaa3fad0e1383b7d07cf59c1d"

    // OkHttp 客户端（单例），配置了耗时拦截器
    private val client = OkHttpClient.Builder()
        .addInterceptor(TimingInterceptor())
        .build()

    // Gson 用于 JSON 解析
    private val gson = Gson()

    // 主线程 Handler，用于在主线程回调结果
    private val mainHandler = Handler(Looper.getMainLooper())



    /**
     * 耗时统计拦截器
     * 用于记录每个网络请求的耗时
     */
    private class TimingInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()

            // 记录请求开始时间
            val startTime = System.currentTimeMillis()

            // 打印请求开始日志
            Log.d(TAG, "开始请求: ${request.url}")

            try {
                // 执行请求
                val response = chain.proceed(request)

                // 计算耗时
                val duration = System.currentTimeMillis() - startTime

                // 打印请求完成日志
                Log.d(TAG, "请求完成: ${request.url} | 耗时: ${duration}ms | 状态码: ${response.code}")

                return response
            } catch (e: Exception) {
                // 计算耗时
                val duration = System.currentTimeMillis() - startTime

                // 打印请求失败日志
                Log.e(TAG, "请求失败: ${request.url} | 耗时: ${duration}ms | 错误: ${e.message}")

                throw e
            }
        }
    }


    /**
     * 获取实时天气
     * @param callback 回调接口
     */
    fun getRealTimeWeather(city : String, callback: WeatherCallback<RealTimeWeather>){
        // 构建请求地址
        val url = "${BASE_URL}?key=${KEY}&city=${city}&extensions=base&output=json"

        // 创建请求
        val request = Request.Builder()
            .url(url)
            .build()

        // 异步执行请求
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                // 请求失败，在主线程回调错误
                mainHandler.post { callback.onError(e) }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful && response.body != null) {
                    try {
                        // 高德天气 API 返回的是一个包含五个字段的json
                        // 实时天气的数据存放在“lives”字段里面
                        val json = response.body!!.string()
                        val jsonObject = JsonParser.parseString(json).asJsonObject

                        val lives = jsonObject.getAsJsonArray("lives")
                        if (lives.size() == 0) {
                            mainHandler.post { callback.onError(Exception("无数据")) }
                            return
                        }

                        val live = lives[0].asJsonObject
                        val weather = RealTimeWeather(
                            city = live.get("city").asString,
                            weather = live.get("weather").asString,
                            temperature = live.get("temperature").asString + "°",
                            winddirection = live.get("winddirection").asString,
                            windpower = live.get("windpower").asString,
                            humidity = live.get("humidity").asString
                        )

                        mainHandler.post { callback.onSuccess(weather) }

                    } catch (e: Exception) {
                        // 解析失败
                        mainHandler.post { callback.onError(e) }
                    }
                } else {
                    // 响应不成功
                    mainHandler.post {
                        callback.onError(IOException("Response not successful: ${response.code}"))
                    }
                }
            }
        })
    }



    /**
     * 获取未来天气
     * @param callback 回调接口
     */
    fun getFutureWeather(city: String, callback: WeatherCallback<List<FutureWeather>>){
        // 构建请求地址
        val url = "${BASE_URL}?key=${KEY}&city=${city}&extensions=all&output=json"

        // 创建请求
        val request = Request.Builder()
            .url(url)
            .build()

        // 异步执行请求
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                // 请求失败，在主线程回调错误
                mainHandler.post { callback.onError(e) }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful && response.body != null) {
                    try {
                        // 高德天气 API 返回的是一个json
                        // 未来天气的数据存放在“casts”字段里面，是一个数组，有四个元素（四天的数据）
                        val json = response.body!!.string()
                        val jsonObject = JsonParser.parseString(json).asJsonObject

                        val casts = jsonObject.getAsJsonArray("casts")
                        if (casts.size() == 0) {
                            mainHandler.post { callback.onError(Exception("无数据")) }
                            return
                        }

                        val futureWeathers = mutableListOf<FutureWeather>()


                        for(element in casts){
                            /*val futureWeather = FutureWeather(
                                date = element.get("date").asString,
                                week = element.get("week").asString,
                                dayweather = element.get("dayweather").asString + "°",
                                daytemp = element.get("daytemp").asString,
                                nighttemp = element.get("nighttemp").asString
                            )*/
                            val futureWeather = gson.fromJson(element, FutureWeather::class.java)
                            futureWeathers.add(futureWeather)
                        }

                        mainHandler.post { callback.onSuccess(futureWeathers) }

                    } catch (e: Exception) {
                        // 解析失败
                        mainHandler.post { callback.onError(e) }
                    }
                } else {
                    // 响应不成功
                    mainHandler.post {
                        callback.onError(IOException("Response not successful: ${response.code}"))
                    }
                }
            }
        })

    }


    /**
     * API 回调接口
     * @param T 返回数据类型
     */
    interface WeatherCallback<T> {
        /**
         * 请求成功回调
         * @param data 返回的数据
         */
        fun onSuccess(data: T)

        /**
         * 请求失败回调
         * @param e 异常信息
         */
        fun onError(e: Exception)
    }

}