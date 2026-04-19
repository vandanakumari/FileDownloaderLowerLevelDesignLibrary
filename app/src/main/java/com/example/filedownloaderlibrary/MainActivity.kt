package com.example.filedownloaderlibrary

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.vandana.filedownloaderlibrary.Constants
import com.vandana.filedownloaderlibrary.DefaultConfig
import com.vandana.filedownloaderlibrary.Downloader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import com.example.filedownloaderlibrary.ui.theme.FileDownloaderLibraryTheme
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.dp


class MainActivity : ComponentActivity() {

    val downloadConfig = DefaultConfig(
        connectTimeOut = Constants.DEFAULT_CONNECT_TIMEOUT,
        readTimeOut = Constants.DEFAULT_READ_TIMEOUT
    )

    val downloader = Downloader.create(downloadConfig)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FileDownloaderLibraryTheme {
                var progress by remember { mutableFloatStateOf(0f) }
                var downloadState by remember { mutableStateOf("") }
                var progressValue by remember { mutableStateOf("") }
                Scaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = progressValue,
                                color = Color.Black,
                                textAlign = TextAlign.Center,
                                style = androidx.compose.ui.text.TextStyle.Default,
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = downloadState,
                                color = Color.Black,
                                textAlign = TextAlign.Center,
                                style = androidx.compose.ui.text.TextStyle.Default,
                            )
                        }
                    }
                    LaunchedEffect(Unit) {
                        downloadFile(
                            activity = this@MainActivity,
                            onProgressUpdate = { value ->
                                progressValue = "${value.toInt()}%"
                                progress = (value / 100f).coerceIn(0f, 1f)
                            },
                            onDownloadStateUpdate = { state ->
                                downloadState = state
                            }
                        )
                    }
                }
            }
        }
    }

    private fun downloadFile(
        activity: ComponentActivity,
        onProgressUpdate: (Float) -> Unit = {},
        onDownloadStateUpdate: (String) -> Unit = {}
    ) {

        val downloadRequest = downloader.newRequestBuilder(
            url = "https://example.com/file.zip",
            dirPath = "/downloads",
            fileName = "file.zip"
        ).build()

        downloader.enqueue(
            downloadRequest = downloadRequest,
            onStart = {
                println("File Download Started!")
                onDownloadStateUpdate("Started")
            },
            onProgress = { progress ->
                activity.runOnUiThread {
                    onProgressUpdate(progress.toFloat())
                }
                println("File Download progress: $progress%")
            },
            onPause = {
                println("File Download Paused!")
            },
            onCompleted = {
                println("File Download completed!")
                onDownloadStateUpdate("Completed")
            },
            onError = { error ->
                println("File Download error: $error")
                onDownloadStateUpdate("Error: $error")
            }
        )
    }
}