package com.example.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.QueryMap
import retrofit2.http.Streaming
import retrofit2.http.Url

interface XtreamApiService {
    @Streaming
    @GET
    suspend fun callApi(
        @Url url: String,
        @QueryMap params: Map<String, String>,
        @Header("User-Agent") userAgent: String = NetworkModule.IPTV_USER_AGENT
    ): Response<ResponseBody>
}
