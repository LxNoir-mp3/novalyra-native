package com.novalyra.music

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

private data class Track(val title: String, val uri: Uri)

class MainActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFD8C18A),
                    background = Color(0xFF090B12),
                    surface = Color(0xFF151925)
                )
            ) {
                NovalyraApp(player)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        player.pause()
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}

@Composable
private fun NovalyraApp(player: ExoPlayer) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val tracks = remember { mutableStateListOf<Track>() }
    var currentIndex by remember { mutableIntStateOf(-1) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentTitle by remember { mutableStateOf("Belum ada lagu") }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                currentTitle = mediaItem?.mediaMetadata?.title?.toString() ?: "Belum ada lagu"
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val name = runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val column = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && column >= 0) cursor.getString(column) else null
                }
            }.getOrNull() ?: "Audio ${tracks.size + 1}"
            tracks.add(Track(name.substringBeforeLast('.'), uri))
        }
    }

    fun playTrack(index: Int) {
        if (index !in tracks.indices) return
        currentIndex = index
        val mediaItems = tracks.map {
            MediaItem.Builder()
                .setUri(it.uri)
                .setMediaMetadata(
                    androidx.media3.common.MediaMetadata.Builder().setTitle(it.title).build()
                )
                .build()
        }
        player.setMediaItems(mediaItems, index, 0L)
        player.prepare()
        player.play()
        currentTitle = tracks[index].title
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF090B12)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Text("NOVALYRA", color = Color(0xFFD8C18A), fontSize = 13.sp, letterSpacing = 4.sp)
            Spacer(Modifier.height(8.dp))
            Text("Musikmu, dalam kaca.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(22.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("PUSTAKA MUSIK", color = Color.LightGray, fontSize = 11.sp, letterSpacing = 2.sp)
                    Text("${tracks.size} lagu di perangkat", color = Color.White, fontSize = 15.sp)
                }
                FilledTonalButton(onClick = { picker.launch(arrayOf("audio/*")) }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Impor lagu")
                }
            }

            Spacer(Modifier.height(18.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF171D2A)),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("SEDANG DIPUTAR", color = Color(0xFFD8C18A), fontSize = 10.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(currentTitle, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (tracks.isNotEmpty()) {
                                val next = if (currentIndex <= 0) tracks.lastIndex else currentIndex - 1
                                playTrack(next)
                            }
                        }) { Icon(Icons.Default.SkipPrevious, contentDescription = "Sebelumnya", tint = Color.White) }

                        FilledIconButton(
                            onClick = {
                                if (player.isPlaying) player.pause()
                                else if (player.mediaItemCount > 0) player.play()
                                else if (tracks.isNotEmpty()) playTrack(0)
                            },
                            modifier = Modifier.size(58.dp)
                        ) {
                            Icon(
                                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Jeda" else "Putar"
                            )
                        }

                        IconButton(onClick = {
                            if (tracks.isNotEmpty()) {
                                val next = if (currentIndex >= tracks.lastIndex) 0 else currentIndex + 1
                                playTrack(next)
                            }
                        }) { Icon(Icons.Default.SkipNext, contentDescription = "Berikutnya", tint = Color.White) }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Text("SEMUA LAGU", color = Color(0xFFD8C18A), fontSize = 11.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))

            if (tracks.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        "Belum ada lagu.\nImpor file audio dari perangkatmu untuk mulai mendengarkan.",
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(tracks) { index, track ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF151925), RoundedCornerShape(14.dp))
                                .clickable { playTrack(index) }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (index == currentIndex) "♫" else "♪",
                                color = Color(0xFFD8C18A),
                                fontSize = 20.sp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                track.title,
                                color = Color.White,
                                modifier = Modifier.weight(1f),
                                maxLines = 1
                            )
                            if (index == currentIndex) {
                                Text("DIPUTAR", color = Color(0xFFD8C18A), fontSize = 9.sp)
                            }
                        }
                    }
                }
            }

            Text(
                "NOVALYRA • Pemutar lokal tanpa iklan",
                color = Color(0xFF777E8D),
                fontSize = 10.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp)
            )
        }
    }
}
