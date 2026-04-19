package com.vandana.filedownloaderlibrary.internals

import com.vandana.filedownloaderlibrary.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class DownloadTask(
    private val downloadRequest: DownloadRequest,
    private val httpClient: HttpClient
) {

    suspend fun run(
        onStart: () -> Unit = {},
        onProgress: (progressValue: Int) -> Unit = { _ -> },
        onPause: () -> Unit = {},
        onCompleted: () -> Unit = {},
        onError: (error: Int) -> Unit = {_ -> }
    ) {
        withContext(Dispatchers.IO) {
            onStart()

            httpClient.connect(downloadRequest)
            for (i in 1..100) {
                delay(100)
                onProgress(i)
            }

            onCompleted()

        }
    }
}