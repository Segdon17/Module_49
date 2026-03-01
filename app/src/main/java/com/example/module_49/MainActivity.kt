package com.example.module_49

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.module_49.ui.theme.Module_49Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Module_49Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    WeatherScreen()
                }
            }
        }
    }
}

@Composable
fun WeatherScreen(viewModel: WeatherViewModel = viewModel()) {
    val context = LocalContext.current
    val isLoading by viewModel.isLoading.collectAsState()
    val cityStates by viewModel.cityStates.collectAsState()
    val finalResult by viewModel.finalResult.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Weather Forecast",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(cityStates) { city ->
                CityRow(city)
            }
        }

        if (finalResult.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Text(
                    text = finalResult,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Button(
            onClick = { viewModel.startWork(context) },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoading) "In progress..." else "Get Forecast")
        }

        if (isLoading) {
            Text(
                text = "Loading... (${cityStates.count { it.status == "loading" }} in progress)",
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun CityRow(city: CityState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = city.name, style = MaterialTheme.typography.bodyLarge)
        when (city.status) {
            "loading" -> Text(text = "Loading...", color = MaterialTheme.colorScheme.primary)
            "done" -> {
                Row {
                    Text(text = "Ready", color = MaterialTheme.colorScheme.secondary)
                    city.temperature?.let {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "$it°C")
                    }
                }
            }
            else -> Text(text = "Waiting")
        }
    }
}