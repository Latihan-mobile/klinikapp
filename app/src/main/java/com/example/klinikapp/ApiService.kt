package com.example.klinikapp

import retrofit2.Response
import retrofit2.http.GET

interface ApiService {
    @GET("api/jadwal")
    suspend fun getJadwal(): Response<List<Jadwal>>

    @GET("api/dokter")
    suspend fun getDokter(): Response<List<Dokter>>
}