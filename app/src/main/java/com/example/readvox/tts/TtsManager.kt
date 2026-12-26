package com.example.readvox.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class TtsPlaybackState(
    val isReady: Boolean = false,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val currentChunkIndex: Int = 0,
    val totalChunks: Int = 0,
    val currentChunkText: String = "",
    val speechRate: Float = 1.0f,
    val pitch: Float = 1.0f,
    val selectedLanguage: Locale = Locale.US,
    val selectedVoiceName: String? = null,
    val errorMessage: String? = null
)

class TtsManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)

    private val _state = MutableStateFlow(TtsPlaybackState())
    val state: StateFlow<TtsPlaybackState> = _state.asStateFlow()

    private var textChunks: List<String> = emptyList()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val defaultLangResult = tts?.setLanguage(Locale.US)
            val isSuccess = defaultLangResult != TextToSpeech.LANG_MISSING_DATA &&
                    defaultLangResult != TextToSpeech.LANG_NOT_SUPPORTED

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _state.value = _state.value.copy(isPlaying = true, isPaused = false)
                }

                override fun onDone(utteranceId: String?) {
                    handleUtteranceDone()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isPaused = false,
                        errorMessage = "Speech playback error."
                    )
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isPaused = false,
                        errorMessage = "Speech playback error (code $errorCode)."
                    )
                }
            })

            _state.value = _state.value.copy(
                isReady = true,
                selectedLanguage = tts?.language ?: Locale.US,
                selectedVoiceName = tts?.voice?.name
            )
        } else {
            _state.value = _state.value.copy(
                isReady = false,
                errorMessage = "TextToSpeech engine failed to initialize."
            )
        }
    }

    fun playText(fullText: String, startFromChunkIndex: Int = 0) {
        if (!_state.value.isReady || fullText.isBlank()) return

        textChunks = splitTextIntoChunks(fullText)
        if (textChunks.isEmpty()) return

        val startIndex = startFromChunkIndex.coerceIn(0, textChunks.lastIndex)
        _state.value = _state.value.copy(
            isPlaying = true,
            isPaused = false,
            currentChunkIndex = startIndex,
            totalChunks = textChunks.size,
            currentChunkText = textChunks[startIndex],
            errorMessage = null
        )

        speakChunk(startIndex)
    }

    fun pause() {
        if (_state.value.isPlaying) {
            tts?.stop()
            _state.value = _state.value.copy(
                isPlaying = false,
                isPaused = true
            )
        }
    }

    fun resume() {
        if (_state.value.isPaused && textChunks.isNotEmpty()) {
            val chunkIndex = _state.value.currentChunkIndex.coerceIn(0, textChunks.lastIndex)
            _state.value = _state.value.copy(
                isPlaying = true,
                isPaused = false,
                currentChunkText = textChunks[chunkIndex]
            )
            speakChunk(chunkIndex)
        }
    }

    fun stop() {
        tts?.stop()
        textChunks = emptyList()
        _state.value = _state.value.copy(
            isPlaying = false,
            isPaused = false,
            currentChunkIndex = 0,
            totalChunks = 0,
            currentChunkText = ""
        )
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.5f, 2.5f)
        tts?.setSpeechRate(clamped)
        _state.value = _state.value.copy(speechRate = clamped)
    }

    fun setPitch(pitch: Float) {
        val clamped = pitch.coerceIn(0.5f, 2.0f)
        tts?.setPitch(clamped)
        _state.value = _state.value.copy(pitch = clamped)
    }

    fun getAvailableLanguages(): List<Locale> {
        val available = tts?.availableLanguages ?: return listOf(Locale.US)
        return available.filterNotNull().sortedBy { it.displayName }
    }

    fun setLanguage(locale: Locale): Boolean {
        val result = tts?.setLanguage(locale)
        val success = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
        if (success) {
            _state.value = _state.value.copy(selectedLanguage = locale)
        }
        return success
    }

    fun getAvailableVoices(): List<Voice> {
        val voices = tts?.voices ?: return emptyList()
        return voices.filterNotNull().sortedBy { it.name }
    }

    fun setVoice(voice: Voice): Boolean {
        return try {
            tts?.voice = voice
            _state.value = _state.value.copy(selectedVoiceName = voice.name)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun seekToChunk(chunkIndex: Int) {
        if (textChunks.isEmpty()) return
        val targetIndex = chunkIndex.coerceIn(0, textChunks.lastIndex)
        val wasPlaying = _state.value.isPlaying

        tts?.stop()
        _state.value = _state.value.copy(
            currentChunkIndex = targetIndex,
            currentChunkText = textChunks[targetIndex]
        )

        if (wasPlaying) {
            speakChunk(targetIndex)
        }
    }

    private fun speakChunk(index: Int) {
        if (index !in textChunks.indices) {
            stop()
            return
        }

        val chunk = textChunks[index]
        val utteranceId = "READVOX_CHUNK_$index"

        tts?.setSpeechRate(_state.value.speechRate)
        tts?.setPitch(_state.value.pitch)

        tts?.speak(chunk, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    private fun handleUtteranceDone() {
        val nextIndex = _state.value.currentChunkIndex + 1
        if (nextIndex < textChunks.size && _state.value.isPlaying) {
            _state.value = _state.value.copy(
                currentChunkIndex = nextIndex,
                currentChunkText = textChunks[nextIndex]
            )
            speakChunk(nextIndex)
        } else {
            // Finished playing document
            _state.value = _state.value.copy(
                isPlaying = false,
                isPaused = false,
                currentChunkIndex = 0,
                currentChunkText = ""
            )
        }
    }

    private fun splitTextIntoChunks(text: String, maxChunkLength: Int = 800): List<String> {
        if (text.isBlank()) return emptyList()

        val rawParagraphs = text.split("\n+")
        val chunks = mutableListOf<String>()

        for (paragraph in rawParagraphs) {
            val trimmedPara = paragraph.trim()
            if (trimmedPara.isEmpty()) continue

            if (trimmedPara.length <= maxChunkLength) {
                chunks.add(trimmedPara)
            } else {
                // Split long paragraph by sentence punctuation (. ! ?)
                val sentences = trimmedPara.split("(?<=[.!?])\\s+".toRegex())
                var currentChunk = StringBuilder()

                for (sentence in sentences) {
                    if (currentChunk.length + sentence.length <= maxChunkLength) {
                        if (currentChunk.isNotEmpty()) currentChunk.append(" ")
                        currentChunk.append(sentence)
                    } else {
                        if (currentChunk.isNotEmpty()) {
                            chunks.add(currentChunk.toString().trim())
                            currentChunk = StringBuilder()
                        }
                        if (sentence.length <= maxChunkLength) {
                            currentChunk.append(sentence)
                        } else {
                            // Break extremely long sentence by length
                            sentence.chunked(maxChunkLength).forEach { sub ->
                                chunks.add(sub.trim())
                            }
                        }
                    }
                }
                if (currentChunk.isNotEmpty()) {
                    chunks.add(currentChunk.toString().trim())
                }
            }
        }

        return chunks.ifEmpty { listOf(text.take(maxChunkLength)) }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
