package com.example.onedaycitytourplanner

import retrofit2.Call
import retrofit2.http.GET


interface ApiService {
    @GET("attractions")
    fun fetchData(): Call<ArrayList<MyData>>
}
