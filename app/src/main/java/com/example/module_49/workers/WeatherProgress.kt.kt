package com.example.module_49

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object WeatherProgress {
    private val _cityStates = MutableStateFlow(
        listOf(
            CityState("Moscow", "loading"),
            CityState("London", "loading"),
            CityState("New York", "loading"),
            CityState("Tokyo", "loading")
        )
    )
    val cityStates = _cityStates.asStateFlow()

    private val _finalResult = MutableStateFlow("")
    val finalResult = _finalResult.asStateFlow()

    fun updateCity(city: String, status: String, temperature: Int? = null) {
        _cityStates.update { list ->
            list.map {
                if (it.name == city) {
                    it.copy(status = status, temperature = temperature)
                } else it
            }
        }
    }

    fun setFinalResult(result: String) {
        _finalResult.value = result
    }

    fun reset() {
        _cityStates.value = listOf(
            CityState("Moscow", "loading"),
            CityState("London", "loading"),
            CityState("New York", "loading"),
            CityState("Tokyo", "loading")
        )
        _finalResult.value = ""
    }
}

data class CityState(
    val name: String,
    val status: String, // "loading", "done"
    val temperature: Int? = null
)