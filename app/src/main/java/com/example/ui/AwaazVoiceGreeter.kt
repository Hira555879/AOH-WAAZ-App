package com.example.ui

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.Locale

/**
 * Plays a warm, natural-sounding FEMALE welcome greeting via Android TextToSpeech.
 * Strictly prioritizes female voices, avoids male voices, uses soft natural rhythm,
 * and formats every user's display name dynamically without hardcoding any name.
 */
class AwaazVoiceGreeter(context: Context) {
  private val appContext = context.applicationContext
  private var tts: TextToSpeech? = null
  private var isReady = false
  private var pendingName: String? = null
  private var pendingMuted: Boolean = false

  init {
    runCatching {
      tts = TextToSpeech(appContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          isReady = true
          configureBestFemaleVoice()
          val queued = pendingName
          if (queued != null) {
            pendingName = null
            if (!pendingMuted) {
              speakInternal(queued)
            }
          }
        }
      }
    }
  }

  private fun configureBestFemaleVoice() {
    val engine = tts ?: return
    val preferredLocale = Locale.US
    runCatching {
      val available = engine.voices?.toList().orEmpty()
      val bestFemale = selectBestFemaleVoice(available)
      if (bestFemale != null) {
        engine.voice = bestFemale
      } else {
        engine.language = preferredLocale
      }
      // Slightly warmer pitch & gentle unhurried pace for soft human-like warmth
      engine.setPitch(1.06f)
      engine.setSpeechRate(0.91f)
    }
  }

  fun speakWelcome(displayName: String?, isMuted: Boolean) {
    if (isMuted) return
    val targetName = displayName?.trim().orEmpty()
    if (!isReady) {
      pendingName = targetName
      pendingMuted = isMuted
      return
    }
    speakInternal(targetName)
  }

  private fun speakInternal(rawName: String) {
    val engine = tts ?: return
    configureBestFemaleVoice()
    val script = buildWelcomeScript(rawName)
    val params = Bundle().apply {
      putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 0.90f)
    }
    runCatching {
      engine.speak(script, TextToSpeech.QUEUE_FLUSH, params, "awaaz_welcome_greeting")
    }
  }

  fun stop() {
    runCatching { tts?.stop() }
  }

  fun release() {
    runCatching {
      tts?.stop()
      tts?.shutdown()
    }
    tts = null
    isReady = false
  }

  companion object {
    private val MALE_TOKENS = listOf(
      "#male", "-male", "_male", " male", "man", "guy", "boy",
      "david", "mark", "george", "daniel", "james", "john",
      "paul", "peter", "arthur", "ryan", "alex", "fred",
      "iom", "iol", "rjs", "tpf",
    )

    private val FEMALE_PRIORITY_TOKENS = listOf(
      "#female", "-female", "_female", "female", "woman",
      "samantha", "karen", "aria", "jenny", "ava", "emma",
      "sarah", "olivia", "heera", "neerja", "aisha", "zoe",
      "sfg", "sfb", "iob", "iog", "tpc", "tpd",
    )

    private val HIGH_QUALITY_TOKENS = listOf(
      "neural", "natural", "journey", "studio", "wavenet", "hd", "enhanced", "network",
    )

    fun selectBestFemaleVoice(voices: List<Voice>): Voice? {
      if (voices.isEmpty()) return null
      return voices
        .filter { voice ->
          val lower = voice.name.lowercase(Locale.ROOT)
          val lang = voice.locale?.language?.lowercase(Locale.ROOT).orEmpty()
          val isEnglishOrLocal = lang == "en" || lang == "ur" || lang == "hi" || lang == "ar"
          val hasMaleMarker = MALE_TOKENS.any { token -> lower.contains(token) }
          isEnglishOrLocal && !hasMaleMarker
        }
        .maxByOrNull { voice -> scoreFemaleVoice(voice) }
    }

    internal fun scoreFemaleVoice(voice: Voice): Int {
      val name = voice.name.lowercase(Locale.ROOT)
      val localeTag = voice.locale?.toLanguageTag()?.lowercase(Locale.ROOT).orEmpty()
      var score = 0
      if (FEMALE_PRIORITY_TOKENS.any { name.contains(it) }) score += 100
      if (HIGH_QUALITY_TOKENS.any { name.contains(it) }) score += 45
      if (voice.quality >= Voice.QUALITY_HIGH) score += 25
      if (voice.quality >= Voice.QUALITY_VERY_HIGH) score += 20
      if (!voice.isNetworkConnectionRequired) score += 10 // Reliable instant playback at app launch
      if (localeTag.startsWith("en-us") || localeTag.startsWith("en-gb")) score += 15
      if (MALE_TOKENS.any { name.contains(it) }) score -= 500
      return score
    }

    /**
     * Builds the natural spoken greeting script using the dynamic user name.
     * Falls back to "Welcome to AWAAZ" when no name is available.
     * Normalizes punctuation & spacing so diverse names sound warm and natural.
     */
    fun buildWelcomeScript(rawName: String?): String {
      val cleaned = rawName
        ?.trim()
        ?.replace(Regex("\\s+"), " ")
        ?.replace("_", " ")
        ?.trim()
        .orEmpty()

      if (cleaned.isEmpty()) {
        return "Welcome to AWAAZ."
      }
      // Split CamelCase if someone typed e.g. "HiraSarwar" -> "Hira Sarwar" for natural pronunciation
      val spaced = cleaned.replace(Regex("([a-z])([A-Z])"), "$1 $2")
      return "Welcome, $spaced."
    }
  }
}
