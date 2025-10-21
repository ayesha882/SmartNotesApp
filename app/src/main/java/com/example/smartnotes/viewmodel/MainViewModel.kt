package com.example.smartnotes.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartnotes.data.NoteRepository
import com.example.smartnotes.model.SummaryModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = NoteRepository()
    private val summaryModel = SummaryModel(application.assets)

    private val _notes = MutableStateFlow(repo.getAll())
    val notes: StateFlow<List<com.example.smartnotes.data.Note>> = _notes

    private val _summary = MutableStateFlow("")
    val summary: StateFlow<String> = _summary

    fun addNote(title: String, content: String) {
        repo.add(title, content)
        _notes.value = repo.getAll()
    }

    fun summarizeText(text: String) {
        viewModelScope.launch {
            val s = summaryModel.summarize(text)
            _summary.value = s
        }
    }
}
