package ru.filmix.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private data class ArchiveFilm(val identifier: String, val title: String, val year: String)

private object InternetArchiveCatalog {
    suspend fun search(term: String): List<ArchiveFilm> = withContext(Dispatchers.IO) {
        val safeTerm = term.trim().take(80).replace("\"", "").replace(":", " ")
        val licenseFilter = "(licenseurl:http*publicdomain* OR licenseurl:http*by/3.0* OR licenseurl:http*by/4.0* OR licenseurl:http*by-sa/3.0* OR licenseurl:http*by-sa/4.0*)"
        val query = if (safeTerm.isBlank()) "mediatype:movies AND $licenseFilter"
            else "mediatype:movies AND $licenseFilter AND title:\"$safeTerm\""
        val fields = listOf("identifier", "title", "year", "licenseurl")
            .joinToString("&") { "fl[]=" + URLEncoder.encode(it, "UTF-8") }
        val url = URL("https://archive.org/advancedsearch.php?q=" + URLEncoder.encode(query, "UTF-8") +
            "&" + fields + "&rows=150&page=1&output=json&sort[]=downloads+desc")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 15000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "FILM-HOUSE-Android/1.0")
        }
        try {
            val text = connection.inputStream.bufferedReader().use { it.readText() }
            val docs = JSONObject(text).optJSONObject("response")?.optJSONArray("docs") ?: return@withContext emptyList()
            buildList {
                for (i in 0 until docs.length()) {
                    val item = docs.optJSONObject(i) ?: continue
                    val license = item.optString("licenseurl", "").lowercase()
                    val allowed = license.contains("creativecommons.org/publicdomain") ||
                        license.contains("creativecommons.org/licenses/by/3.0") ||
                        license.contains("creativecommons.org/licenses/by/4.0") ||
                        license.contains("creativecommons.org/licenses/by-sa/3.0") ||
                        license.contains("creativecommons.org/licenses/by-sa/4.0")
                    if (!allowed) continue
                    val id = item.optString("identifier", "")
                    val title = item.optString("title", "").trim()
                    if (id.isBlank() || title.isBlank()) continue
                    add(ArchiveFilm(id, title, item.optString("year", "")))
                }
            }
        } finally {
            connection.disconnect()
        }
    }
}

@Composable
internal fun ArchiveCatalogPage(query: String, onQuery: (String) -> Unit) {
    var films by remember { mutableStateOf<List<ArchiveFilm>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(query) {
        loading = true
        error = false
        try {
            films = InternetArchiveCatalog.search(query)
        } catch (_: Exception) {
            error = true
            films = emptyList()
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize()) {
        Text("Открытый каталог", color = TextMain, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp))
        OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text("Поиск по названию…", color = TextSub) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }, singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent, unfocusedBorderColor = CardBg))
        Text("Фильмы из Internet Archive с указанной лицензией Creative Commons или Public Domain.",
            color = TextSub, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))
        when {
            loading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Accent)
            }
            error -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("Не удалось загрузить каталог. Проверь интернет и попробуй ещё раз.", color = TextSub,
                    modifier = Modifier.padding(24.dp))
            }
            films.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("Подходящих фильмов пока не найдено. Попробуй другой запрос.", color = TextSub,
                    modifier = Modifier.padding(24.dp))
            }
            else -> LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(films, key = { it.identifier }) { film ->
                    Row(Modifier.fillMaxWidth().background(CardBg, RoundedCornerShape(14.dp)).clickable {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://archive.org/details/\${film.identifier}")))
                    }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(film.title, color = TextMain, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(listOf(film.year.takeIf { it.isNotBlank() }, "Лицензия указана источником")
                                .filterNotNull().joinToString(" · "), color = TextSub, fontSize = 11.sp,
                                modifier = Modifier.padding(top = 4.dp))
                        }
                        Icon(Icons.Default.OpenInNew, contentDescription = "Открыть источник", tint = Accent, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
        Text("Важно: лицензия указывается загрузившим материал пользователем. Перед повторным использованием проверь условия на странице фильма. Воспроизведение открывается на сайте источника.",
            color = TextSub, fontSize = 10.sp, lineHeight = 14.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp))
    }
}
