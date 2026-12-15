package com.migvidal.materialwiki.core

import io.ktor.http.Url

fun getImageNameFromUrl(url: Url): String {
    val filename = url.segments.last()
    return filename.split("?").first()
}

fun getCanonicalTitleFromUrl(url: Url): String = url.segments.last()