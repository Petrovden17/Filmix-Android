package ru.filmix.app

import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
internal fun ArchivePlayerPage(identifier: String, title: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.ArrowBack,
                contentDescription = "Назад",
                tint = TextMain,
                modifier = Modifier.clickable { onBack() }.padding(6.dp)
            )
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(title, color = TextMain, fontSize = 16.sp, maxLines = 2)
                Text("Источник: Internet Archive", color = TextSub, fontSize = 11.sp)
            }
        }
        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(1f),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = true
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    loadUrl("https://archive.org/embed/$identifier")
                }
            },
            update = { view ->
                val expected = "https://archive.org/embed/$identifier"
                if (view.url != expected) view.loadUrl(expected)
            }
        )
        Text(
            "Аудиодорожки и субтитры доступны только если они есть у выбранного видео на стороне источника. Условия лицензии проверь на странице материала.",
            color = TextSub, fontSize = 10.sp, lineHeight = 14.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}
