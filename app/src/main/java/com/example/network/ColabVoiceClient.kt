package com.example.network

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

data class ColabConnection(
    val url: String,
    val token: String
)

data class ColabHealthResult(
    val connected: Boolean,
    val gpu: String = "",
    val message: String = ""
)

data class GeneratedSpeechResult(
    val filePath: String,
    val mimeType: String,
    val durationSec: Float
)

class ColabVoiceClient(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val urlRegex = Regex("^https://[a-z0-9-]+\\.trycloudflare\\.com$", RegexOption.IGNORE_CASE)
    private val tokenRegex = Regex("^[A-Za-z0-9_-]{8,64}$")
    private val jobIdRegex = Regex("^[a-f0-9]{6,32}$")

    fun parseCode(rawCode: String): ColabConnection {
        val parts = rawCode.trim().split("|")
        if (parts.size != 2) {
            throw IllegalArgumentException("Format kode salah. Salin seluruh baris dari Colab (URL|TOKEN).")
        }
        val url = parts[0].trim().trimEnd('/')
        val token = parts[1].trim()
        if (!urlRegex.matches(url)) {
            throw IllegalArgumentException("URL tidak valid. Harus berakhiran .trycloudflare.com")
        }
        if (!tokenRegex.matches(token)) {
            throw IllegalArgumentException("Token tidak valid.")
        }
        return ColabConnection(url = url, token = token)
    }

    suspend fun checkHealth(rawCode: String): ColabHealthResult = withContext(Dispatchers.IO) {
        try {
            val conn = parseCode(rawCode)
            val req = Request.Builder()
                .url("${conn.url}/health")
                .addHeader("X-Token", conn.token)
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val bodyStr = resp.body?.string().orEmpty()
                val obj = runCatching { JSONObject(bodyStr) }.getOrElse { JSONObject() }
                if (!resp.isSuccessful) {
                    val detail = obj.optString("detail").ifBlank {
                        "HTTP ${resp.code}. Colab mungkin sudah mati; jalankan ulang notebook."
                    }
                    return@withContext ColabHealthResult(false, message = detail)
                }
                ColabHealthResult(
                    connected = true,
                    gpu = obj.optString("gpu", "GPU T4")
                )
            }
        } catch (e: Exception) {
            ColabHealthResult(
                connected = false,
                message = e.message ?: "Colab tidak bisa dihubungi. Pastikan notebook masih berjalan."
            )
        }
    }

    suspend fun generateSpeech(
        rawCode: String,
        mode: String,
        text: String,
        referenceBase64: String?,
        referenceText: String?,
        style: String?,
        steps: Int,
        probeDuration: (String) -> Float,
        onProgress: (String) -> Unit
    ): GeneratedSpeechResult = withContext(Dispatchers.IO) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) throw IllegalArgumentException("Teks kosong.")
        if (cleanText.length > 1500) throw IllegalArgumentException("Teks terlalu panjang (maks 1500 karakter).")
        if (mode !in listOf("clone", "female", "male")) throw IllegalArgumentException("Mode suara tidak valid.")
        if (mode == "clone" && referenceBase64.isNullOrBlank()) {
            throw IllegalArgumentException("Rekam atau unggah suara contoh dulu.")
        }

        val conn = parseCode(rawCode)
        val payload = JSONObject().apply {
            put("text", cleanText)
            put("mode", mode)
            put("reference_b64", if (mode == "clone") referenceBase64 else JSONObject.NULL)
            put("reference_text", referenceText?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
            put("style", style?.trim()?.take(200)?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
            put("steps", steps.coerceIn(4, 24))
            put("cfg", 2.0)
        }

        val startReq = Request.Builder()
            .url("${conn.url}/jobs")
            .addHeader("X-Token", conn.token)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        val jobId = client.newCall(startReq).execute().use { resp ->
            val bodyStr = resp.body?.string().orEmpty()
            val obj = runCatching { JSONObject(bodyStr) }.getOrElse { JSONObject() }
            if (!resp.isSuccessful) {
                val detail = obj.optString("detail").ifBlank { "HTTP ${resp.code} gagal memulai job." }
                throw IllegalStateException(detail)
            }
            obj.optString("job_id").also { id ->
                if (!jobIdRegex.matches(id)) throw IllegalStateException("ID pekerjaan tidak valid.")
            }
        }

        var pollAttempts = 0
        while (pollAttempts < 120) {
            pollAttempts++
            val pollReq = Request.Builder()
                .url("${conn.url}/jobs/$jobId")
                .addHeader("X-Token", conn.token)
                .get()
                .build()

            var doneObj: JSONObject? = null
            client.newCall(pollReq).execute().use { resp ->
                val bodyStr = resp.body?.string().orEmpty()
                val obj = runCatching { JSONObject(bodyStr) }.getOrElse { JSONObject() }
                if (!resp.isSuccessful) {
                    val detail = obj.optString("detail").ifBlank { "HTTP ${resp.code} saat memantau job." }
                    throw IllegalStateException(detail)
                }
                when (obj.optString("status")) {
                    "done" -> doneObj = obj
                    "error" -> throw IllegalStateException(obj.optString("error", "Pembuatan suara gagal."))
                    else -> onProgress(obj.optString("progress", "Memproses suara AI..."))
                }
            }

            if (doneObj != null) {
                val obj = doneObj!!
                val audioB64 = obj.optString("audio_b64", obj.optString("audioBase64"))
                val mime = obj.optString("mime", "audio/wav")
                if (audioB64.isBlank()) throw IllegalStateException("Audio kosong dari server Colab.")
                val bytes = Base64.decode(audioB64, Base64.DEFAULT)
                val ext = if (mime.contains("mpeg") || mime.contains("mp3")) "mp3" else "wav"
                val outDir = File(context.cacheDir, "ai_voices").apply { mkdirs() }
                val outFile = File(outDir, "narasi_${UUID.randomUUID()}.$ext")
                outFile.writeBytes(bytes)
                val dur = probeDuration(outFile.absolutePath).coerceAtLeast(1.5f)
                return@withContext GeneratedSpeechResult(
                    filePath = outFile.absolutePath,
                    mimeType = mime,
                    durationSec = dur
                )
            }
            delay(2200L)
        }
        throw IllegalStateException("Batas waktu pembuatan suara terlampaui.")
    }
}
