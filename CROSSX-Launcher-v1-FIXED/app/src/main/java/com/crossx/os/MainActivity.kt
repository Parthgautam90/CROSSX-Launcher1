package com.crossx.os

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Night = Color(0xFF080A0D)
private val Panel = Color(0xFF171D24)
private val Accent = Color(0xFFB7F34A)
private val Muted = Color(0xFF89929D)

private data class LaunchApp(val title: String, val packageName: String, val icon: Drawable)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CrossXHome(this) }
    }

    fun installedApps(): List<LaunchApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull { info ->
                val title = info.loadLabel(packageManager)?.toString() ?: return@mapNotNull null
                LaunchApp(title, info.activityInfo.packageName, info.loadIcon(packageManager))
            }
            .distinctBy { it.packageName }
            .sortedBy { it.title.lowercase(Locale.getDefault()) }
    }

    fun openApp(packageName: String) {
        packageManager.getLaunchIntentForPackage(packageName)?.let(::startActivity)
    }
}

@Composable
private fun AppIcon(app: LaunchApp, onClick: () -> Unit) {
    val bitmap = remember(app.icon) { app.icon.toBitmap(96, 96, Bitmap.Config.ARGB_8888).asImageBitmap() }
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(5.dp)) {
        Image(bitmap = bitmap, contentDescription = app.title, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(7.dp))
        Text(app.title, color = Color.White, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun CrossXHome(activity: MainActivity) {
    var drawer by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var apps by remember { mutableStateOf(activity.installedApps()) }
    var now by remember { mutableStateOf(Date()) }

    LaunchedEffect(Unit) {
        while (true) { now = Date(); delay(1000) }
    }

    val time = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(now) }
    val date = remember(now) { SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now) }
    val shown = apps.filter { it.title.contains(query, ignoreCase = true) }

    MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Accent)) {
        Box(
            Modifier.fillMaxSize().background(Night)
                .pointerInput(drawer) {
                    detectVerticalDragGestures { _, drag ->
                        if (drag < -8f) drawer = true
                        if (drag > 8f) drawer = false
                    }
                }
                .padding(horizontal = 24.dp, vertical = 22.dp)
        ) {
            if (!drawer) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("CROSS", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                        Text("X", color = Accent, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    }
                    Column {
                        Text(time, color = Color.White, fontSize = 68.sp, fontWeight = FontWeight.Light, letterSpacing = (-3).sp)
                        Text(date.uppercase(), color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
                        Spacer(Modifier.height(26.dp))
                        Text("BUILT BEYOND LIMITS.", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            apps.take(4).forEach { app -> AppIcon(app) { activity.openApp(app.packageName) } }
                        }
                        Spacer(Modifier.height(24.dp))
                        Box(Modifier.fillMaxWidth().height(5.dp).background(Panel, CircleShape), contentAlignment = Alignment.Center) {
                            Box(Modifier.width(42.dp).height(4.dp).background(Accent, CircleShape))
                        }
                        Spacer(Modifier.height(7.dp))
                        Text("SWIPE UP  •  ALL APPS", modifier = Modifier.align(Alignment.CenterHorizontally)
                            .clickable { drawer = true }, color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
                    }
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ALL APPS", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("CROSSX", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(18.dp))
                    OutlinedTextField(
                        value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search apps", color = Muted) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Accent) },
                        singleLine = true, shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Accent, unfocusedBorderColor = Panel,
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = Accent
                        )
                    )
                    Spacer(Modifier.height(16.dp))
                    LazyVerticalGrid(columns = GridCells.Fixed(4), contentPadding = PaddingValues(bottom = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        items(shown, key = { it.packageName }) { app -> AppIcon(app) { activity.openApp(app.packageName) } }
                    }
                    Text("BACK TO HOME", color = Accent, fontSize = 10.sp, letterSpacing = 2.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally).clickable { drawer = false }.padding(12.dp))
                }
            }
        }
    }
}
