package com.example.onedaycitytourplanner


import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitChatClient {

    private const val BASE_URL = "https://chatbot-api-7j2z.onrender.com"
    //private const val BASE_URL = "http://attractionsapi.ignorelist.com:4567"  //private/home cloud
    //private val urlBase = "http://172.20.10.5:9000" //just for testing...see the IP in cmd with ipconfig

    val instance: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: ApiServiceChat by lazy {
        instance.create(ApiServiceChat::class.java)
    }
}
