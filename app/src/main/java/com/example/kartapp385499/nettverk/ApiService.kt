package com.example.kartapp385499.nettverk

import com.example.kartapp385499.data.MapPosition
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

private val BASE_URL =
    "https://dave3600.cs.oslomet.no/~idfre5142/"
private val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()
private val retrofit = Retrofit.Builder()
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .baseUrl(BASE_URL)
    .build()

interface ApiService {
    @GET("jsonout.php")
    suspend fun getPlaces(): List<MapPosition>
    @GET("jsonin.php")
    suspend fun putPlaces(@Query("adresse") Adresse: String,
                          @Query("beskrivelse") Beskrivelse: String,
                          @Query("breddegrad") Breddegrad: Double,
                          @Query("lengdegrad") Lengdegrad: Double)
}
object Api {
    val retrofitService : ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
