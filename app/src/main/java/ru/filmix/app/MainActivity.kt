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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF080810)
private val CardBg = Color(0xFF151522)
private val Accent = Color(0xFFD7B66D)
private val TextMain = Color(0xFFF7F4FC)
private val TextSub = Color(0xFFA6A1B3)

private data class Movie(val title: String, val year: String, val genre: String, val rating: String, val symbol: String, val colors: List<Color>, val info: String)

private val movies = listOf(
    Movie("Интерстеллар", "2014", "Фантастика", "8.7", "🚀", listOf(Color(0xFF28547A), Color(0xFF101322)), "Путешествие за пределы Земли в поисках нового дома для человечества."),
    Movie("Дюна: Часть вторая", "2024", "Фантастика", "8.5", "🏜️", listOf(Color(0xFFB36A37), Color(0xFF261A25)), "Пол Атрейдес объединяется с фременами и идёт навстречу судьбе."),
    Movie("Оппенгеймер", "2023", "Драма", "8.3", "🔥", listOf(Color(0xFF9A4B27), Color(0xFF21131A)), "История учёного, чьё открытие изменило мир."),
    Movie("Начало", "2010", "Триллер", "8.8", "🌀", listOf(Color(0xFF3C5876), Color(0xFF121727)), "Команда специалистов проникает в мир сновидений."),
    Movie("Аватар: Путь воды", "2022", "Фантастика", "7.8", "🌊", listOf(Color(0xFF147FA4), Color(0xFF10213B)), "Новое приключение на далёкой планете Пандора."),
    Movie("Джокер", "2019", "Драма", "8.4", "🎭", listOf(Color(0xFF8A5120), Color(0xFF201222)), "История человека, оказавшегося на границе общества."),
    Movie("Гарри Поттер", "2001", "Фэнтези", "8.0", "🪄", listOf(Color(0xFF174E70), Color(0xFF111A32)), "Юный волшебник открывает для себя мир магии."),
    Movie("Тёмный рыцарь", "2008", "Боевик", "9.0", "🦇", listOf(Color(0xFF39475C), Color(0xFF10131B)), "Готэм сталкивается с угрозой, меняющей город навсегда.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 8, 16)
        window.navigationBarColor = android.graphics.Color.rgb(8, 8, 16)
        setContent { FilmixRoot() }
    }
}

@Composable
private fun FilmixRoot() {
    var tab by remember { mutableStateOf("Главная") }
    var selected by remember { mutableStateOf<Movie?>(null) }
    var query by remember { mutableStateOf("") }
    var favorites by remember { mutableStateOf(setOf<String>()) }

    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Bg, surface = CardBg)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            when {
                selected != null -> MovieDetails(selected!!, selected!!.title in favorites,
                    onBack = { selected = null },
                    onFavorite = { favorites = if (selected!!.title in favorites) favorites - selected!!.title else favorites + selected!!.title },
                    onPlay = { tab = "Плеер"; selected = null })
                tab == "Плеер" -> PlayerPage { tab = "Главная" }
                else -> Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f)) {
                        when (tab) {
                            "Главная" -> HomePage(
                                onMovie = { selected = it },
                                onCatalog = { tab = "Каталог" },
                                onSearch = { tab = "Каталог" },
                                onProfile = { tab = "Профиль" }
                            )
                            "Каталог" -> CatalogPage(query, { query = it }) { selected = it }
                            "Избранное" -> FavoritesPage(movies.filter { it.title in favorites }) { selected = it }
                            "Загрузки" -> EmptyPage("Загрузки", "Здесь появятся фильмы, сохранённые для просмотра офлайн.", Icons.Default.Download)
                            else -> ProfilePage()
                        }
                    }
                    BottomBar(tab) { tab = it; selected = null }
                }
            }
        }
    }
}

@Composable
private fun HomePage(onMovie: (Movie) -> Unit, onCatalog: () -> Unit, onSearch: () -> Unit, onProfile: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 17.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("FILM", color = TextMain, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                        Text(" HOUSE", color = Accent, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    }
                    Text("YOUR CINEMA. YOUR WORLD.", color = TextSub, fontSize = 9.sp, letterSpacing = 2.sp)
                }
                RoundButton(Icons.Default.Search, "Поиск", onSearch)
                Spacer(Modifier.width(10.dp))
                RoundButton(Icons.Default.NotificationsNone, "Уведомления") {}
                Spacer(Modifier.width(10.dp))
                RoundButton(Icons.Default.PersonOutline, "Профиль", onProfile)
            }
        }
        item { FeaturedBanner { onMovie(movies[0]) } }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 17.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                QuickTile("Фильмы", Icons.Default.Movie, Modifier.weight(1f), onCatalog)
                QuickTile("Сериалы", Icons.Default.LiveTv, Modifier.weight(1f), onCatalog)
                QuickTile("ТВ", Icons.Default.Tv, Modifier.weight(1f), onCatalog)
                QuickTile("Подборки", Icons.Default.AutoAwesome, Modifier.weight(1f), onCatalog)
            }
        }
        item { SectionHeading("Выбор редакции", "Смотреть все", onCatalog) }
        item { MovieRail(movies.take(4), onMovie) }
        item { SectionHeading("Популярное сейчас", "Весь каталог", onCatalog) }
        item { MovieRail(movies.drop(4), onMovie) }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp).clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF332819), Color(0xFF171512)))).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Accent, modifier = Modifier.size(30.dp))
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Не знаешь, что посмотреть?", color = TextMain, fontWeight = FontWeight.Bold)
                    Text("Подбери кино под настроение", color = TextSub, fontSize = 12.sp)
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSub)
            }
        }
    }
}

