package com.migvidal.materialwiki.core

fun getImageNameFromUrl(url:String): String {
    val filename = url.split('/').last()
    return filename.split("?").first()
}