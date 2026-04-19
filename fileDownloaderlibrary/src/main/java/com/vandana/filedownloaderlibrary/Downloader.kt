package com.vandana.filedownloaderlibrary

import com.vandana.filedownloaderlibrary.internals.DownloadDispatcher
import com.vandana.filedownloaderlibrary.internals.DownloadRequest
import com.vandana.filedownloaderlibrary.internals.DownloadRequestQueue


class Downloader(private val downloadConfig: DefaultConfig){

    companion object {
        fun create(downloadConfig: DefaultConfig = DefaultConfig()) : Downloader {
            return Downloader(downloadConfig)
        }
    }

    private val downloadRequestQueue =
        DownloadRequestQueue(DownloadDispatcher(downloadConfig.httpClient))

    fun newRequestBuilder(url: String, dirPath: String, fileName: String) : DownloadRequest.RequestBuilder {
        val requestBuilder = DownloadRequest.RequestBuilder(url, dirPath, fileName)
        requestBuilder.connectTimeOut(downloadConfig.connectTimeOut).readTimeOut(downloadConfig.readTimeOut)
        return requestBuilder
    }


    fun enqueue(
        downloadRequest: DownloadRequest,
        onStart: () -> Unit = {},
        onProgress: (progressValue: Int) -> Unit = { _ -> },
        onPause: () -> Unit = {},
        onCompleted: () -> Unit = {},
        onError: (error: Int) -> Unit = {_ -> }
    ) : Int {
        downloadRequest.onStart = onStart
        downloadRequest.onProgress = onProgress
        downloadRequest.onPause = onPause
        downloadRequest.onCompleted = onCompleted
        downloadRequest.onError = onError

        return downloadRequestQueue.enqueue(downloadRequest)
    }

    fun pause(id: Int) {
        downloadRequestQueue.pause(id)
    }

    fun resume(id: Int) {
        downloadRequestQueue.resume(id)
    }

    fun cancel(id: Int) {
        downloadRequestQueue.cancel(id)
    }

    fun cancel(tag: String) {
        downloadRequestQueue.cancel(tag)
    }

    fun cancelAll() {
        downloadRequestQueue.cancelAll()
    }

}