@Composable
private fun RoundButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Box(Modifier.size(42.dp).clip(CircleShape).background(CardBg).clickable { onClick() }, contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = TextMain, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun FeaturedBanner(onPlay: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(250.dp).clip(RoundedCornerShape(25.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF30271A), Color(0xFF6D5430), Color(0xFFB88C4B), Color(0xFF171512))))) {
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xEE080711), Color(0x99201035), Color.Transparent))))
        Box(Modifier.align(Alignment.CenterEnd).padding(end = 15.dp).size(174.dp).clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFFFFC16C), Color(0xFFB43C9E), Color.Transparent))))
        Text("✦", color = Color(0xFFFFD18B), fontSize = 94.sp, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 48.dp))
        Column(Modifier.align(Alignment.CenterStart).padding(start = 22.dp, end = 118.dp)) {
            Text("FILM HOUSE • CINEMA", color = Color.White, fontSize = 9.sp, letterSpacing = 1.5.sp,
                modifier = Modifier.clip(RoundedCornerShape(30.dp)).background(Accent.copy(alpha = 0.8f)).padding(horizontal = 11.dp, vertical = 6.dp))
            Spacer(Modifier.height(13.dp))
            Text("За гранью\nреальности", color = Color.White, fontSize = 29.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(8.dp))
            Text("Кино без границ\nи без рекламы", color = Color(0xFFE7DFF1), fontSize = 12.sp, lineHeight = 17.sp)
            Spacer(Modifier.height(15.dp))
            Button(onClick = onPlay, colors = ButtonDefaults.buttonColors(containerColor = Accent), shape = RoundedCornerShape(30.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(5.dp))
                Text("Смотреть", fontWeight = FontWeight.Bold)
            }
        }
        Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(4) { i -> Box(Modifier.width(if (i == 0) 22.dp else 7.dp).height(6.dp).clip(CircleShape).background(if (i == 0) Accent else Color.White.copy(alpha = 0.4f))) }
        }
    }
}

@Composable
private fun QuickTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.height(82.dp).clip(RoundedCornerShape(17.dp)).background(CardBg).clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(icon, contentDescription = title, tint = Accent, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(7.dp))
        Text(title, color = TextMain, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 19.dp, end = 18.dp, top = 14.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(24.dp).clip(CircleShape).background(Accent))
        Text(title, color = TextMain, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(start = 10.dp))
        Text(action, color = TextSub, fontSize = 11.sp, modifier = Modifier.clickable { onClick() })
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSub, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun MovieRail(list: List<Movie>, onMovie: (Movie) -> Unit) {
    LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(list) { movie -> MoviePoster(movie, onMovie) }
    }
}

@Composable
private fun MoviePoster(movie: Movie, onMovie: (Movie) -> Unit) {
    Column(Modifier.width(137.dp).clickable { onMovie(movie) }) {
        Box(Modifier.fillMaxWidth().height(184.dp).clip(RoundedCornerShape(15.dp)).background(Brush.verticalGradient(movie.colors))) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD080810)))))
            Text(movie.symbol, fontSize = 58.sp, modifier = Modifier.align(Alignment.Center))
            Text("HD", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xAA171421)).padding(horizontal = 6.dp, vertical = 4.dp))
            Column(Modifier.align(Alignment.BottomStart).padding(9.dp)) {
                Text(movie.title, color = Color.White, fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("★ " + movie.rating, color = Color(0xFFFFC94A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text(movie.year, color = Color(0xFFD0CAD8), fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun BottomBar(current: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color(0xFF101019)).padding(horizontal = 5.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        NavItem("Главная", Icons.Default.Home, current == "Главная") { onSelect("Главная") }
        NavItem("Каталог", Icons.Default.GridView, current == "Каталог") { onSelect("Каталог") }
        Box(Modifier.size(49.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFFE4C17A), Color(0xFF98713B))))
            .clickable { onSelect("Плеер") }, contentAlignment = Alignment.Center) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Плеер", tint = Color.White, modifier = Modifier.size(29.dp))
        }
        NavItem("Загрузки", Icons.Default.Download, current == "Загрузки") { onSelect("Загрузки") }
        NavItem("Избранное", Icons.Default.FavoriteBorder, current == "Избранное") { onSelect("Избранное") }
    }
}

