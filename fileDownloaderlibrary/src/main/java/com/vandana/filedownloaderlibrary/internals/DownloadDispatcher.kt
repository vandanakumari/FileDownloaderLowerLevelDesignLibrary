package com.vandana.filedownloaderlibrary.internals

import com.vandana.filedownloaderlibrary.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class DownloadDispatcher(private val httpClient: HttpClient) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    fun enqueue(downloadRequest: DownloadRequest): Int {
        val job = scope.launch {
            execute(downloadRequest)
        }
        downloadRequest.job = job
        return downloadRequest.downloadId
    }

    private suspend fun execute(downloadRequest: DownloadRequest) {
        val downloadTask = DownloadTask(downloadRequest, httpClient)
        downloadTask.run(
            onStart = {
                executeOnMainThread {
                    downloadRequest.onStart()
                }
            },
            onProgress = {
                executeOnMainThread {
                    downloadRequest.onProgress(it)
                }
            },
            onPause = {
                executeOnMainThread {
                    downloadRequest.onPause()
                }
            },
            onCompleted = {
                executeOnMainThread {
                    downloadRequest.onCompleted()
                }
            },
            onError = {
                executeOnMainThread {
                    downloadRequest.onError(it)
                }
            }
        )
    }

    private fun executeOnMainThread(block: () -> Unit) {
        scope.launch {
            block()
        }
    }

    fun cancel(req: DownloadRequest) {
        req.job.cancel()
    }

    fun cancelAll() {
        scope.cancel()
    }

}