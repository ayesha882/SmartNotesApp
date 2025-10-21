package com.example.smartnotes.model

import kotlin.math.sqrt

data class NoteEmbedding(val noteId: Long, val vector: FloatArray)

class VectorMemoryManager {
    private val memory = mutableListOf<NoteEmbedding>()

    fun addEmbedding(noteId: Long, vector: FloatArray) {
        memory.add(NoteEmbedding(noteId, vector))
    }

    fun findSimilar(queryVector: FloatArray, topK: Int = 3): List<NoteEmbedding> {
        return memory.map { Pair(it, cosineSimilarity(it.vector, queryVector)) }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(topK)
    }

    private fun cosineSimilarity(v1: FloatArray, v2: FloatArray): Float {
        val dot = v1.zip(v2) { a, b -> a * b }.sum()
        val norm1 = sqrt(v1.sumOf { (it * it).toDouble() }).toFloat()
        val norm2 = sqrt(v2.sumOf { (it * it).toDouble() }).toFloat()
        return if (norm1 != 0f && norm2 != 0f) dot / (norm1 * norm2) else 0f
    }
}
