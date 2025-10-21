package com.example.smartnotes.model

class RAGPipeline(private val vectorMemory: VectorMemoryManager, private val summaryModel: SummaryModel, private val repo: com.example.smartnotes.data.NoteRepository) {

    fun summarizeWithContext(queryText: String): String {
        // generate query embedding
        val qVec = summaryModel.generateEmbedding(queryText)
        // find related notes
        val related = vectorMemory.findSimilar(qVec, topK = 3)
        val relatedText = related.joinToString(separator = "\n") { r ->
            val note = repo.getAll().find { it.id == r.noteId }
            note?.content ?: ""
        }.trim()

        val combined = if (relatedText.isBlank()) queryText else (relatedText + "\n\n" + queryText)
        // summarize combined context
        return summaryModel.summarize(combined)
    }
}