@Composable
private fun NavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, active: Boolean, onClick: () -> Unit) {
    Column(Modifier.width(67.dp).clip(RoundedCornerShape(12.dp)).clickable { onClick() }.padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = if (active) Accent else TextSub, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, color = if (active) Accent else TextSub, fontSize = 9.sp, maxLines = 1)
    }
}

@Composable
private fun CatalogPage(query: String, onQuery: (String) -> Unit, onMovie: (Movie) -> Unit) {
    val filtered = movies.filter { it.title.contains(query, true) || it.genre.contains(query, true) }
    Column(Modifier.fillMaxSize()) {
        Text("Каталог", color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp))
        OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text("Название фильма или жанр…", color = TextSub) }, leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent, unfocusedBorderColor = CardBg))
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered) { movie ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(CardBg).clickable { onMovie(movie) }.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(58.dp).clip(RoundedCornerShape(11.dp)).background(Brush.verticalGradient(movie.colors)), contentAlignment = Alignment.Center) { Text(movie.symbol, fontSize = 27.sp) }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(movie.title, color = TextMain, fontWeight = FontWeight.Bold)
                        Text(movie.year + " · " + movie.genre + " · ★ " + movie.rating, color = TextSub, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSub)
                }
            }
        }
    }
}

@Composable
private fun MovieDetails(movie: Movie, favorite: Boolean, onBack: () -> Unit, onFavorite: () -> Unit, onPlay: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("‹  Назад", color = TextSub, modifier = Modifier.clickable { onBack() }.padding(bottom = 17.dp))
        Box(Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(22.dp)).background(Brush.verticalGradient(movie.colors)), contentAlignment = Alignment.Center) {
            Text(movie.symbol, fontSize = 88.sp)
        }
        Spacer(Modifier.height(18.dp))
        Text(movie.title, color = TextMain, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        Text(movie.year + " · " + movie.genre + " · ★ " + movie.rating + " · HD", color = TextSub)
        Spacer(Modifier.height(18.dp))
        Button(onClick = onPlay, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Accent), shape = RoundedCornerShape(15.dp)) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Text("  Смотреть")
        }
        OutlinedButton(onClick = onFavorite, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp)) {
            Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null)
            Text(if (favorite) "  В избранном" else "  В избранное")
        }
        Text("О фильме", color = TextMain, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 18.dp, bottom = 7.dp))
        Text(movie.info, color = TextSub, fontSize = 14.sp, lineHeight = 21.sp)
    }
}

@Composable
private fun FavoritesPage(list: List<Movie>, onMovie: (Movie) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Text("Избранное", color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(20.dp))
        if (list.isEmpty()) Text("Добавляй фильмы в избранное, чтобы не потерять их.", color = TextSub, modifier = Modifier.padding(20.dp))
        else LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list) { movie ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(CardBg).clickable { onMovie(movie) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(62.dp).clip(RoundedCornerShape(11.dp)).background(Brush.verticalGradient(movie.colors)), contentAlignment = Alignment.Center) { Text(movie.symbol, fontSize = 29.sp) }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(movie.title, color = TextMain, fontWeight = FontWeight.Bold)
                        Text(movie.year + " · " + movie.genre, color = TextSub, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPage(title: String, message: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(icon, contentDescription = null, tint = Accent, modifier = Modifier.size(52.dp))
        Spacer(Modifier.height(14.dp))
        Text(title, color = TextMain, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(message, color = TextSub, modifier = Modifier.padding(22.dp))
    }
}

@Composable
private fun ProfilePage() {
    Column(Modifier.fillMaxSize()) {
        Text("Профиль", color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(20.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 17.dp).clip(RoundedCornerShape(19.dp)).background(CardBg).padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(Color(0xFF3A3020)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Accent, modifier = Modifier.size(30.dp))
            }
            Column(Modifier.padding(start = 13.dp)) {
                Text("Гость", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Твоя личная киноколлекция", color = TextSub, fontSize = 11.sp)
            }
        }
        listOf("Настройки приложения", "Качество видео", "Язык озвучки", "Субтитры", "Уведомления", "О приложении").forEach { label ->
            Row(Modifier.fillMaxWidth().clickable { }.padding(horizontal = 22.dp, vertical = 17.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, color = TextMain)
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSub)
            }
            HorizontalDivider(color = CardBg)
        }
    }
}

@Composable
private fun PlayerPage(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("‹  Назад", color = TextSub, modifier = Modifier.align(Alignment.Start).clickable { onBack() })
        Spacer(Modifier.height(50.dp))
        Box(Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFF25123F), Color(0xFF10101A)))), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.PlayCircle, contentDescription = null, tint = Accent, modifier = Modifier.size(76.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("FILM HOUSE", color = TextMain, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Для воспроизведения подключи легальный источник видео.", color = TextSub, modifier = Modifier.padding(top = 9.dp))
    }
}
