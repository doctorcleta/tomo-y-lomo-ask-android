package cl.doctorfiestas.doctorjugotv

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

private const val STREAM_URL = "https://live.doctorfiestas.cl/hls/stream.m3u8"
private const val CHAT_URL = "https://live.doctorfiestas.cl/embed/chat/readwrite/"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DoctorJugoApp() }
    }
}

@Composable
fun DoctorJugoApp() {
    var tab by remember { mutableIntStateOf(0) }
    val bg = Color(0xFF121212)
    val surface = Color(0xFF181818)
    val green = Color(0xFF1DB954)

    Scaffold(
        containerColor = bg,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A0A0A))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("DOCTOR JUGO TV", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text("DoctorFiestas • 24/7 Broadcast", color = Color(0xFFB3B3B3), style = MaterialTheme.typography.labelSmall)
                }
                Surface(color = green.copy(alpha = 0.16f), shape = RoundedCornerShape(999.dp)) {
                    Text("● EN VIVO", color = green, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0A0A0A)) {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.LiveTv, null) }, label = { Text("En vivo") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.Radio, null) }, label = { Text("Canales") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.Chat, null) }, label = { Text("Chat") })
            }
        }
    ) { padding ->
        when (tab) {
            0 -> LiveTab(Modifier.padding(padding), surface, green)
            1 -> ChannelsTab(Modifier.padding(padding), surface, green) { tab = 0 }
            else -> ChatTab(Modifier.padding(padding), bg)
        }
    }
}

@Composable
private fun LiveTab(modifier: Modifier, surface: Color, green: Color) {
    val context = LocalContext.current
    var statusText by remember { mutableStateOf("Conectando señal HLS...") }

    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(STREAM_URL))
            prepare()
            playWhenReady = true
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    statusText = when (playbackState) {
                        Player.STATE_BUFFERING -> "Cargando buffer..."
                        Player.STATE_READY -> "Señal estable"
                        else -> "En espera"
                    }
                }
                override fun onPlayerError(error: PlaybackException) {
                    statusText = "Reintentando conexión..."
                    prepare()
                    play()
                }
            })
        }
    }

    DisposableEffect(Unit) { onDispose { player.release() } }

    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AndroidView(
            factory = { ctx -> PlayerView(ctx).apply { this.player = player; useController = true } },
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(18.dp)).background(Color.Black)
        )
        Surface(color = surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Radio Doctor Jugo TV", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(statusText, color = green, style = MaterialTheme.typography.bodyMedium)
                Text("Vinyl sets, curaduría en vivo y rotación continua desde ErsatzTV + Owncast.", color = Color(0xFFB3B3B3), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ChannelsTab(modifier: Modifier, surface: Color, green: Color, onPlay: () -> Unit) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Señales & Pitch", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        listOf(
            "Canal 01 • Main Vinyl Stream" to "House, Deep House & Nu-Disco 24/7",
            "Canal 02 • Afterhours Lounge" to "Sets extendidos y sesiones privadas"
        ).forEach { (title, sub) ->
            Surface(color = surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(sub, color = Color(0xFFB3B3B3), style = MaterialTheme.typography.bodySmall)
                    }
                    Button(onClick = onPlay, colors = ButtonDefaults.buttonColors(containerColor = green, contentColor = Color.Black)) {
                        Text("Ver", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun ChatTab(modifier: Modifier, bg: Color) {
    AndroidView(
        modifier = modifier.fillMaxSize().background(bg),
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                setBackgroundColor(android.graphics.Color.parseColor("#121212"))
                webViewClient = WebViewClient()
                loadUrl(CHAT_URL)
            }
        }
    )
}

@androidx.compose.ui.tooling.preview.Preview(
    showBackground = true,
    backgroundColor = 0xFF121212,
    widthDp = 412,
    heightDp = 915
)
@Composable
private fun DoctorJugoAppPreview() {
    DoctorJugoApp()
}
