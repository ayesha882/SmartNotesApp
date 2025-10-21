package com.example.smartnotes.data

class NoteRepository {
    private val notes = mutableListOf<Note>()
    private var nextId = 1L

    init {
        add("Grocery list", "Buy milk, eggs, bread, and tomatoes. Also check eggs expiry.")
        add("Meeting notes", "Discuss Q3 roadmap, hit milestones, assign owners, follow-up next week.")
        add("Project idea", "Offline AI on device for privacy-first summarization and search.")
    }

    fun add(title: String, content: String): Note {
        val n = Note(nextId++, title, content)
        notes += n
        return n
    }

    fun getAll(): List<Note> = notes.toList()
}
