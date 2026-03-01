package com.example.module_49

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    val cityStates = WeatherProgress.cityStates
    val finalResult = WeatherProgress.finalResult

    fun startWork(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            WeatherProgress.reset()

            val workManager = WorkManager.getInstance(context)
            val cities = listOf("Moscow", "London", "New York", "Tokyo")
            val workers = cities.mapIndexed { index, city ->
                OneTimeWorkRequestBuilder<FetchCityWorker>()
                    .setInputData(
                        Data.Builder()
                            .putString("city", city)
                            .putInt("index", index)
                            .build()
                    )
                    .build()
            }
            val aggregateWorker = OneTimeWorkRequestBuilder<AggregateWorker>().build()

            workManager.beginUniqueWork(
                "weather_chain",
                ExistingWorkPolicy.REPLACE,
                workers
            ).then(aggregateWorker).enqueue()

            workManager.getWorkInfosForUniqueWorkFlow("weather_chain")
                .collect { workInfos ->
                    if (workInfos.any { it.state == WorkInfo.State.FAILED }) {
                        _isLoading.value = false
                        // Optionally show error in UI
                        return@collect
                    }
                    val allFinished = workInfos.all { it.state.isFinished }
                    if (allFinished) {
                        _isLoading.value = false
                    }
                }
        }
    }
}