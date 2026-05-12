package com.example.getgoingfinal.ui.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.getgoingfinal.data.model.ActivityType
import com.example.getgoingfinal.viewmodel.AppViewModel

/**
 * En skärm som låter användaren hantera sina träningsmål.
 *
 * Denna Composable tillhandahåller ett gränssnitt för att:
 * - Skapa nya mål med en titel, målantal och [ActivityType].
 * - Visa en lista över aktiva mål med förloppsindikatorer.
 * - Ta bort aktiva mål.
 * - Visa en lista över slutförda mål.
 *
 * @param viewModel Den [AppViewModel] som används för att hantera tillstånd och logik för mål.
 */
@Composable
fun GoalsScreen(viewModel: AppViewModel) {

    // Hämta senaste state från ViewModel
    val state by viewModel.state.collectAsState()

    // Lokala statevariabler för nya mål
    var title by remember { mutableStateOf("") }           // titel på målet
    var targetCount by remember { mutableStateOf("3") }    // målantal (som text)
    var selectedType by remember { mutableStateOf(ActivityType.WALK) }  // valt aktivitetstyp
    var expanded by remember { mutableStateOf(false) }     // dropdown-menu expanded state

    // Dela upp mål i aktiva och avslutade
    val activeGoals = state.goals.filter { !it.completed }
    val completedGoals = state.goals.filter { it.completed }

    // Scaffold ger layout med korrekt padding för systembars
    Scaffold { innerPadding ->

        // LazyColumn används för en scrollbar lista
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)          // ta hänsyn till Scaffold padding
                .padding(horizontal = 16.dp),   // extra horisontell padding
            contentPadding = PaddingValues(vertical = 16.dp), // padding i toppen och botten
            verticalArrangement = Arrangement.spacedBy(12.dp)  // mellanrum mellan items
        ) {

            // Skärmens huvudtitel
            item {
                Text(
                    text = "Goals",
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            // Kort för att skapa nytt mål
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        // Textfält för mål titel
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Goal title") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Textfält för målantal, tillåter endast siffror
                        OutlinedTextField(
                            value = targetCount,
                            onValueChange = { targetCount = it.filter { char -> char.isDigit() } },
                            label = { Text("Target count") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Knapp för att välja aktivitetstyp (dropdown)
                        Button(
                            onClick = { expanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Activity Type: ${selectedType.name}")
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            ActivityType.entries.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type.name) },
                                    onClick = {
                                        selectedType = type   // uppdatera vald typ
                                        expanded = false      // stäng dropdown
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Skapa mål-knapp
                        Button(
                            onClick = {
                                val target = targetCount.toIntOrNull() ?: 0
                                if (title.isNotBlank() && target > 0) {
                                    viewModel.addGoal(
                                        title = title.trim(),
                                        targetCount = target,
                                        activityType = selectedType
                                    )
                                    // Reset input efter skapande
                                    title = ""
                                    targetCount = "3"
                                    selectedType = ActivityType.WALK
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create Goal")
                        }
                    }
                }
            }

            // Om det finns aktiva mål, visa dem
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
                            Text(goal.title, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(8.dp))

                            // Progressindikator för målets framsteg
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

                            Spacer(modifier = Modifier.height(8.dp))

                            // Ta bort mål-knapp
                            Button(
                                onClick = { viewModel.removeGoal(goal.id) }
                            ) {
                                Text("Remove")
                            }
                        }
                    }
                }
            }

            // Visa avslutade mål om det finns några
            if (completedGoals.isNotEmpty()) {
                item {
                    Text(
                        text = "Completed Goals",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(completedGoals) { goal ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(goal.title, style = MaterialTheme.typography.bodyLarge)
                            Text("Completed", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
