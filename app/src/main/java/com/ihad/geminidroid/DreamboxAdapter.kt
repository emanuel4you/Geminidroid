package com.ihad.geminidroid

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.nsd.NsdServiceInfo
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ihad.geminidroid.dao.Dreambox
import com.ihad.geminidroid.http.GeminiServiceInfo
import com.ihad.geminidroid.http.RetroFitHelper
import com.ihad.geminidroid.http.RetroFitJsonHelper
import com.ihad.geminidroid.http.RetroFitKeymapHelper
import java.net.Inet6Address
import java.net.InetAddress
import java.util.*

class DreamboxAdapter(applicationContext: Context) : RecyclerView.Adapter<DreamboxAdapter.DreamboxViewHolder>() {

    @SuppressLint("StaticFieldLeak")
    private val tag = javaClass.simpleName //"DreamboxAdapter"
    private val context = applicationContext
    private val retrofitHelper = RetroFitHelper(context)
    private val retrofitJsonHelper = RetroFitJsonHelper(context)
    private val retrofitFitKeymapHelper = RetroFitKeymapHelper(context)
    private var resolvedGeminiServices = ArrayList<GeminiServiceInfo>()
    private var geminiServices = ArrayList<GeminiServiceInfo>()
    private var geminiUserServices = ArrayList<GeminiServiceInfo>()
    private val noBox: GeminiServiceInfo = GeminiServiceInfo( NsdServiceInfo() )
    private var intent: Intent? = null
    private var target = false
    private lateinit var currentDreambox: GeminiServiceInfo

    init {
        noBox.serviceName = context.getString(R.string.nobox)
        resolvedGeminiServices.add(noBox)
        retrofitFitKeymapHelper.setRetroFitKeymapListener(getRetroFitKeymapListener())
    }

