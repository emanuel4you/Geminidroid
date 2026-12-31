package com.ihad.geminidroid.http

import android.annotation.SuppressLint
import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Parcelable
import android.provider.OpenableColumns
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.ihad.geminidroid.*
import com.ihad.geminidroid.timer.TimeoutTimer
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.*

class RetroFitHelper(applicationContext: Context) : TimeoutTimer.OnTimeoutListener, UploadRequestBody.UploadCallback {

    private val tag = javaClass.simpleName //"RetroFitHelper"
    private val context = applicationContext
    private val progressBar: ProgressBar = (context as Activity).findViewById(R.id.activity_bar)

    private val notificationManager = NotificationManagerCompat.from((context as Activity))
    private var notification: NotificationCompat.Builder? = null
    private val channelId = "Progress Notification"

    private val notifyIntent = Intent((context as Activity), MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }

    private val notificationAnimation by lazy { TimeoutTimer(this,150L) }
    private val pendingIntent: PendingIntent = PendingIntent.getActivity((context as Activity), 0, notifyIntent, 0)
    private var currentProgress = 0
    private var currentPosition = 0
    private var bytesReads = 0
    private var chunkStart = 0
    private var chunkEnd = 0L
    private var fileSize = 0L
    private var selectedUri = 0
    private var selectedUris: List<Uri>? = null
    private var notifyIconSrc = 0
    private val chunkLength = (1024L * 1024L) * 10L

    private fun handleUploadError(errorMessage: String) {
        notificationAnimation.cancel()
        updateProgress(0)
        progressBar.visibility = View.INVISIBLE
        notification?.setContentTitle("Upload failed")
        notification?.setContentText(errorMessage)
        notification?.setSmallIcon(R.drawable.ic_baseline_done_24)
        notification?.setProgress(0, 0, false)
        notification?.let { notificationManager.notify(500, it.build()) }
        Toast.makeText(context, "Upload failed: $errorMessage", Toast.LENGTH_LONG).show()
        (context as Activity).finish()
    }

    fun uploadFileChunks(postUrl: String, intent: Intent) {
        chunkEnd = 0L
        fileSize = 0L
        chunkStart = 0
        selectedUri = 0
        notifyIconSrc = 0

        if (intent.action == Intent.ACTION_SEND) {
            (intent.getParcelableExtra<Parcelable>(Intent.EXTRA_STREAM) as? Uri)?.let { returnUri ->
                val chunk = createChunkMultipartBody(returnUri)
                if (chunk != null) {
                    progressBar.visibility = View.VISIBLE
                    notification =
                        NotificationCompat.Builder((context as Activity), channelId)
                            .setContentTitle(context.resources.getQuantityString(R.plurals.sending_files, 1, 1))
                            .setContentText(context.getString(R.string.upload_file, 0))
                            .setProgress(100, 0, true)
                            .setSmallIcon(getNotificationIcon())
                            .setContentIntent(pendingIntent)
                            .setOnlyAlertOnce(true)
                    notification?.let { it1 -> notificationManager.notify(500, it1.build()) }
                    notificationAnimation.start()
                    uploadChunk(postUrl, returnUri, chunk)
                } else {
                    handleUploadError("Could not read file for upload")
                }
            } ?: run {
                handleUploadError("No file URI found in intent")
            }
            Log.d(tag, "Handle send intent ACTION_SEND")

        } else {
            intent.getParcelableArrayListExtra<Parcelable>(Intent.EXTRA_STREAM)?.let {
                Log.d(tag, "Handle send intent ACTION_SEND_MULTIPLE: it: $it")
                selectedUris = it.filterIsInstance<Uri>()
                if (!selectedUris.isNullOrEmpty()) {
                    val chunk = createChunkMultipartBody(selectedUris!![0])
                    if (chunk != null) {
                        progressBar.visibility = View.VISIBLE
                        notification =
                            NotificationCompat.Builder((context as Activity), channelId)
                                .setContentTitle(context.resources.getQuantityString(R.plurals.sending_files, selectedUris!!.size, selectedUris!!.size))
                                .setContentText(context.getString(R.string.upload_file, 0))
                                .setProgress(100, 0, true)
                                .setSmallIcon(getNotificationIcon())
                                .setContentIntent(pendingIntent)
                                .setOnlyAlertOnce(true)
                        notification?.let { it1 -> notificationManager.notify(500, it1.build()) }
                        notificationAnimation.start()
                        uploadChunk(postUrl, selectedUris!![0], chunk)
                    } else {
                        handleUploadError("Could not read files for upload")
                    }
                } else {
                    handleUploadError("No valid file URIs found")
                }
            } ?: run {
                handleUploadError("No files found in intent")
            }
        }
    }

