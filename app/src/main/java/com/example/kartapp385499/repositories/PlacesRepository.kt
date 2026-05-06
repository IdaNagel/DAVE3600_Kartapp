package com.example.kartapp385499.repositories

import android.util.Log
import com.example.kartapp385499.data.MapPosition
import com.example.kartapp385499.nettverk.Api

class PlacesRepository() {
    suspend fun hentPlaces(): List<MapPosition> {
        return try {
            Api.retrofitService.getPlaces()
        } catch (e: Exception) {
            emptyList()
        }
    }
    suspend fun addMapPosition(adresse: String,
                               beskrivelse: String,
                               breddegrad: Double,
                               lengdegrad: Double) {
        try {
            Api.retrofitService.putPlaces(adresse,
                beskrivelse,
                breddegrad,
                lengdegrad)
            hentPlaces()
        } catch (e: Exception) {
            Log.e("PlacesRepository", "Feil legg inn: ${e.message}")
        }
    }
}