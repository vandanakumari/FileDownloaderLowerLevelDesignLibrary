package com.vandana.filedownloaderlibrary


data class DefaultConfig(
    val httpClient: HttpClient = DefaultHttpClient(),
    val connectTimeOut: Int = Constants.DEFAULT_CONNECT_TIMEOUT,
    val readTimeOut: Int = Constants.DEFAULT_READ_TIMEOUT
    )
