package com.ihad.geminidroid.http

import android.os.Handler
import android.os.Looper
import okhttp3.MediaType
import okhttp3.RequestBody
import okio.BufferedSink
import okio.Okio
import java.io.InputStream


class UploadRequestBody(
    private val inputStream: InputStream,
    private val contentType: String,
    private val callback: RetroFitHelper,
) : RequestBody() {

    override fun contentType() = MediaType.parse(contentType)

    override fun contentLength() = inputStream.available().toLong()//file.length()

    override fun writeTo(sink: BufferedSink) {
        val source = Okio.buffer(Okio.source(inputStream))
        val handler = Handler(Looper.getMainLooper())
        sink.writeAll(source)
        handler.post(ProgressUpdater())
    }

    interface UploadCallback {
        fun onProgressUpdate()
    }

    inner class ProgressUpdater : Runnable {
        override fun run() {
            callback.onProgressUpdate()
        }
    }
}