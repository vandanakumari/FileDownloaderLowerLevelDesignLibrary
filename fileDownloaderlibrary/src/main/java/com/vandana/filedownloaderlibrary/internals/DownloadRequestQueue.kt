package com.vandana.filedownloaderlibrary.internals

class DownloadRequestQueue(private val downloadDispatcher: DownloadDispatcher){

    private val downloadRequestMap: HashMap<Int, DownloadRequest> = hashMapOf()

    fun enqueue(downloadRequest: DownloadRequest) : Int {
        downloadRequestMap[downloadRequest.downloadId] = downloadRequest
        return downloadDispatcher.enqueue(downloadRequest)
    }

    fun pause(requestId: Int) {
        downloadRequestMap[requestId]?.let {
            downloadDispatcher.cancel(it)
        }
    }

    fun resume(requestId: Int) {
        downloadRequestMap[requestId]?.let {
            downloadDispatcher.enqueue(it)
        }
    }

    fun cancel(id: Int) {
        downloadRequestMap[id]?.let {
            downloadDispatcher.cancel(it)
        }
        downloadRequestMap.remove(id)
    }

    fun cancel(tag: String) {
        val requestsWithTag = downloadRequestMap.values.filter {
            it.tag == tag
        }
        for (req in requestsWithTag) {
            cancel(req.downloadId)
        }
    }

    fun cancelAll() {
        downloadRequestMap.clear()
        downloadDispatcher.cancelAll()
    }

}