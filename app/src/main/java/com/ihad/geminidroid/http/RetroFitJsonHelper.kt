package com.ihad.geminidroid.http

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ihad.geminidroid.MainActivity
import com.ihad.geminidroid.R
import okhttp3.MediaType
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RetroFitJsonHelper (applicationContext: Context) {

    private val tag = javaClass.simpleName //"RetroFitJsonHelper"
    private val context = applicationContext
    private var listener: RetroFitJsonListener? = null

    interface RetroFitJsonListener {
        /**
         * Called when the Dpad was clicked.
         */
        fun onJsonVoiceResponse(message: String)
    }

    fun setRetroFitJsonListener(listener: RetroFitJsonListener?) {
        this.listener = listener
    }

    fun postJson(postUrl: String, jsonString: String) {
        Log.d(tag, "postJson: $postUrl $jsonString")

        val body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), jsonString)

        DreamboxApi().postJson(
            postUrl,
            body,
        ).enqueue(object : Callback<UploadResponse> {

            override fun onFailure(call: Call<UploadResponse>, t: Throwable) {
                val errorMsg = t.message ?: "Unknown network error"
                Log.d(tag, "onFailure: $errorMsg")
                MaterialAlertDialogBuilder(context)
                    .setTitle(context.getString(R.string.network_error))
                    .setMessage(errorMsg)
                    .setPositiveButton(context.getString(R.string.ok)) { _, _ ->
                        // Respond to positive button press
                        return@setPositiveButton
                    }
                    .setNeutralButton(context.getString(R.string.rescan)) { _, _ ->
                        // Respond to positive button press
                        (context as MainActivity).rescan()
                        return@setNeutralButton
                    }.show()

            }

            override fun onResponse(
                call: Call<UploadResponse>,
                response: Response<UploadResponse>
            ) {

                response.body()?.let {
                    when (it.message) {
                        "OK" -> {
                            Log.d(tag, "onResponse: OK")

                            Intent("com.ihad.geminidroid.RESULT_ACTION",
                                Uri.parse("content://result_uri")
                            ).also { result ->
                                (context as Activity).setResult(Activity.RESULT_OK, result)
                            }
                            (context as Activity).finish()
                        }

                        "VOICE-OK" -> {
                            if (it.answer == "") {
                                Log.d(tag, "onResponse: VOICE-OK ${it.answer}")
                            } else {
                                listener?.onJsonVoiceResponse(it.answer)
                                Log.d(tag, "onResponse: VOICE-OK it.answer: ${it.answer}")
                            }
                        }

                        else -> {
                            Log.d(tag, "onResponse: ${it.message}")
                        }
                    }
                }
            }
        })
    }

}