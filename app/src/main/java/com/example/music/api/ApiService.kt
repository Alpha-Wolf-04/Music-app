package com.example.music.api

import com.example.music.model.DeezerResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("search")
    fun searchSongs(@Query("q") keyword: String): Call<DeezerResponse>
}
