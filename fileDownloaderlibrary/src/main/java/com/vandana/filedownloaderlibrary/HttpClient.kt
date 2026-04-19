package com.vandana.filedownloaderlibrary

import com.vandana.filedownloaderlibrary.internals.DownloadRequest

interface HttpClient {

    fun connect(downloadRequest: DownloadRequest)
}