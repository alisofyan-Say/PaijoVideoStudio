package com.paijo.videostudio

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay
import java.io.File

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
    var showEditor by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf("Edit") }
    val context = androidx.compose.ui.platform.LocalContext.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) { }
            selectedUri = uri
            showEditor = true
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent, background = Ink, surface = Panel,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            if (showEditor) {
                EditorScreen(
                    uri = selectedUri,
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
fun HomeScreen(onNewProject: () -> Unit, onTab: (String) -> Unit, activeTab: String) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column {
            Text("PAIJO", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("Video Studio", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Text("Ruang kerja kreator video", color = Muted, fontSize = 13.sp)
        }
        Surface(
            Modifier.fillMaxWidth().height(150.dp).clickable { onNewProject() },
            color = Color(0xFF12334A), shape = RoundedCornerShape(22.dp)
        ) {
            Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("+", color = Accent, fontSize = 42.sp)
                Text("Video Baru", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Pilih video untuk mulai mengedit", color = Muted, fontSize = 12.sp)
            }
        }
        Text("FITUR EDITOR", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Surface(Modifier.fillMaxWidth(), color = Panel, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Potong video dan simpan sebagai MP4", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Pilih video untuk membuka editor pemotongan.", color = Muted, fontSize = 12.sp)
                Button(onClick = onNewProject, modifier = Modifier.fillMaxWidth()) { Text("Mulai Edit Video") }
            }
        }
        Text("Fitur berikutnya", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Penggabungan klip, musik, teks, efek, dan transisi akan dikembangkan setelah fitur potong stabil.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(10.dp),
            horizontalArrangement = Arrangement.SpaceAround) {
            listOf("Edit", "Template", "AI", "Pustaka", "Saya").forEach { tab ->
                Text(tab, color = if (activeTab == tab) Accent else Muted,
                    fontWeight = if (activeTab == tab) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.clickable { onTab(tab) }.padding(8.dp), fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun EditorScreen(uri: Uri?, onAddMedia: () -> Unit, onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            if (uri != null) {
                setMediaItem(MediaItem.fromUri(uri))
                prepare()
                playWhenReady = false
            }
        }
    }
    var durationMs by remember { mutableLongStateOf(0L) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var trimStartMs by remember { mutableLongStateOf(0L) }
    var trimEndMs by remember { mutableLongStateOf(0L) }
    var exportState by remember { mutableStateOf("Atur titik awal dan akhir, lalu ekspor.") }
    var exporting by remember { mutableStateOf(false) }

    DisposableEffect(player) { onDispose { player.release() } }
    LaunchedEffect(player) {
        while (true) {
            val d = player.duration
            if (d > 0 && d != androidx.media3.common.C.TIME_UNSET) {
                durationMs = d
                if (trimEndMs == 0L) trimEndMs = d
            }
            positionMs = player.currentPosition.coerceAtLeast(0L)
            delay(250)
        }
    }

    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Accent, fontSize = 30.sp, modifier = Modifier.clickable { onBack() })
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Editor Video", color = Color.White, fontWeight = FontWeight.Bold)
                Text("POTONG VIDEO · MP4", color = Muted, fontSize = 10.sp)
            }
        }
        Surface(color = Color.Black, shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)) {
            AndroidView(factory = { ctx -> PlayerView(ctx).apply { this.player = player; useController = true } },
                update = { it.player = player }, modifier = Modifier.fillMaxSize())
        }
        Text("POSISI: ${formatTime(positionMs)} / ${formatTime(durationMs)}", color = Muted, fontSize = 11.sp)
        Text("TITIK AWAL: ${formatTime(trimStartMs)}", color = Color.White, fontSize = 12.sp)
        Slider(
            value = trimStartMs.toFloat().coerceIn(0f, durationMs.coerceAtLeast(1L).toFloat()),
            onValueChange = { trimStartMs = it.toLong().coerceAtMost(trimEndMs - 500L) },
            valueRange = 0f..durationMs.coerceAtLeast(1L).toFloat(),
            enabled = durationMs > 0 && !exporting
        )
        Button(onClick = { trimStartMs = player.currentPosition.coerceAtLeast(0L).coerceAtMost(trimEndMs - 500L) },
            enabled = durationMs > 0 && !exporting, modifier = Modifier.fillMaxWidth()) {
            Text("Tandai posisi sekarang sebagai AWAL")
        }
        Text("TITIK AKHIR: ${formatTime(trimEndMs)}", color = Color.White, fontSize = 12.sp)
        Slider(
            value = trimEndMs.toFloat().coerceIn(0f, durationMs.coerceAtLeast(1L).toFloat()),
            onValueChange = { trimEndMs = it.toLong().coerceAtLeast(trimStartMs + 500L) },
            valueRange = 0f..durationMs.coerceAtLeast(1L).toFloat(),
            enabled = durationMs > 0 && !exporting
        )
        Button(onClick = { trimEndMs = player.currentPosition.coerceAtLeast(trimStartMs + 500L).coerceAtMost(durationMs) },
            enabled = durationMs > 0 && !exporting, modifier = Modifier.fillMaxWidth()) {
            Text("Tandai posisi sekarang sebagai AKHIR")
        }
        Button(
            onClick = { exportTrimmedVideo(context, uri, trimStartMs, trimEndMs,
                onStarted = { exporting = true; exportState = "Sedang memotong dan mengekspor video..." },
                onFinished = { path -> exporting = false; exportState = "Berhasil disimpan: $path"; Toast.makeText(context, "Video hasil edit tersimpan", Toast.LENGTH_LONG).show() },
                onFailed = { message -> exporting = false; exportState = "Ekspor gagal: $message" }
            ) },
            enabled = uri != null && durationMs > 0 && trimEndMs > trimStartMs && !exporting,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (exporting) "Memproses..." else "POTONG & SIMPAN MP4") }
        Text(exportState, color = if (exportState.startsWith("Berhasil")) Color(0xFF86EFAC) else Muted, fontSize = 11.sp)
        OutlinedButton(onClick = onAddMedia, modifier = Modifier.fillMaxWidth(), enabled = !exporting) {
            Text("Pilih video lain")
        }
    }
}

private fun exportTrimmedVideo(
    context: Context,
    uri: Uri?,
    startMs: Long,
    endMs: Long,
    onStarted: () -> Unit,
    onFinished: (String) -> Unit,
    onFailed: (String) -> Unit
) {
    if (uri == null || endMs <= startMs) {
        onFailed("Pilih video dan rentang potongan yang benar.")
        return
    }
    val outputDir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: context.filesDir
    val output = File(outputDir, "Paijo_Edit_${System.currentTimeMillis()}.mp4")
    val clipping = MediaItem.ClippingConfiguration.Builder()
        .setStartPositionMs(startMs)
        .setEndPositionMs(endMs)
        .build()
    val mediaItem = MediaItem.Builder().setUri(uri).setClippingConfiguration(clipping).build()
    val editedItem = EditedMediaItem.Builder(mediaItem).build()
    onStarted()
    try {
        val transformer = Transformer.Builder(context)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: androidx.media3.transformer.Composition, exportResult: ExportResult) {
                    onFinished(output.absolutePath)
                }
                override fun onError(
                    composition: androidx.media3.transformer.Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    onFailed(exportException.message ?: "Kesalahan saat memproses video.")
                }
            }).build()
        transformer.start(editedItem, output.absolutePath)
    } catch (e: Exception) {
        onFailed(e.message ?: "Tidak dapat memulai ekspor.")
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L)
    return "%02d:%02d".format(totalSeconds / 60L, totalSeconds % 60L)
}
