package ru.filmix.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF09090F)
private val Panel = Color(0xFF191923)
private val Purple = Color(0xFF873BFF)
private val Muted = Color(0xFF9B9BAA)
private val White = Color(0xFFF7F5FA)

private data class Film(
    val title: String, val year: String, val genre: String,
    val emoji: String, val description: String
)

private val films = listOf(
    Film("Интерстеллар", "2014", "Фантастика", "🚀", "Путешествие за пределы Земли в поисках нового дома для человечества."),
    Film("Дюна: Часть вторая", "2024", "Фантастика", "🏜️", "Продолжение истории Пола Атрейдеса на загадочной пустынной планете."),
    Film("Оппенгеймер", "2023", "Драма", "🔥", "История учёного и создания нового оружия."),
    Film("Барби", "2023", "Комедия", "🎀", "Необычное приключение в ярком мире."),
    Film("Начало", "2010", "Триллер", "🌀", "Команда специалистов проникает в мир сновидений."),
    Film("Гравитация", "2013", "Триллер", "🌌", "Борьба за выживание на орбите.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FilmixApp() }
    }
}

@Composable
private fun FilmixApp() {
    var tab by remember { mutableStateOf("Главная") }
    var selected by remember { mutableStateOf<Film?>(null) }
    var query by remember { mutableStateOf("") }
    var favorites by remember { mutableStateOf(setOf<String>()) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Purple,
        onBackground = White, onSurface = White
    )) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            when {
                selected != null -> FilmDetails(
                    film = selected!!,
                    favorite = selected!!.title in favorites,
                    onFavorite = {
                        favorites = if (selected!!.title in favorites) favorites - selected!!.title
                        else favorites + selected!!.title
                    },
                    onBack = { selected = null },
                    onPlay = { tab = "Плеер"; selected = null }
                )
                tab == "Плеер" -> PlayerScreen { tab = "Главная" }
                else -> Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f)) {
                        when (tab) {
                            "Главная" -> HomeScreen { selected = it }
                            "Каталог", "Поиск" -> CatalogScreen(query, { query = it }) { selected = it }
                            "Избранное" -> FavoritesScreen(films.filter { it.title in favorites }) { selected = it }
                            "Загрузки" -> SimpleScreen("Загрузки", "Здесь появятся сохранённые видео после подключения сервера.")
                            else -> ProfileScreen()
                        }
                    }
                    NavigationBar(containerColor = Color(0xFF101018)) {
                        listOf(
                            "Главная" to Icons.Default.Home,
                            "Каталог" to Icons.Default.GridView,
                            "Избранное" to Icons.Default.FavoriteBorder,
                            "Загрузки" to Icons.Default.Download,
                            "Профиль" to Icons.Default.Person
                        ).forEach { (name, icon) ->
                            NavigationBarItem(
                                selected = tab == name,
                                onClick = { tab = name; selected = null },
                                icon = { Icon(icon, contentDescription = name) },
                                label = { Text(name, fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Purple, selectedTextColor = Purple,
                                    indicatorColor = Color(0xFF25183A),
                                    unselectedIconColor = Muted, unselectedTextColor = Muted
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(title: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Icon(Icons.Default.Cast, contentDescription = "Трансляция", tint = White)
    }
}

@Composable
private fun HomeScreen(onFilm: (Film) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
        item { Header("Filmix") }
        item {
            Column(
                Modifier.padding(horizontal = 16.dp).fillMaxWidth()
                    .background(Panel, RoundedCornerShape(22.dp)).padding(18.dp)
            ) {
                Text("ПРЕМЬЕРА", color = Purple, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Дюна: Часть вторая", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Большая история начинается здесь", color = Muted)
                Spacer(Modifier.height(14.dp))
                Button(onClick = { onFilm(films[1]) }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Text(" Смотреть")
                }
            }
        }
        item { SectionTitle("Популярное") }
        item { FilmRow(films.take(4), onFilm) }
        item { SectionTitle("Новинки") }
        item { FilmRow(films.drop(2), onFilm) }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 18.dp, top = 22.dp, bottom = 10.dp))
}

@Composable
private fun FilmRow(items: List<Film>, onFilm: (Film) -> Unit) {
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(items) { film -> FilmCard(film, onFilm) }
    }
}

@Composable
private fun FilmCard(film: Film, onFilm: (Film) -> Unit) {
    Column(Modifier.width(126.dp).clickable { onFilm(film) }) {
        Box(
            Modifier.fillMaxWidth().height(166.dp).background(
                Brush.verticalGradient(listOf(Color(0xFF3B285B), Color(0xFF171722))),
                RoundedCornerShape(14.dp)
            ),
            contentAlignment = Alignment.Center
        ) {
            Text(film.emoji, fontSize = 48.sp)
            Text("HD", color = White, fontSize = 10.sp,
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                    .background(Purple, RoundedCornerShape(5.dp)).padding(horizontal = 6.dp, vertical = 3.dp))
        }
        Text(film.title, color = White, fontWeight = FontWeight.SemiBold, maxLines = 2,
            modifier = Modifier.padding(top = 7.dp))
        Text("${film.year} · ${film.genre}", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun CatalogScreen(query: String, onQuery: (String) -> Unit, onFilm: (Film) -> Unit) {
    val filtered = films.filter {
        it.title.contains(query, ignoreCase = true) || it.genre.contains(query, ignoreCase = true)
    }
    Column {
        Header("Каталог")
        OutlinedTextField(
            value = query, onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text("Поиск фильмов и сериалов…", color = Muted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Purple, unfocusedBorderColor = Panel
            )
        )
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered) { film ->
                Row(
                    Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp))
                        .clickable { onFilm(film) }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(film.emoji, fontSize = 34.sp)
                    Column(Modifier.padding(start = 14.dp).weight(1f)) {
                        Text(film.title, color = White, fontWeight = FontWeight.Bold)
                        Text("${film.year} · ${film.genre}", color = Muted, fontSize = 12.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Muted)
                }
            }
        }
    }
}

@Composable
private fun FilmDetails(
    film: Film, favorite: Boolean, onFavorite: () -> Unit,
    onBack: () -> Unit, onPlay: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("‹  Назад", color = Muted, modifier = Modifier.clickable { onBack() }.padding(bottom = 20.dp))
        Box(Modifier.fillMaxWidth().height(220.dp).background(Panel, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center) { Text(film.emoji, fontSize = 82.sp) }
        Spacer(Modifier.height(18.dp))
        Text(film.title, color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("${film.year} · ${film.genre} · 16+", color = Muted)
        Spacer(Modifier.height(18.dp))
        Button(onClick = onPlay, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Icon(Icons.Default.PlayArrow, contentDescription = null); Text("  Смотреть")
        }
        OutlinedButton(onClick = onFavorite, modifier = Modifier.fillMaxWidth()) {
            Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null)
            Text(if (favorite) "  В избранном" else "  В избранное")
        }
        Text("О фильме", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 22.dp, bottom = 8.dp))
        Text(film.description, color = Muted, fontSize = 15.sp)
    }
}

