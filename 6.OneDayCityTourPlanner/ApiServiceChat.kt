package com.example.onedaycitytourplanner


import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiServiceChat {
    @GET("fit")
    fun getResponse(@Query("phrase") phrase: String): Call<ApiResponse>
}
