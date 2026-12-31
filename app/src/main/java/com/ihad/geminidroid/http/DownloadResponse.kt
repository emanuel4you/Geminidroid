package com.ihad.geminidroid.http

import com.google.gson.JsonObject

data class DownloadResponse(
    val message: String,
    val data: JsonObject?,
    val target: String?
)