@Composable
private fun FavoritesScreen(items: List<Film>, onFilm: (Film) -> Unit) {
    Column {
        Header("Избранное")
        if (items.isEmpty()) Text("Здесь появятся сохранённые фильмы.", color = Muted,
            modifier = Modifier.padding(20.dp))
        else FilmRow(items, onFilm)
    }
}

@Composable
private fun SimpleScreen(title: String, message: String) {
    Column {
        Header(title)
        Text(message, color = Muted, modifier = Modifier.padding(20.dp))
    }
}

@Composable
private fun ProfileScreen() {
    Column {
        Header("Профиль")
        Text("👤   Гость", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(20.dp))
        listOf("Войти или зарегистрироваться", "Настройки приложения", "Качество видео",
            "Язык озвучки", "Субтитры", "Уведомления", "О приложении").forEach { label ->
            Row(Modifier.fillMaxWidth().clickable { }.padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, color = White)
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Muted)
            }
            HorizontalDivider(color = Panel)
        }
    }
}

@Composable
private fun PlayerScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text("‹  Назад", color = Muted, modifier = Modifier.align(Alignment.Start).clickable { onBack() })
        Spacer(Modifier.height(70.dp))
        Text("▶", color = Purple, fontSize = 64.sp)
        Text("Демонстрационный плеер", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Реальный видеопоток подключим на следующем этапе.",
            color = Muted, modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.height(25.dp))
        Text("Качество: 1080p   ·   Субтитры: выкл.", color = Muted)
    }
}
