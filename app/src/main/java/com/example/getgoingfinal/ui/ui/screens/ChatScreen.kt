package com.example.getgoingfinal.ui.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.getgoingfinal.viewmodel.AppViewModel
import java.time.LocalDate

//dataklass för ett chattmeddelande
data class ChatMessage(
    val id: String,   // unikt ID
    val role: String, // "user" eller "assistant"
    val text: String  // meddelandets text
)

@Composable
fun ChatScreen(viewModel: AppViewModel) {
    val context = LocalContext.current

    // Lokala statevariabler
    var input by remember { mutableStateOf("") } // textfältet
    var isListening by remember { mutableStateOf(false) } // mikrofonstatus
    var messages by remember { mutableStateOf( // lista med meddelanden
        listOf(
            ChatMessage(
                id = "0",
                role = "assistant",
                text = "Hey! Tell me what you did today and I'll log it for you.\nExample: Walked for 30 minutes"
            )
        )
    ) }

    // Permission launcher för att be om mikrofonåtkomst
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startSpeechRecognition(
                context = context,
                onListeningChanged = { isListening = it },
                onResult = { spokenText -> input = spokenText }
            )
        }
    }

    // Funktion för att skicka textmeddelande
    fun handleSend() {
        if (input.isBlank()) return // gör inget om fältet är tomt

        val userText = input.trim()

        // Lägg till användarens meddelande
        messages = messages + ChatMessage(
            id = System.currentTimeMillis().toString(),
            role = "user",
            text = userText
        )

        // Försök tolka meddelandet som aktivitet
        val parsed = viewModel.parseActivity(userText)

        val response = if (parsed != null) {
            // Lägg till aktivitet i ViewModel
            viewModel.addActivity(
                type = parsed.type,
                label = parsed.label,
                duration = parsed.duration,
                date = LocalDate.now().toString()
            )
            // Skapa motiverande svar
            "Logged: ${parsed.label} (${parsed.duration} min)\n${viewModel.getRandomMotivation()}"
        } else {
            // Om tolkningen misslyckas
            "I couldn't understand that activity. Try something like: Walked for 30 minutes"
        }

        // Lägg till assistentens svar i chatten
        messages = messages + ChatMessage(
            id = (System.currentTimeMillis() + 1).toString(),
            role = "assistant",
            text = response
        )


        input = ""
    }

    // Scaffold för layout och padding
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            // Skärmens titel
            Text(
                text = "Log Activity",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Lista med meddelanden (scrollbar)
            LazyColumn(
                modifier = Modifier.weight(1f), // fyller återstående utrymme
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { message ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // Visa roll (USER / ASSISTANT)
                            Text(
                                text = message.role.uppercase(),
                                style = MaterialTheme.typography.labelSmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            // Visa meddelandets text
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // Textfält för användarinmatning
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("What did you do today?") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Rad med knappar, mikrofon och skicka
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Knapp för röstinmatning
                Button(
                    onClick = {
                        val permissionGranted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED

                        if (permissionGranted) {
                            // Starta röstigenkänning direkt
                            startSpeechRecognition(
                                context = context,
                                onListeningChanged = { isListening = it },
                                onResult = { spokenText -> input = spokenText }
                            )
                        } else {
                            // Be om mikrofonåtkomst
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isListening) "Listening..." else "Speak")
                }

                // Knapp för att skicka text
                Button(
                    onClick = { handleSend() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Send")
                }
            }
        }
    }
}

// Hjälpfunktion för röstigenkänning
private fun startSpeechRecognition(
    context: Context,
    onListeningChanged: (Boolean) -> Unit,
    onResult: (String) -> Unit
) {
    // Kolla att enheten stöder röstigenkänning
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
        onResult("Speech recognition not available on this device")
        return
    }

    val speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)

    // Lyssnare som hanterar rösthändelser
    speechRecognizer.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            onListeningChanged(true)
        }

        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            onListeningChanged(false)
        }

        override fun onError(error: Int) {
            onListeningChanged(false)
            speechRecognizer.destroy()
        }

        override fun onResults(results: Bundle?) {
            onListeningChanged(false)

            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val spokenText = matches?.firstOrNull().orEmpty()

            if (spokenText.isNotBlank()) {
                onResult(spokenText)
            }

            speechRecognizer.destroy()
        }

        override fun onPartialResults(partialResults: Bundle?) = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    })

    // Intent som definierar hur röstigenkänningen ska fungera
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
        putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe your activity")
    }

    // Starta lyssningen
    speechRecognizer.startListening(intent)
}