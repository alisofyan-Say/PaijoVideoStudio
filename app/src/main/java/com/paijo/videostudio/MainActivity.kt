package com.paijo.videostudio

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

private val Ink = Color(0xFF111827)
private val Panel = Color(0xFF1F2937)
private val Accent = Color(0xFF38BDF8)
private val Muted = Color(0xFF9CA3AF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PaijoStudioApp() }
    }
}

@Composable
fun PaijoStudioApp() {
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var projectName by remember { mutableStateOf("Proyek Baru") }
    var showEditor by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf("Edit") }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            showEditor = true
            try {
                // Keep access to the selected media after the picker closes.
                // Some document providers may not support persistable grants.
            } catch (_: Exception) { }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            background = Ink,
            surface = Panel,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            if (showEditor) {
                EditorScreen(
                    uri = selectedUri,
                    projectName = projectName,
                    onProjectNameChange = { projectName = it },
                    onAddMedia = { picker.launch(arrayOf("video/*")) },
                    onBack = { showEditor = false }
                )
            } else {
                HomeScreen(
                    onNewProject = { picker.launch(arrayOf("video/*")) },
                    onTab = { activeTab = it },
                    activeTab = activeTab
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    onNewProject: () -> Unit,
    onTab: (String) -> Unit,
    activeTab: String
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("PAIJO", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Video Studio", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                Text("Ruang kerja kreator video", color = Muted, fontSize = 13.sp)
            }
            Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
                Text("v0.1.0", modifier = Modifier.padding(12.dp), color = Accent, fontSize = 12.sp)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().height(150.dp).clickable { onNewProject() },
            color = Color(0xFF12334A),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("+", color = Accent, fontSize = 42.sp, fontWeight = FontWeight.Light)
                Text("Video Baru", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Pilih video untuk mulai mengedit", color = Muted, fontSize = 12.sp)
            }
        }

        Text("ALAT KERJA", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ToolTile("Potong", "Trim & split", Modifier.weight(1f))
            ToolTile("Audio", "Musik & suara", Modifier.weight(1f))
            ToolTile("Teks", "Judul & subtitle", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ToolTile("Efek", "Visual", Modifier.weight(1f))
            ToolTile("Animasi", "Keyframe", Modifier.weight(1f))
            ToolTile("Ekspor", "MP4", Modifier.weight(1f))
        }

        Text("Proyek", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Belum ada proyek tersimpan", color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text("Buat proyek baru dengan memilih video dari perangkat.", color = Muted, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(10.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf("Edit", "Template", "AI", "Pustaka", "Saya").forEach { tab ->
                Text(
                    tab,
                    color = if (activeTab == tab) Accent else Muted,
                    fontWeight = if (activeTab == tab) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.clickable { onTab(tab) }.padding(8.dp),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun ToolTile(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.height(82.dp), color = Panel, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.Center) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
fun EditorScreen(
    uri: Uri?,
    projectName: String,
    onProjectNameChange: (String) -> Unit,
    onAddMedia: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Accent, fontSize = 30.sp, modifier = Modifier.clickable { onBack() })
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(projectName, color = Color.White, fontWeight = FontWeight.Bold)
                Text("WORKSPACE · V0.1.0", color = Muted, fontSize = 10.sp)
            }
            Text("Ekspor", color = Accent, fontWeight = FontWeight.Bold)
        }

        Surface(color = Color.Black, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
            if (uri != null) VideoPreview(uri)
            else Box(contentAlignment = Alignment.Center) { Text("Pilih media untuk preview", color = Muted) }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAddMedia, modifier = Modifier.weight(1f)) { Text("+ Tambah video") }
            OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Potong") }
        }

        Text("TIMELINE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(5) { index ->
                Surface(
                    color = if (index == 0 && uri != null) Color(0xFF164E63) else Panel,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.width(92.dp).height(58.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (index == 0 && uri != null) "Klip 1" else "Slot ${index + 1}", color = Color.White, fontSize = 11.sp)
                    }
                }
            }
        }
        Text("Tahap awal: impor dan preview video. Fitur pemotongan serta ekspor akan ditambahkan pada tahap berikutnya.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun VideoPreview(uri: Uri) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = false
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = true
            }
        },
        update = { it.player = player },
        modifier = Modifier.fillMaxSize()
    )
}
