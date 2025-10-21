package com.example.smartnotes.ui

import ads_mobile_sdk.h6
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartnotes.viewmodel.MainViewModel

@Composable
fun MainScreen(vm: MainViewModel = viewModel()) {
    val notes by vm.notes.collectAsState()
    val summary by vm.summary.collectAsState()
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Scaffold(topBar = {
        TopAppBar(title = { Text("SmartNotes — Offline Summarizer") })
    }) { padding ->
        Column(modifier = Modifier
            .padding(padding)
            .padding(16.dp)
            .verticalScroll(scrollState)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Content") }, modifier = Modifier
                .fillMaxWidth()
                .height(160.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                Button(onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        vm.addNote(title.trim(), content.trim())
                        title = ""
                        content = ""
                    }
                }) {
                    Text("Add Note")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    if (content.isNotBlank()) vm.summarizeText(content.trim())
                }) {
                    Text("Summarize")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Summary:", style = MaterialTheme.typography.h6)
            Text(summary.ifBlank { "No summary yet. Enter content and press Summarize." })
            Spacer(modifier = Modifier.height(24.dp))
            Text("Notes", style = MaterialTheme.typography.h6)
            for (n in notes) {
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), elevation = 4.dp) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(n.title, style = MaterialTheme.typography.subtitle1)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(n.content, maxLines = 4)
                    }
                }
            }
        }
    }
}
