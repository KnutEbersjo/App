package com.example.getgoingfinal.ui.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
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
fun DashboardScreen(viewModel: AppViewModel) {

    // Hämta senaste state från ViewModel
    val state by viewModel.state.collectAsState()

    // Hämta veckans aktiviteter och progress
    val weekActivities = viewModel.getWeekActivities()
    val progress = viewModel.getWeekProgress()

    // Filtrera aktiva mål
    val activeGoals = state.goals.filter { !it.completed }

    // Scaffold ger standardlayout med korrekt padding
    Scaffold { innerPadding ->

        // LazyColumn används för scrollbar lista
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)          // ta hänsyn till Scaffold padding
                .padding(horizontal = 20.dp),   // extra horisontell padding
            contentPadding = PaddingValues(top = 32.dp, bottom = 32.dp), // padding topp/botten
            verticalArrangement = Arrangement.spacedBy(12.dp)  // mellanrum mellan items
        ) {

            // Hälsning / introduktion högst upp
            item {
                Text(
                    text = viewModel.getGreeting(),        // t.ex. "Good morning!"
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Let's get going.",
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            // Kort som visar veckans progress
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Weekly Progress",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$progress%",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Knapp för att snabbt lägga till en testaktivitet
            item {
                Button(
                    onClick = {
                        viewModel.addActivity(
                            type = com.example.getgoingfinal.data.model.ActivityType.WALK,
                            label = "Quick test walk",
                            duration = 15,
                            date = java.time.LocalDate.now().toString()
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Activity")
                }
            }

            // Visa aktiva mål om det finns några
            if (activeGoals.isNotEmpty()) {
                item {
                    Text(
                        text = "Active Goals",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(activeGoals) { goal ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = goal.title,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // Progressindikator för målet
                            LinearProgressIndicator(
                                progress = {
                                    if (goal.targetCount == 0) 0f
                                    else goal.currentCount.toFloat() / goal.targetCount.toFloat()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${goal.currentCount} / ${goal.targetCount}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Rubrik för senaste aktiviteter
            item {
                Text(
                    text = "Recent Activity",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            // Om inga aktiviteter loggats, visa meddelande
            if (weekActivities.isEmpty()) {
                item {
                    Text(
                        text = "No activities logged yet",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                // Lista senaste aktiviteter, nyaste först
                items(weekActivities.reversed()) { activity ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = activity.label,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${activity.duration} min • ${activity.date}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            // Visa anteckning om den finns
                            activity.note?.let { note ->
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}