    /**
     * Provides a reference for the views needed to display items   in your list.
     */
    class DreamboxViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val button: Button = itemView.findViewById(R.id.button_item)
    }

    override fun getItemCount(): Int {
        return resolvedGeminiServices.size
}

    fun setUserItems(newItems: List<Dreambox>?) {
        Log.d(tag, "setUserItems: newItems: $newItems")
        target = false
        geminiUserServices.clear()
        if (newItems != null) {
            for (i in newItems) {
                val nsdService = NsdServiceInfo()
                nsdService.serviceName = i.name
                nsdService.host = InetAddress.getByName(i.host)
                nsdService.port = i.port
                val geminiService = GeminiServiceInfo(nsdService)
                geminiService.isUserDef = true
                geminiService.id = i.id!!
                geminiService.dns = i.dns
                geminiService.isTarget = i.target
                if (i.target) {
                    target = true
                    currentDreambox = geminiService
                }
                geminiUserServices.add(geminiService)
            }
            resolvedGeminiServices.clear()
            resolvedGeminiServices.addAll((geminiUserServices + geminiServices).toTypedArray())
        }

        if (resolvedGeminiServices.isEmpty()) {
            resolvedGeminiServices.add(noBox)
        }
        notifyDataSetChanged()
        if (target && intent != null) {
            handleIntent()
        }
    }

    fun setItems(newItems: List<GeminiServiceInfo>?) {
        Log.d(tag, "setItems: newItems: $newItems")

        if (newItems != null) {
            geminiServices.clear()
            geminiServices.addAll(newItems.toTypedArray())
            resolvedGeminiServices.clear()
            resolvedGeminiServices.addAll((geminiUserServices + geminiServices).toTypedArray())
        }

        if (resolvedGeminiServices.isEmpty()) {
            resolvedGeminiServices.add(noBox)
        }
        notifyDataSetChanged()
    }

    fun setIntent(newIntent: Intent) {
        intent = newIntent
    }

    private fun handleIntent() {
        val currentIntent = intent ?: return
        when {
            currentIntent.action == Intent.ACTION_SEND -> {
                target = false
                intent = null
                if ("text/plain" == currentIntent.type) {
                    handleSendText(currentIntent, currentDreambox)
                    Log.d(tag,"setOnClickListener: Handle: Intent.ACTION_SEND text/plain")

                } else if ((currentIntent.type?.startsWith("image/") == true) ||
                    (currentIntent.type?.startsWith("video/") == true) ||
                    (currentIntent.type?.startsWith("audio/") == true) ||
                    (currentIntent.type?.startsWith("application/pdf") == true)) {
                    handleSendFiles(currentIntent, currentDreambox)
                    Log.d(tag,"setOnClickListener: Handle: Intent type: "+currentIntent.type)
                    Log.d(tag,"setOnClickListener: Handle: Intent.ACTION_SEND image")
                }
                else {
                    Log.d(tag,"setOnClickListener: Handle: Intent type: "+currentIntent.type)
                }
            }
            currentIntent.action == Intent.ACTION_SEND_MULTIPLE
                    && ((currentIntent.type?.startsWith("image/") == true) ||
                    (currentIntent.type?.startsWith("audio/") == true) ||
                    (currentIntent.type?.startsWith("*/*") == true) ||
                    (currentIntent.type?.startsWith("video/") == true)) -> {
                target = false
                intent = null
                handleSendFiles(currentIntent, currentDreambox)
                Log.d(tag,"setOnClickListener: Handle: Intent.ACTION_SEND_MULTIPLE")
            }
            currentIntent.action == Intent.ACTION_MAIN -> {
                intent = null
                handleRemote(currentDreambox)
                Log.d(tag,"setOnClickListener: Handle: Intent.ACTION_MAIN")
            }
            else -> {
                target = false
                intent = null
                Log.d(tag,"setOnClickListener: Handle other intents")
            }
        }
    }

    /**
     * Creates new views with R.layout.item_view as its template
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DreamboxViewHolder {
        val layout = LayoutInflater
            .from(parent.context)
            .inflate(R.layout.item_view, parent, false)

        return DreamboxViewHolder(layout)
    }

    /**
     * Replaces the content of an existing view with new data
     */
    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: DreamboxViewHolder, position: Int) {
        //val dreambox = resolvedNsdServices[position]
        val dreambox = resolvedGeminiServices[position]

        if (dreambox.service.host != null) {
            if (dreambox.isDns) {
                holder.button.text =
                    dreambox.service.serviceName + " (" + dreambox.dns + ")"
            }
            else {
                holder.button.text =
                    dreambox.service.serviceName + " (" + dreambox.host.toString().substring(1) + ")"
            }
        }
        else {
            holder.button.text =
                dreambox.service.serviceName
        }

        if (intent?.action == Intent.ACTION_MAIN) {
            val drawable = ContextCompat.getDrawable(context, R.drawable.ic_baseline_tap_and_play_24)
            holder.button.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null)
        }
        else {
            val drawable = ContextCompat.getDrawable(context, R.drawable.ic_baseline_share_24)
            holder.button.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null)
        }

        holder.button.setOnClickListener {
            Log.d(tag, "setOnClickListener: " +dreambox.serviceName)
            Log.d(tag, "setOnClickListener: position: $position")

            if (intent != null) {
                Log.d(tag, "setOnClickListener: found: $intent")
            }

            if (dreambox.service.host != null){
                currentDreambox = dreambox
                Log.d(tag, "setOnClickListener: host: " +dreambox.host)

                handleIntent()

                if (intent?.action != Intent.ACTION_MAIN) {
                    holder.button.setOnClickListener {
                        object : Thread() {
                            override fun run() {
                                (context as MainActivity).runOnUiThread {
                                    Toast.makeText(context, "Uploading to: "+dreambox.serviceName, Toast.LENGTH_SHORT)
                                        .show()
                                }
                            }
                        }.start()
                    }
                }
            }
            else{
                Log.d(tag, "setOnClickListener: no host found!")
                    (context as Activity).finish()
            }
        }

        holder.button.setOnLongClickListener {
            if (dreambox.isUserDef) {
                val intent = Intent(context, EntityActivity::class.java)
                Log.d(tag, "id: ${dreambox.id}")
                intent.putExtra("id", dreambox.id.toString())
                intent.putExtra("name", dreambox.serviceName)
                if (dreambox.isDns) {
                    intent.putExtra("host", dreambox.dns)
                }
                else {
                    intent.putExtra("host", dreambox.host.hostAddress)
                }
                intent.putExtra("target", dreambox.isTarget.toString())

                intent.putExtra("port", dreambox.port.toString())
                (context as MainActivity).editEntityActivity.launch(intent)
            }
            else {
                val intent = Intent(context, EntityActivity::class.java)
                Log.d(tag, "id: ${dreambox.id}")
                intent.putExtra("name", "User " + dreambox.serviceName)
                intent.putExtra("host", dreambox.host.hostAddress)
                intent.putExtra("port", dreambox.port.toString())
                (context as MainActivity).addEntityActivity.launch(intent)
            }
            true
        }
    }

    private fun getRetroFitKeymapListener(): RetroFitKeymapHelper.RetroFitKeymapListener {
        return object : RetroFitKeymapHelper.RetroFitKeymapListener {

            override fun onKeymapResponse(keyMap: String, baseUrl: String) {
                Log.d(tag, "onKeymapResponse keyMap: $keyMap baseUrl: $baseUrl")
                //Toast.makeText(context, "setOnClickListener: No Dreambox remote yet :-)", Toast.LENGTH_LONG).show()
                val newIntent = Intent((context as Activity), RemoteActivity::class.java)
                // To pass any data to next activity
                newIntent.putExtra("baseUrl", baseUrl)
                newIntent.putExtra("keymap",  keyMap)
                newIntent.putExtra("serviceName", currentDreambox.serviceName)
                // start your next activity
                context.startActivity(newIntent)
            }
        }
    }

    private fun getUrl(geminiServiceInfo: GeminiServiceInfo): String {
        val address: String
        if (geminiServiceInfo.isDns) {
            address = geminiServiceInfo.dns
            Log.d(tag, "DNS Address: " + geminiServiceInfo.dns)
        }
        else {
            if (Inet6Address::class.java == geminiServiceInfo.host.javaClass) {
                address = "[" + geminiServiceInfo.host.toString().substring(1) + "]"
                Log.d(tag, "Inet6Address: " + geminiServiceInfo.host.hostAddress.toString())
            } else {
                address = geminiServiceInfo.host.toString().substring(1)
                Log.d(tag, "Inet4Address: " + geminiServiceInfo.host.hostAddress.toString())
            }
        }
        return "http://$address:${geminiServiceInfo.port}"
    }

    private fun handleRemote(geminiServiceInfo: GeminiServiceInfo) {
        retrofitFitKeymapHelper.getKeymap(getUrl(geminiServiceInfo))
    }

    private fun handleSendText(intent: Intent, geminiServiceInfo: GeminiServiceInfo) {
        intent.getStringExtra(Intent.EXTRA_TEXT)?.let {
            Log.d(tag, "receive text/plain: it=$it")
            val postUrl = getUrl(geminiServiceInfo) + "/jsonrpc"
            val text = it.replace("\n", "")
            val jsonString = "{\"type\":\"url\", \"text\":\"${text}\"}"
            retrofitJsonHelper.postJson(postUrl, jsonString)
        }
    }

    private fun handleSendFiles(intent: Intent, geminiServiceInfo: GeminiServiceInfo) {
        Log.d(tag, "host: ${geminiServiceInfo.host} port: ${geminiServiceInfo.port}")
        val postUrl = getUrl(geminiServiceInfo) + "/jsonrpc"
        retrofitHelper.uploadFileChunks(postUrl, intent)
    }
}

