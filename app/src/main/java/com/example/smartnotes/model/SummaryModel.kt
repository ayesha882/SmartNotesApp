package com.example.smartnotes.model

import android.content.res.AssetManager
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.min
import kotlin.math.sqrt

class SummaryModel(private val assetManager: AssetManager) {

    private var tflite: Interpreter? = null

    init {
        try {
            val modelName = "summarization.tflite"
            val fd = assetManager.openFd(modelName)
            val inputStream = FileInputStream(fd.fileDescriptor)
            val channel = inputStream.channel
            val startOffset = fd.startOffset
            val declaredLength = fd.declaredLength
            val mapped: MappedByteBuffer = channel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
            tflite = Interpreter(mapped)
        } catch (e: Exception) {
            tflite = null
        }
    }

    /** Generate a deterministic embedding for the text (fallback). 
     *  For real models, replace this with model-generated embeddings.
     */
    fun generateEmbedding(text: String, dim: Int = 128): FloatArray {
        val vec = FloatArray(dim)
        val words = text.lowercase().split(Regex("\\W+"))
        for ((i, w) in words.withIndex()) {
            val idx = (i % dim)
            vec[idx] = vec[idx] + (w.hashCode() % 100) / 100.0f
        }
        // normalize
        val norm = sqrt(vec.fold(0.0f) { acc, v -> acc + v*v })
        return if (norm > 0f) vec.map { it / norm }.toFloatArray() else vec
    }

    /** Public API: returns a short summary. */
    fun summarize(text: String, maxSentences: Int = 2): String {
        tflite?.let {
            try {
                // NOTE: this is a placeholder - real TFLite models require tokenization and specific tensors.
                val input = arrayOf(text)
                val output = Array(1) { arrayOf("") }
                it.run(input, output)
                val result = output[0][0]
                return result ?: fallbackSummarize(text, maxSentences)
            } catch (ex: Exception) {
                return fallbackSummarize(text, maxSentences)
            }
        }
        return fallbackSummarize(text, maxSentences)
    }

    private fun fallbackSummarize(text: String, maxSentences: Int): String {
        val sentences = text.split(Regex("(?<=[.!?])\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
        if (sentences.size <= maxSentences) return text
        val freq = mutableMapOf<String, Int>()
        val words = Regex("\\w+").findAll(text.lowercase()).map { it.value }.toList()
        for (w in words) freq[w] = freq.getOrDefault(w, 0) + 1
        val scored = sentences.map { s ->
            val sWords = Regex("\\w+").findAll(s.lowercase()).map { it.value }
            val score = sWords.sumOf { freq.getOrDefault(it, 0) }
            Pair(s, score)
        }.sortedByDescending { it.second }
        val top = scored.take(min(maxSentences, scored.size)).map { it.first }
        val ordered = sentences.filter { top.contains(it) }
        return ordered.joinToString(" ")
    }
}
