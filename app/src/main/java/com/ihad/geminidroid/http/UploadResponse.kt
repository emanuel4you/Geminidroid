package com.ihad.geminidroid.http


data class UploadResponse(
    val error: Boolean,
    val message: String,
    val answer: String,
    val file: String,
)