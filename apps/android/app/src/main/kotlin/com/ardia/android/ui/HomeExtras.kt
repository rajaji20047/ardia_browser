package com.ardia.android.ui

import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ardia.android.browse.Browser
import com.ardia.mobile.TabOrigin
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

data class HomeShortcut(val name: String, val url: String, val color: Long)

private val defaultShortcuts = listOf(
    HomeShortcut("YouTube", "https://www.youtube.com", 0xFFFF0000),
    HomeShortcut("Google", "https://www.google.com", 0xFF4285F4),
    HomeShortcut("GitHub", "https://github.com", 0xFF24292E),
    HomeShortcut("Wikipedia", "https://www.wikipedia.org", 0xFF636466),
)

@Composable
fun HomeClock(ink: Color) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = Date()
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
            style = MaterialTheme.typography.displayMedium,
            color = ink,
        )
        Text(
            SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now),
            style = MaterialTheme.typography.bodyMedium,
            color = ink.copy(alpha = 0.75f),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeShortcuts(browser: Browser, ink: Color) {
    val context = LocalContext.current
    var shortcuts by remember { mutableStateOf(loadShortcuts(context)) }
    fun save(next: List<HomeShortcut>) {
        shortcuts = next
        saveShortcuts(context, next)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(horizontal = 24.dp)) {
        shortcuts.take(8).forEach { shortcut ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(64.dp)
                    .combinedClickable(
                        onClick = { browser.openTab(shortcut.url, TabOrigin.LINK, false) },
                        onLongClick = { save(shortcuts - shortcut) },
                    )
                    .padding(vertical = 6.dp),
            ) {
                Box(
                    Modifier.size(48.dp).clip(CircleShape).background(Color(shortcut.color)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(shortcut.name.take(1), color = Color.White, style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    shortcut.name,
                    color = ink,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (shortcuts.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(64.dp).combinedClickable(onClick = { save(defaultShortcuts) }).padding(vertical = 6.dp),
            ) {
                Box(
                    Modifier.size(48.dp).clip(CircleShape).background(ink.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("+", color = ink, style = MaterialTheme.typography.titleLarge)
                }
                Text("Defaults", color = ink, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

private fun loadShortcuts(context: Context): List<HomeShortcut> {
    val raw = context.getSharedPreferences("ardia-home", Context.MODE_PRIVATE).getString("shortcuts", null)
        ?: return defaultShortcuts
    return runCatching {
        val array = JSONArray(raw)
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            HomeShortcut(item.getString("name"), item.getString("url"), item.getLong("color"))
        }.filter { it.name.isNotBlank() && it.url.startsWith("http") }
    }.getOrDefault(defaultShortcuts)
}

private fun saveShortcuts(context: Context, shortcuts: List<HomeShortcut>) {
    val array = JSONArray()
    shortcuts.forEach { shortcut ->
        array.put(JSONObject().put("name", shortcut.name).put("url", shortcut.url).put("color", shortcut.color))
    }
    context.getSharedPreferences("ardia-home", Context.MODE_PRIVATE).edit().putString("shortcuts", array.toString()).apply()
}
