package com.vandana.filedownloaderlibrary.internals

import com.vandana.filedownloaderlibrary.utils.getUniqueId
import kotlinx.coroutines.Job

class DownloadRequest private constructor(
    internal val url: String,
    internal val tag: String?,
    internal val dirPath: String,
    internal val downloadId: Int,
    internal val fileName: String,
    internal val readTimeOut: Int,
    internal val connectTimeOut: Int,
){

    internal lateinit var job: Job
    internal lateinit var onStart: () -> Unit
    internal lateinit var onProgress: (progressValue: Int) -> Unit
    internal lateinit var onPause: () -> Unit
    internal lateinit var onCompleted: () -> Unit
    internal lateinit var onError: (error: Int) -> Unit

    data class RequestBuilder(
        val requestedUrl: String,
        val requestedDirPath: String,
        val requestedFileName: String
    ) {
        private var requestedTag: String? = null
        private var readTimeOut: Int = 0
        private var connectTimeOut: Int = 0

        fun tag(tag: String) : RequestBuilder {
            this.requestedTag = tag
            return this
        }

        fun readTimeOut(timeout: Int) : RequestBuilder {
            this.readTimeOut = timeout
            return this
        }

        fun connectTimeOut(timeout: Int): RequestBuilder {
            this.connectTimeOut = timeout
            return this
        }

        fun build() : DownloadRequest {
            val downloadRequest = DownloadRequest(
                url = requestedUrl,
                tag = requestedTag,
                dirPath = requestedDirPath,
                downloadId = getUniqueId(requestedUrl, requestedDirPath, requestedFileName),
                fileName = requestedFileName,
                readTimeOut = readTimeOut,
                connectTimeOut = connectTimeOut
            )
            return downloadRequest
        }
    }
}