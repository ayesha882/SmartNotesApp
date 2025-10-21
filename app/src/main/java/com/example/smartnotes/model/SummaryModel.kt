package com.example.smartnotes.model

import android.content.res.AssetManager
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.min

class SummaryModel(private val assetManager: AssetManager) {

    private var tflite: Interpreter? = null

    init {
        // Attempt to load TFLite model if present in assets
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
            // Model not present — fallback will be used
            tflite = null
        }
    }

    /** Public API: returns a short summary. */
    fun summarize(text: String, maxSentences: Int = 2): String {
        // If TFLite loaded, call modelPathSummarize (pseudocode / example)
        tflite?.let {
            try {
                // NOTE: exact input/output shapes depend on the model.
                // Here we only provide a placeholder example of how to call the interpreter.
                val input = arrayOf(text) // real models need tokenized input
                val output = Array(1) { arrayOf<String>("") }
                it.run(input, output)
                val result = output[0][0]
                return result ?: fallbackSummarize(text, maxSentences)
            } catch (ex: Exception) {
                // On any error, fallback
                return fallbackSummarize(text, maxSentences)
            }
        }

        // Fallback extractive summarization
        return fallbackSummarize(text, maxSentences)
    }

    /** Very small extractive summarizer: ranks sentences by TF heuristics. */
    private fun fallbackSummarize(text: String, maxSentences: Int): String {
        val sentences = text.split(Regex("(?<=[.!?])\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
        if (sentences.size <= maxSentences) return text

        // Compute word frequencies
        val freq = mutableMapOf<String, Int>()
        val words = Regex("\\w+").findAll(text.lowercase()).map { it.value }.toList()
        for (w in words) freq[w] = freq.getOrDefault(w, 0) + 1

        // Score sentences by sum of frequencies
        val scored = sentences.map { s ->
            val sWords = Regex("\\w+").findAll(s.lowercase()).map { it.value }
            val score = sWords.sumOf { freq.getOrDefault(it, 0) }
            Pair(s, score)
        }.sortedByDescending { it.second }

        val top = scored.take(min(maxSentences, scored.size)).map { it.first }

        // Preserve original order
        val ordered = sentences.filter { top.contains(it) }
        return ordered.joinToString(" ")
    }
}
