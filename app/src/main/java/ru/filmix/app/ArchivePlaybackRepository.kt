package ru.filmix.app

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

internal data class ArchiveSubtitle(val uri: Uri, val mimeType: String, val language: String)
internal data class ArchivePlaybackSource(val videoUri: Uri, val subtitles: List<ArchiveSubtitle>)

internal object ArchivePlaybackRepository {
    suspend fun resolve(identifier: String): ArchivePlaybackSource = withContext(Dispatchers.IO) {
        val connection = (URL("https://archive.org/metadata/${URLEncoder.encode(identifier, Charsets.UTF_8.name())}")
            .openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 20000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "FILM-HOUSE-Android/1.0")
        }
        try {
            val root = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val files = root.optJSONArray("files") ?: error("Источник не предоставил список файлов")
            data class Candidate(val name: String, val score: Int, val size: Long)
            val videos = mutableListOf<Candidate>()
            val subtitles = mutableListOf<ArchiveSubtitle>()

            for (i in 0 until files.length()) {
                val file = files.optJSONObject(i) ?: continue
                if (file.optString("private") == "true") continue
                val name = file.optString("name")
                if (name.isBlank()) continue
                val lower = name.lowercase()
                val format = file.optString("format").lowercase()
                val size = file.optString("size").toLongOrNull() ?: 0L

                val subtitleMime = when {
                    lower.endsWith(".vtt") -> "text/vtt"
                    lower.endsWith(".srt") -> "application/x-subrip"
                    lower.endsWith(".ttml") || lower.endsWith(".dfxp") -> "application/ttml+xml"
                    else -> null
                }
                if (subtitleMime != null) {
                    val language = Regex("(?:^|[._-])([a-z]{2,3})(?:[._-]|$)", RegexOption.IGNORE_CASE)
                        .find(name)?.groupValues?.getOrNull(1) ?: "und"
                    subtitles += ArchiveSubtitle(
                        Uri.parse("https://archive.org/download/$identifier/${Uri.encode(name)}"),
                        subtitleMime,
                        language
                    )
                    continue
                }

                val extension = lower.substringAfterLast('.', "")
                val score = when {
                    extension == "mp4" && (format.contains("mpeg4") || format.contains("h.264")) -> 100
                    extension == "mp4" -> 90
                    extension == "m4v" -> 85
                    extension == "webm" -> 75
                    extension == "mkv" -> 70
                    extension == "ogv" -> 55
                    extension == "mpg" || extension == "mpeg" -> 45
                    else -> 0
                }
                if (score > 0) videos += Candidate(name, score, size)
            }

            val best = videos.sortedWith(compareByDescending<Candidate> { it.score }.thenByDescending { it.size })
                .firstOrNull() ?: error("Не найден поддерживаемый видеофайл")
            ArchivePlaybackSource(
                Uri.parse("https://archive.org/download/$identifier/${Uri.encode(best.name)}"),
                subtitles.distinctBy { it.uri.toString() }
            )
        } finally {
            connection.disconnect()
        }
    }
}
