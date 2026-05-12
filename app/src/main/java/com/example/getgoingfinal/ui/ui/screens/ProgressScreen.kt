package com.example.getgoingfinal.ui.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.getgoingfinal.viewmodel.AppViewModel

@Composable
fun ProgressScreen(viewModel: AppViewModel) {

    // Hämta det senaste state från ViewModel
    val state by viewModel.state.collectAsState()

    // Hämta aktiviteter från veckan och beräkna progress
    val weekActivities = viewModel.getWeekActivities()
    val progress = viewModel.getWeekProgress()
    val totalMinutes = weekActivities.sumOf { it.duration }

    // Gruppera aktiviteter per typ och räkna hur många gånger varje typ förekommer
    val typeBreakdown = weekActivities.groupingBy { it.type }.eachCount()

    // Scaffold ger oss en standardlayout med padding för statusbar etc.
    Scaffold { innerPadding ->

        // LazyColumn är en scrollbar lista som laddar items "lazily"
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)          // ta hänsyn till Scaffold padding
                .padding(horizontal = 16.dp),   // lite extra horisontell padding
            contentPadding = PaddingValues(vertical = 16.dp), // padding i toppen och botten
            verticalArrangement = Arrangement.spacedBy(12.dp)  // mellanrum mellan items
        ) {

            // Titel högst upp
            item {
                Text(
                    text = "Progress",
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            // Kort som visar veckans sammanfattning
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Weekly Progress", style = MaterialTheme.typography.titleMedium)
                        Text("$progress%", style = MaterialTheme.typography.headlineSmall)
                        Text("${weekActivities.size} activities")
                        Text("$totalMinutes total minutes")
                    }
                }
            }

            // Visa activity breakdown om det finns något
            if (typeBreakdown.isNotEmpty()) {

                // Rubrik för breakdown
                item {
                    Text(
                        text = "Activity Breakdown",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                // Lista över varje typ och hur många gånger den förekommit
                items(typeBreakdown.entries.toList()) { entry ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = entry.key.name,            // typ av aktivitet
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "${entry.value} times",   // antal gånger
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Rubrik för alla aktiviteter
            item {
                Text(
                    text = "All Activities",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            // Om inga aktiviteter loggats, visa meddelande
            if (state.activities.isEmpty()) {
                item {
                    Text("No activities logged yet")
                }
            } else {
                // Lista alla aktiviteter, nyaste först
                items(state.activities.reversed()) { activity ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(activity.label, style = MaterialTheme.typography.bodyLarge)
                            Text("${activity.duration} min", style = MaterialTheme.typography.bodySmall)
                            Text(activity.date, style = MaterialTheme.typography.bodySmall)

                            // Visa eventuella anteckningar om de finns
                            activity.note?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}