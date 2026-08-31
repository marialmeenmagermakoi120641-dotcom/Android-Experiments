package com.thapcyber.experiment4

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.thapcyber.experiment4.ui.theme.Experiment4Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Experiment4Theme {
                MultimediaPlayer()
            }
        }
    }
}

@Composable
fun MultimediaPlayer() {

    val context = LocalContext.current

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Multimedia Player",
            modifier = Modifier.padding(bottom = 30.dp)
        )

        Button(
            onClick = {

                if (mediaPlayer == null) {

                    mediaPlayer = MediaPlayer.create(
                        context,
                        R.raw.experiment4_sample_audio
                    )


                    mediaPlayer?.setOnCompletionListener {
                        isPlaying = false
                    }

                    mediaPlayer?.start()
                    isPlaying = true

                } else if (isPlaying) {

                    mediaPlayer?.pause()
                    isPlaying = false

                } else {

                    mediaPlayer?.start()
                    isPlaying = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            Text(
                text = if (isPlaying) "Pause Audio" else "Play Audio"
            )
        }

        Button(
            onClick = {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
                isPlaying = false
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 30.dp)
        ) {
            Text("Stop Audio")
        }

        Text(
            text = "Video Player",
            modifier = Modifier.padding(bottom = 12.dp)
        )

        VideoPlayer()
    }
}

@Composable
fun VideoPlayer() {

    AndroidView(
        factory = { context ->

            VideoView(context).apply {

                val videoUri = Uri.parse(
                    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
                )

                setVideoURI(videoUri)

                val mediaController = MediaController(context)

                mediaController.setAnchorView(this)

                setMediaController(mediaController)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
    )
}