    private fun uploadChunk(postUrl: String, fileUri: Uri, chunk: MultipartBody.Part?) {
        Log.d(
            tag,
            "uploadFileChunks: fileSize: $fileSize chunkEnd: $chunkEnd chunkStart: $chunkStart bytesReads: $bytesReads chunkLength: $chunkLength"
        )
        var newChunk: MultipartBody.Part? = chunk
        if (newChunk != null) {
            DreamboxApi().uploadFileChunk(
                postUrl,
                "bytes " + (chunkStart).toString() + "-$bytesReads/$fileSize",
                newChunk,
            ).enqueue(object : Callback<UploadResponse> {

                override fun onFailure(call: Call<UploadResponse>, t: Throwable) {
                    Log.d(tag, "onFailure: " + t.message)
                    handleUploadError(t.message ?: "Connection error")
                }

                override fun onResponse(
                    call: Call<UploadResponse>,
                    response: Response<UploadResponse>
                ) {
                    if (response.code() == 206) {
                        chunkStart = bytesReads
                        newChunk = createChunkMultipartBody(fileUri)
                        Log.d(tag, "onResponse: code: ${response.code()}")
                        if (newChunk != null) {
                            uploadChunk(postUrl, fileUri, newChunk)
                        } else {
                            handleUploadError("Failed to read next file chunk")
                        }
                    } else if (response.code() == 200) {
                        Log.d(tag, "onResponse: code: ${response.code()}")
                        if (!selectedUris.isNullOrEmpty() &&
                            selectedUris!!.size > selectedUri + 1
                        ) {
                            currentPosition = 0
                            chunkStart = 0
                            chunkEnd = 0L
                            fileSize = 0L
                            bytesReads = 0
                            selectedUri += 1
                            Log.d(tag, "onResponse: code: ${selectedUris!![selectedUri]}")
                            newChunk = createChunkMultipartBody(selectedUris!![selectedUri])
                            if (newChunk != null) {
                                uploadChunk(postUrl, selectedUris!![selectedUri], newChunk)
                            } else {
                                handleUploadError("Failed to read next file")
                            }
                        } else {
                            response.body()?.let {
                                Log.d(tag, "all chunks loaded!")
                                updateProgress(100)
                                progressBar.visibility = View.INVISIBLE
                                Toast.makeText(
                                    context,
                                    "Response is: ${it.message}",
                                    Toast.LENGTH_LONG
                                ).show()

                                Log.d(tag, "onResponse: " + it.message)

                                notificationAnimation.cancel()
                                if (selectedUris == null) {
                                    notification?.setContentTitle(context.resources.getQuantityString(R.plurals.sent_files, 1, 1))

                                    notification?.setContentText(context.getString(R.string.upload_completed))
                                    notification?.setSmallIcon(R.drawable.ic_baseline_done_24)
                                    notification?.setProgress(0, 0, false)
                                    notification?.setContentIntent(pendingIntent)
                                }
                                else {
                                    notification?.setContentTitle(context.resources.getQuantityString(R.plurals.sent_files, selectedUris!!.size, selectedUris!!.size))
                                    notification?.setContentText(context.getString(R.string.upload_completed))
                                    notification?.setSmallIcon(R.drawable.ic_baseline_done_24)
                                    notification?.setProgress(0, 0, false)
                                    notification?.setContentIntent(pendingIntent)
                                }
                                notification?.let { it1 -> notificationManager.notify(500, it1.build()) }

                                Intent(
                                    "com.example.RESULT_ACTION",
                                    Uri.parse("content://result_uri")
                                ).also { result ->
                                    (context as Activity).setResult(Activity.RESULT_OK, result)
                                }
                                (context as Activity).finish()
                            } ?: handleUploadError("Empty response from server")
                        }


                    } else {
                        Log.d(tag, "onResponse error: code ${response.code()}")
                        handleUploadError("Server error: HTTP ${response.code()}")
                    }
                }
            })
        } else {
            Log.d(tag, "chunk == null")
            handleUploadError("Chunk data is null")
        }
    }

