package com.coursework.lms.network

fun absoluteUrl(url: String, baseUrl: String = serverUrl): String {
    if (url.startsWith("http://") || url.startsWith("https://")) return url
    return baseUrl.trimEnd('/') + "/" + url.trimStart('/')
}
