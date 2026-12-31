package com.ihad.geminidroid.http

import android.content.Context
import android.util.Log
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ihad.geminidroid.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RetroFitKeymapHelper(applicationContext: Context) {

    private val tag = javaClass.simpleName //"RetroFitKeymapHelper"
    private val context = applicationContext
    private var listener: RetroFitKeymapListener? = null
    private var baseUrl: String = ""

    /**
     * Interface that receives the commands.
     */
    interface RetroFitKeymapListener {
        /**
         * Called when the Dpad was clicked.
         */
        fun onKeymapResponse(keyMap: String, baseUrl: String)
    }

    fun setRetroFitKeymapListener(listener: RetroFitKeymapListener?) {
        this.listener = listener
    }

    fun getKeymap(url: String) {
        baseUrl=url
        DreamboxApi().getJson(
            "$baseUrl/getKeymap"
        ).enqueue(object : Callback<DownloadResponse> {

            override fun onFailure(call: Call<DownloadResponse>, t: Throwable) {
                val errorMsg = t.message ?: "Unknown network error"
                Log.d(tag, "onFailure: message: $errorMsg")
                MaterialAlertDialogBuilder(context)
                    .setTitle(context.getString(R.string.network_error))
                    .setMessage(errorMsg)
                    .setPositiveButton(context.getString(R.string.ok)) { _, _ ->
                        // Respond to positive button press
                        return@setPositiveButton
                    }
                    .show()
                /*
                Toast.makeText(
                    context,
                    "ERROR: Response is: ${t.message}!!",
                    Toast.LENGTH_LONG
                ).show()
                */
            }

            override fun onResponse(
                call: Call<DownloadResponse>,
                response: Response<DownloadResponse>
            ) {
                response.body()?.let {
                    Log.d(tag, "message: "+it.message)
                    if (listener != null) {
                        if (it.message == "OK" && it.data != null && it.target != null) {
                            Log.d(tag, "target: ${it.target} data: ${it.data}")
                            listener!!.onKeymapResponse(it.data.optString("keymap", "eng.kmap"), baseUrl)
                        } else {
                            Log.d(tag, "ERROR ON DREAMBOX: No result found, using default")
                            listener!!.onKeymapResponse("eng.kmap", baseUrl)
                        }
                    }
                }
            }
        })
    }
}

