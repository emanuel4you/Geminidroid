package com.ihad.geminidroid.http

import android.util.Log
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RetroFitGetHelper {

    private val tag = javaClass.simpleName //"RetroFitGetHelper"
    private var listener: RetroFitGetListener? = null
    private var urlCount=0
    private var urlList: ArrayList<String>? = null

    companion object {
        const val CURRENT_SERVICE = "getCurrentService"
        const val PLAYER = "getPlayer"
        const val PLAYER_STATUS = "getPlayerStatus"
        const val POWER_STATUS = "getPowerStatus"
        const val VOLUME = "getVolume"
    }
    /**
     * Interface that receives the commands.
     */
    interface RetroFitGetListener {
        /**
         * Called when response comes from dreambox.
         */
        fun onPlayerResponse(player: String)

        fun onPlayerStatusResponse(length: Int, position: Int, state: String, count: String)

        fun onPowerStatusResponse(powerState: String)

        fun onVolumeResponse(volume: Int, mute: Boolean)

        fun onCurrentServiceResponse(name: String, type: Int, epgNowDuration: Int, epgNowTitle: String, epgStartTime: String, epgEndTime: String)

    }

    fun setRetroFitGetListener(listener: RetroFitGetListener?) {
        this.listener = listener
    }

    private fun getUrl(url: String) {
        DreamboxApi().getJson(
            url
        ).enqueue(object : Callback<DownloadResponse> {
            override fun onFailure(call: Call<DownloadResponse>, t: Throwable) {
                Log.d(tag, "onFailure: message: " + t.message!!)
                //Log.d(tag, "onFailure: message: "+t)
            }

            @SuppressWarnings("SimplifiableIfStatement")
            override fun onResponse(
                call: Call<DownloadResponse>,
                response: Response<DownloadResponse>
            ) {
                response.body()?.let {
                    //Log.d(tag, "message: " + it.message)

                    if (it.message == "OK" && it.data != null && it.target != null) {
                        //Log.d(tag, "target: ${it.target} data: ${it.data}")
                        when (it.target) {
                            PLAYER -> {
                                listener!!.onPlayerResponse(
                                    it.data.optString("player", "idle")
                                )

                            }
                            PLAYER_STATUS -> {
                                listener!!.onPlayerStatusResponse(
                                    it.data.optInt("length", 0),
                                    it.data.optInt("position", 0),
                                    it.data.optString("state", ""),
                                    it.data.optString("count", "")
                                )
                            }
                            POWER_STATUS -> {
                                listener!!.onPowerStatusResponse(
                                    it.data.optString("powerstate", "")
                                )
                            }
                            VOLUME -> {
                                listener!!.onVolumeResponse(
                                    it.data.optInt("volume", 0),
                                    it.data.optBoolean("muted", false)
                                )
                            }
                            CURRENT_SERVICE -> {
                                listener!!.onCurrentServiceResponse(
                                    it.data.optString("name", ""),
                                    it.data.optInt("type", -1),
                                    it.data.optInt("epg_now_duration",-1),
                                    it.data.optString("epg_now_title",""),
                                    it.data.optString("epg_now_starttime", ""),
                                    it.data.optString("epg_now_endtime", "")
                                )
                            }
                            else -> {
                                Log.d(tag, "no target!")
                            }
                        }
                    }
                    else {
                        Log.d(tag, "message: " + it.message)
                    }
                }
            }
        })
    }

    fun get(baseUrl: String, urls: ArrayList<String>) {
        urlList = urls
        urlCount=0

        while(urlCount < urlList!!.size) {
            //Log.d(tag, "BaseUrl: $baseUrl/${urlList!![urlCount]}")
            getUrl("$baseUrl/${urlList!![urlCount]}")
            urlCount+=1
        }
    }
}

