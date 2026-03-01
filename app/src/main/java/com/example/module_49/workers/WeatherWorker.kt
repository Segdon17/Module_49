package com.example.module_49

import android.content.Context
import androidx.work.*
import kotlinx.coroutines.delay

class FetchCityWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val city = inputData.getString("city") ?: return Result.failure()
        val index = inputData.getInt("index", -1)
        if (index == -1) return Result.failure()

        setForegroundAsync(NotificationHelper.createForegroundInfo(applicationContext, "Fetching $city..."))

        // Simulate download
        delay(3000)

        val temperature = (-10..30).random()

        // Update progress
        WeatherProgress.updateCity(city, "done", temperature)
        NotificationHelper.updateNotification(applicationContext, getProgressMessage())

        return Result.success(
            Data.Builder()
                .putString("city_$index", city)
                .putInt("temp_$index", temperature)
                .build()
        )
    }

    private fun getProgressMessage(): String {
        val cities = WeatherProgress.cityStates.value
        val done = cities.filter { it.status == "done" }.map { it.name }
        val loading = cities.filter { it.status == "loading" }.map { it.name }
        return when {
            done.isEmpty() -> "Fetching weather for ${cities.size} cities..."
            loading.isEmpty() -> "All data received, generating report..."
            else -> "Ready: ${done.joinToString(" and ")}; ${loading.joinToString(", ")} in progress..."
        }
    }
}

class AggregateWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        setForegroundAsync(NotificationHelper.createForegroundInfo(applicationContext, "Generating report..."))

        val allData = inputData.keyValueMap
        val cities = mutableListOf<String>()
        val temps = mutableListOf<Int>()

        for (i in 0 until 4) {
            val cityKey = "city_$i"
            val tempKey = "temp_$i"
            if (allData.containsKey(cityKey) && allData.containsKey(tempKey)) {
                cities.add(allData[cityKey] as String)
                temps.add(allData[tempKey] as Int)
            }
        }

        if (cities.isEmpty()) return Result.failure()

        val average = temps.average().toInt()
        delay(2000)

        // Build final result string
        val resultBuilder = StringBuilder()
        for (i in cities.indices) {
            val city = cities[i]
            val temp = temps[i]
            val weather = if (temp > 15) "sunny" else if (temp < 0) "snow" else "rain"
            resultBuilder.append("$city: $temp°C, $weather\n")
        }
        resultBuilder.append("\nAverage temperature: $average°C")
        val resultMessage = resultBuilder.toString()

        WeatherProgress.setFinalResult(resultMessage)
        NotificationHelper.updateNotification(applicationContext, "Report ready! Average $average°C", ongoing = false)

        return Result.success(
            Data.Builder()
                .putString("result", resultMessage)
                .build()
        )
    }
}