    private fun createChunkMultipartBody(fileUri: Uri): MultipartBody.Part? {
        Log.d(tag, "createChunkMultipartBody")
        if (currentPosition > fileSize) {
            currentPosition = 0
            return null
        }
        val mimeType = context.contentResolver.getType(fileUri).toString()
        val parcelFileDescriptor =
            context.contentResolver.openFileDescriptor(fileUri, "r", null)
        val fileStream = FileInputStream(parcelFileDescriptor?.fileDescriptor)
        val cursor = context.contentResolver.query(fileUri, null, null, null, null)
        val fileName: String

        cursor.use {
            val nameIndex = it?.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = it?.getColumnIndex(OpenableColumns.SIZE)
            it?.moveToFirst()
            fileName = it?.getString(nameIndex!!).toString()
            fileSize = it?.getLong(sizeIndex!!)!!
            Log.d(tag, "Name: $fileName")
            Log.d(tag, "Size: $fileSize")
        }

        val file = File(context.cacheDir, fileName)
        val b = ByteArray(chunkLength.toInt())
        val byteArrayOutput = ByteArrayOutputStream()

        if (currentPosition > 0) {
            // skip all the chunks already uploaded
            fileStream.skip(currentPosition.toLong())
        }

        currentPosition += chunkLength.toInt()

        // if this is the last chunk
        val readBytes: Int = if (currentPosition > fileSize) {
            fileStream.read(b, 0, (fileSize - bytesReads).toInt())
            //currentPosition = 0
            //bytesReads = 0
        } else {
            fileStream.read(b, 0, chunkLength.toInt())
        }
        bytesReads += readBytes

        byteArrayOutput.write(b, 0, readBytes)
        val byteArrayInput = ByteArrayInputStream(byteArrayOutput.toByteArray())
        byteArrayOutput.close()
        byteArrayInput.close()
        fileStream.close()

        val body = UploadRequestBody(byteArrayInput, mimeType, this)

        Log.d(tag, "createChunkMultipartBody: name: ${file.name}, size: ${file.totalSpace}")

        return if (selectedUris != null) {
            val partName = "android_file_" + (selectedUri+1).toString() + "_" + (selectedUris!!.size).toString()
            MultipartBody.Part.createFormData(partName, file.name, body)
        } else {
            MultipartBody.Part.createFormData("android_file", file.name, body)
        }
    }

    @SuppressLint("StringFormatMatches")
    override fun onProgressUpdate() {
        val pro = bytesReads / (fileSize.toInt() / 100)
        updateProgress(pro)

        if (selectedUris == null) {
            notification?.setContentText(context.getString(R.string.upload_file, pro))
            notification?.setProgress(100, pro, true)
        }
        else {
            notification?.setContentText(context.getString(R.string.upload_files, pro, selectedUri, selectedUris!!.size))
            notification?.setProgress(100, pro, true)
        }
        notification?.let { it -> notificationManager.notify(500, it.build()) }

        Log.d(tag, "onProgressChunksUpdate: $pro bytesReads: $bytesReads fileSize: $fileSize")
    }

    private fun updateProgress(percentage: Int) {
        Log.d(tag, "updateProgress: $currentProgress $percentage")
        progressBar.progress = percentage
    }

    override fun onTimeout() {
        setNotificationIcon()
        notificationAnimation.start()
    }

    private fun setNotificationIcon() {
        notification?.setSmallIcon(getNotificationIcon())
        notification?.let { it -> notificationManager.notify(500, it.build()) }
    }

    private fun getNotificationIcon(): Int {
        if (notifyIconSrc < 8) {
            notifyIconSrc += 1
        } else {
            // set always to zero
            notifyIconSrc = 0
        }

        return when (notifyIconSrc) {
            0 -> {
                R.drawable.ic_state_upload_0
            }
            1 -> {
                R.drawable.ic_state_upload_1
            }
            2 -> {
                R.drawable.ic_state_upload_2
            }
            3 -> {
                R.drawable.ic_state_upload_3
            }
            4 -> {
                R.drawable.ic_state_upload_4
            }
            5 -> {
                R.drawable.ic_state_upload_5
            }
            6 -> {
                R.drawable.ic_state_upload_6
            }
            7 -> {
                R.drawable.ic_state_upload_7
            }
            else -> {
                R.drawable.ic_state_upload_8
            }
        }
    }
}