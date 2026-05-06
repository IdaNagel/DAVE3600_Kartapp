package com.example.kartapp385499.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kartapp385499.data.MapPosition
import com.example.kartapp385499.repositories.PlacesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MapViewModel(private val repository: PlacesRepository =
                       PlacesRepository()) : ViewModel() {
    private val _mapPositions =
        MutableStateFlow<List<MapPosition>>(emptyList())
    val MapPositions: StateFlow<List<MapPosition>> = _mapPositions
    init {
        hentMapPositions()
    }
    fun hentMapPositions() {
        viewModelScope.launch {
            val list = repository.hentPlaces()
            _mapPositions.value = list
        }
    }
    fun addPlace(adresse: String, beskrivelse: String, breddegrad: Double, lengdegrad: Double) {
        viewModelScope.launch {
            // Legger til lokalt slik at man får opp selv om db er treg
            val nyPos = MapPosition(adresse, beskrivelse, breddegrad, lengdegrad)
            _mapPositions.value = _mapPositions.value + nyPos

            // Send til DB
            try {
                repository.addMapPosition(adresse, beskrivelse, breddegrad, lengdegrad)
            } catch (e: Exception) {
                Log.e("MapViewModel", "Feil legg inn: ${e.message}")
            }
        }
    }
}