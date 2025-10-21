package com.example.smartnotes.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartnotes.data.NoteRepository
import com.example.smartnotes.model.SummaryModel
import com.example.smartnotes.model.VectorMemoryManager
import com.example.smartnotes.model.RAGPipeline
import com.example.smartnotes.util.TTSManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = NoteRepository()
    private val summaryModel = SummaryModel(application.assets)
    private val vectorMemory = VectorMemoryManager()
    private val rag = RAGPipeline(vectorMemory, summaryModel, repo)
    private val tts = TTSManager(application.applicationContext)

    private val _notes = MutableStateFlow(repo.getAll())
    val notes: StateFlow<List<com.example.smartnotes.data.Note>> = _notes

    private val _summary = MutableStateFlow("")
    val summary: StateFlow<String> = _summary

    fun addNote(title: String, content: String) {
        val note = repo.add(title, content)
        // generate embedding for note and store in vector memory
        val emb = summaryModel.generateEmbedding(content)
        vectorMemory.addEmbedding(note.id, emb)
        _notes.value = repo.getAll()
    }

    fun summarizeText(text: String) {
        viewModelScope.launch {
            // Use RAGPipeline to enrich summarization with related notes
            val s = rag.summarizeWithContext(text)
            _summary.value = s
            // speak the summary using TTS
            tts.speak(s)
        }
    }

    override fun onCleared() {
        super.onCleared()
        tts.shutdown()
    }
}
