package com.ihad.geminidroid

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ProgressBar
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.os.ConfigurationCompat
import com.ihad.geminidroid.DreamboxViewModel.Companion.Player.*
import com.ihad.geminidroid.dao.DreamboxApplication
import com.ihad.geminidroid.databinding.ActivityRemoteBinding
import com.ihad.geminidroid.http.RetroFitGetHelper.Companion.PLAYER
import com.ihad.geminidroid.http.RetroFitGetHelper.Companion.PLAYER_STATUS
import com.ihad.geminidroid.http.RetroFitGetHelper.Companion.POWER_STATUS
import com.ihad.geminidroid.http.RetroFitGetHelper.Companion.VOLUME
import com.ihad.geminidroid.http.RetroFitJsonHelper
import com.ihad.geminidroid.keyboard.DreamKeyBoard
import com.ihad.geminidroid.widget.ListenerEditText
import com.ihad.geminidroid.widget.RemoteButton
import com.ihad.geminidroid.widget.SoftDpad
import java.util.*

class RemoteActivity : ProgressActivity(), TextToSpeech.OnInitListener {
    private val tag = javaClass.simpleName //"RemoteActivity"
    private lateinit var retrofitJsonHelper: RetroFitJsonHelper
    private lateinit var buttonVoice: RemoteButton
    private lateinit var buttonMute: RemoteButton
    private lateinit var buttonPlay: RemoteButton
    private lateinit var buttonPower: RemoteButton
    private lateinit var volumeBar: ProgressBar
    private var baseUrl: String? = null
    private var postUrl: String? = null
    private var enigma2Keymap: String? = null
    private var tts: TextToSpeech? = null

    private val viewModel: DreamboxViewModel by viewModels {
        DreamboxViewModelFactory((application as DreamboxApplication).repository, this)
    }
    private val launchVoiceActivity = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            val spokenText: String? =
                data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).let { results ->
                    results?.get(0)
                }
            Log.d(tag, "Spoken Text is: $spokenText")
            spokenText?.let { sendVoiceCom(it) }
        }
        // your operation...
    }
    private val recallProgressListener: UtteranceProgressListener =
        object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String) {
                Log.d(tag, "onStart")
                setVoiceButton(false)
            }

            override fun onError(utteranceId: String) {} // Do nothing.

            override fun onDone(utteranceId: String) {
                Log.d(tag, "onDone")
                setVoiceButton(true)
            }
        }

    fun setVoiceButton(enable: Boolean) {
        runOnUiThread {
            buttonVoice.isEnabled = enable
            if (enable) {
                buttonVoice.setImageResource(R.drawable.ic_baseline_mic_24)
            } else {
                buttonVoice.setImageResource(R.drawable.ic_baseline_mic_off_24)
            }
        }
    }

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(tag, "onCreate")
        super.onCreate(savedInstanceState)
        progressBar?.visibility  = View.INVISIBLE
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        val binding = ActivityRemoteBinding.inflate(layoutInflater)
        val extras = intent.extras
        setContentView(binding.root)

        baseUrl = extras?.getString("baseUrl")
        title = extras?.getString("serviceName")
        enigma2Keymap = extras?.getString("keymap")
        postUrl = "$baseUrl/jsonrpc"

        tts = TextToSpeech(this, this)

        retrofitJsonHelper = RetroFitJsonHelper(this)
        retrofitJsonHelper.setRetroFitJsonListener(getRetroFitJsonListener())

        viewModel.mute.observe(this, { setMute() })
        viewModel.volume.observe(this, { setVolume() })
        viewModel.player.observe(this, { setPlayer() })
        viewModel.state.observe(this, { setPlayerState() })
        viewModel.powerstate.observe(this, { setPowerState() })
        viewModel.startGetUpdate(baseUrl!!,
            arrayListOf(
                PLAYER,
                PLAYER_STATUS,
                POWER_STATUS,
                VOLUME,
                //CURRENT_SERVICE
            )
        )

        volumeBar = binding.VolumeBar
        buttonPower = binding.ButtonPower
        buttonMute = binding.ButtonMute
        buttonPlay = binding.ButtonPlay
        buttonVoice = binding.ButtonVoice

        binding.ButtonPower.setOnClickListener { setButtonListener("116") }
        binding.ButtonPower.setOnLongClickListener(getLongPressClickListener(), "116")
        binding.ButtonExit.setOnClickListener { setButtonListener("174") }
        binding.ButtonMute.setOnClickListener { setButtonListener("113") }
        binding.ButtonPlay.setOnClickListener { setButtonListener("164") } //207/164 play_pause
        binding.ButtonPlay.setOnLongClickListener(getLongPressClickListener(), "67", false)
        binding.ButtonRed.setOnClickListener { setButtonListener("398") }
        binding.ButtonRed.setOnLongClickListener(getLongPressClickListener(), "398")
        binding.ButtonGreen.setOnClickListener { setButtonListener("399") }
        binding.ButtonGreen.setOnLongClickListener(getLongPressClickListener(), "399")
        binding.ButtonYellow.setOnClickListener { setButtonListener("400") }
        binding.ButtonYellow.setOnLongClickListener(getLongPressClickListener(), "400")
        binding.ButtonBlue.setOnClickListener { setButtonListener("401") }
        binding.ButtonBlue.setOnLongClickListener(getLongPressClickListener(), "401")
        binding.keyboardText.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                // Fires right as the text is being changed (even supplies the range of text)
                Log.d(tag, "onTextChanged: s: $s start: $start before: $before count: $count")
                //editText.setText("")
                if(s.isNotEmpty()) {
                    Log.d(tag, "onTextChanged: cleaning: ${binding.keyboardText.text}")
                    //binding.keyboardText.setText("")
                    binding.keyboardText.text = null
                    Log.d(tag, "onTextChanged: cleaned: ${binding.keyboardText.text}")
                }
            }

            override fun beforeTextChanged(
                s: CharSequence, start: Int, count: Int,
                after: Int
            ) {
                // Fires right before text is changing
                Log.d(tag, "beforeTextChanged: chars: $s start: $start count: $count after: $after")

                if (s.isNotEmpty()) {
                    if (s.length > 1) {
                        for (i in s.indices) {
                            sendLinuxEvent(s[i].code)
                            //Log.d(tag, "beforeTextChanged: ascii: ${s[0].code}")
                        }
                    } else {
                        sendLinuxEvent(s[0].code)
                        //Log.d(tag, "beforeTextChanged: ascii: ${s[0].code}")
                    }
                }
                else {
                    Log.d(tag, "beforeTextChanged: EMPTY!")
                }
            }

            override fun afterTextChanged(s: Editable) {
                Log.d(tag, "afterTextChanged: $s")
            }

            fun sendLinuxEvent(asciiKey: Int) {
                val linuxEvent = DreamKeyBoard(asciiKey, enigma2Keymap!!)
                if (linuxEvent.hasKey) {
                    Log.d(
                        tag,
                        "sendLinuxEvent: asciiKey: $asciiKey event: ${linuxEvent.event} hasShift: ${linuxEvent.hasShift} hasAlt: ${linuxEvent.hasAlt} hasAltgr: ${linuxEvent.hasAltgr} hasCtrl: ${linuxEvent.hasCtrl}"
                    )
                    val jsonString = "{\"type\":\"key\", \"text\":\"${linuxEvent.event}\", \"shift\":${linuxEvent.hasShift}, \"ctrl\":${linuxEvent.hasCtrl}, \"alt\":${linuxEvent.hasAlt},  \"altgr\":${linuxEvent.hasAltgr} }"
                    postUrl?.let { retrofitJsonHelper.postJson(it, jsonString) }

                } else {
                    Log.d(
                        tag,
                        "sendLinuxEvent: asciiKey: $asciiKey has no Linux event for enigma2!"
                    )
                }
            }
        })
        binding.keyboardText.setOnEditorActionListener { _, actionId, event ->
            Log.d(tag, "OnEditorActionListener: $actionId event: $event")
            return@setOnEditorActionListener when (actionId) {
                EditorInfo.IME_ACTION_DONE -> {
                    Log.d(tag, "OnEditorActionListener: IME_ACTION_DONE: SEND RETURN!!")
                    val jsonString = "{\"type\":\"key\", \"text\":\"28\", \"shift\":false, \"ctrl\":false, \"alt\":false, \"altgr\":false}"
                    postUrl?.let { retrofitJsonHelper.postJson(it, jsonString) }
                    hideKeyboard()
                    binding.keyboardText.visibility = View.INVISIBLE
                    true
                }
                else -> {
                    Log.d(tag, "OnEditorActionListener: else: IME_ACTION: $actionId event: $event")
                    false
                }
            }
        }
        binding.keyboardText.setKeyImeChangeListener(object : ListenerEditText.KeyImeChange {
                override fun onKeyIme(keyCode: Int, event: KeyEvent?) {
                    // All key presses with the keyboard open will come through here!
                    // You could also bubble up the true/false if you wanted
                    // to disable propagation.
                    Log.d(tag, "onKeyIme: keyCode: $keyCode event: $event")
                    if (event!!.action == KeyEvent.ACTION_DOWN) {
                        when (keyCode) {
                            KeyEvent.KEYCODE_BACK -> {
                                Log.d(tag, "onKeyIme: KeyEvent.KEYCODE_BACK")
                                binding.keyboardText.visibility = View.INVISIBLE
                            }
                        }
                    }
                }
            })
        binding.ButtonKeyboard.setOnClickListener { binding.keyboardText.visibility = View.VISIBLE
            binding.keyboardText.requestFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(binding.keyboardText, InputMethodManager.SHOW_FORCED)
            //imm.toggleSoftInput(InputMethodManager.SHOW_FORCED,0)
            //Log.d(tag, "currentInputMethodSubtype: ${imm.}")
        }
        binding.ButtonVoice.setOnClickListener { openVoiceActivity() }
        binding.ButtonMenu.setOnClickListener { setButtonListener("139") }
        binding.ButtonAudio.setOnClickListener { setButtonListener("392") }
        binding.ButtonBouquet.setOnClickListener { setButtonListener("104") }
        binding.ButtonPvr.setOnClickListener { setButtonListener("366") }
        binding.DpadView.setDpadListener(getDefaultDpadListener())
    }

    override fun onInit(status: Int) {
        Log.d(tag, "onInit")
        tts!!.setOnUtteranceProgressListener(recallProgressListener)
        if (status == TextToSpeech.SUCCESS) {
            // set US English as language for tts
            val currentLocale = ConfigurationCompat.getLocales(resources.configuration)[0]
            //val result = tts!!.setLanguage(Locale.GERMANY)
            val result = tts!!.setLanguage(currentLocale)

            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS","The Language specified is not supported, fallback to Locale.US!")
                tts!!.language = Locale.US
            }
        } else {
            Log.e("TTS", "Initialization Failed!")
        }
    }

    override fun onDestroy() {
        Log.d(tag, "onDestroy")
        if (tts != null) {
            tts!!.stop()
            tts!!.shutdown()
        }
        viewModel.stopGetUpdate()
        super.onDestroy()
    }

    override fun onPause() {
        Log.d(tag, "onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(tag, "onStop")
        viewModel.stopGetUpdate()
        super.onStop()
    }

    override fun onRestart() {
        Log.d(tag, "onRestart")
        viewModel.startGetUpdate(baseUrl!!,
            arrayListOf(
                PLAYER,
                PLAYER_STATUS,
                POWER_STATUS,
                VOLUME
            )
        )
        super.onRestart()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val action: Int = event.action
        if (action == KeyEvent.ACTION_DOWN) {
            return when (val keyCode: Int = event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> {
                    Log.d(tag, "dispatchKeyEvent: KeyEvent.KEYCODE_VOLUME_UP")
                    val jsonString = "{\"type\":\"key\", \"text\":\"115\"}"
                    postUrl?.let { retrofitJsonHelper.postJson(it, jsonString) }
                    true

                }
                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    Log.d(tag, "dispatchKeyEvent: KeyEvent.KEYCODE_VOLUME_DOWN")
                    val jsonString = "{\"type\":\"key\", \"text\":\"114\"}"
                    postUrl?.let { retrofitJsonHelper.postJson(it, jsonString) }
                    true
                }
                KeyEvent.KEYCODE_DEL -> {
                    Log.d(tag, "dispatchKeyEvent: KeyEvent.KEYCODE_DEL")
                    val jsonString = "{\"type\":\"key\", \"text\":\"14\"}"
                    postUrl?.let { retrofitJsonHelper.postJson(it, jsonString) }
                    true
                }
                else -> {
                    Log.d(tag, "dispatchKeyEvent: keyCode: $keyCode KeyEvent: $event")
                    super.dispatchKeyEvent(event)
                }
            }
        } else {
            return super.dispatchKeyEvent(event)
        }
    }

    private fun openVoiceActivity() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.dreambox_voice_prombt))
        }
        launchVoiceActivity.launch(intent)
    }

    private fun setButtonListener(gpKey: String) {
        Log.d(tag,"You clicked on Button: $gpKey url: $postUrl")
        val jsonString = "{\"type\":\"key\", \"text\":\"${gpKey}\"}"
        postUrl?.let { retrofitJsonHelper.postJson(it, jsonString) }
    }

    private fun sendVoiceCom(com: String) {
        val currentLocale = ConfigurationCompat.getLocales(resources.configuration)[0].displayLanguage
        val jsonString = "{\"type\":\"voice\", \"text\":\"${com}\", \"lang\":\"${currentLocale}\"}"
        postUrl?.let { retrofitJsonHelper.postJson(it, jsonString) }
    }

    @Suppress("DEPRECATION")
    private fun getRetroFitJsonListener(): RetroFitJsonHelper.RetroFitJsonListener {
        return object : RetroFitJsonHelper.RetroFitJsonListener {
            override fun onJsonVoiceResponse(message: String) {
                Log.d(tag,"onJsonResponse: $message")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    tts!!.speak(message, TextToSpeech.QUEUE_FLUSH, null, "")
                } else {
                    tts!!.speak(message, TextToSpeech.QUEUE_FLUSH, null)
                }
            }
        }
    }

    private fun getDefaultDpadListener(): SoftDpad.DpadListener {
        return object : SoftDpad.DpadListener {
            override fun onDpadClick(gpKey: String, pressed: Boolean) {
                Log.d(tag,"You clicked on SoftDpad: $gpKey pressed: $gpKey url: $postUrl")
                val jsonString = "{\"type\":\"key\", \"text\":\"${gpKey}\"}"
                postUrl?.let { retrofitJsonHelper.postJson(it, jsonString) }
            }
            override fun onDpadLongClick(gpKey: String, pressed: Boolean) {
                Log.d(tag,"You clicked on SoftDpad: $gpKey Long pressed: $gpKey url: $postUrl")
                val jsonString = "{\"type\":\"key\", \"text\":\"${gpKey}\",\"long\":true}"
                postUrl?.let { retrofitJsonHelper.postJson(it, jsonString) }
            }
        }
    }

    private fun getLongPressClickListener(): RemoteButton.OnLongPressClickListener {
        return object : RemoteButton.OnLongPressClickListener {
            override fun onLongPressClick(gpKey: String, sendLong: Boolean) {
                Log.d(tag, "You got Long Press Click: pressed: $gpKey url: $postUrl")
                val jsonString = "{\"type\":\"key\", \"text\":\"${gpKey}\",\"long\":${sendLong}}"
                postUrl?.let { retrofitJsonHelper.postJson(it, jsonString) }
            }
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        if (imm.isAcceptingText) {
            Log.d(tag, "Software Keyboard was shown")
            //imm.toggleSoftInputFromWindow(editText.applicationWindowToken, InputMethodManager.HIDE_IMPLICIT_ONLY, 0)
            imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0)
        } else {
            Log.d(tag, "Software Keyboard was not shown")
        }
    }

    private fun setMute() {
        Log.d(tag,"update mute state: ${viewModel.mute.value} ...!")
        if(viewModel.mute.value == true) {
            buttonMute.setImageResource(R.drawable.ic_volume_off_24)
        }
        else {
            buttonMute.setImageResource(R.drawable.ic_volume_on_24)
        }
    }

    private fun setVolume() {
        Log.d(tag,"update Volume state: ${viewModel.volume.value} ...!")
        volumeBar.progress = viewModel.volume.value!!
    }

    private fun setPlayer() {
        when (viewModel.player.value) {
            PICPLAYER.id -> {
                Log.d(tag,"update Player state: ${PICPLAYER.playerName}")
            }
            MOVIPLAYER.id -> {
                    Log.d(tag,"update Player state: ${MOVIPLAYER.playerName}")
            }
            SOUNDPLAYER.id -> {
                    Log.d(tag,"update Player state: ${SOUNDPLAYER.playerName}")
            }
            WEBBROWSER.id -> {
                    Log.d(tag,"update Player state: ${WEBBROWSER.playerName}")
            }
            PDFVIEW.id -> {
                    Log.d(tag,"update Player state: ${PDFVIEW.playerName}")
            }
            else -> {
                    Log.d(tag,"update Player state: ${IDLE.playerName}")
            }
        }
    }

    private fun setPlayerState() {
        when (viewModel.state.value) {
            "play" -> {
                buttonPlay.setImageResource(R.drawable.ic_baseline_pause_24)
            }
            "pause" -> {
                buttonPlay.setImageResource(R.drawable.ic_baseline_play_arrow_24)
            }
            else -> {
                buttonPlay.setImageResource(R.drawable.ic_play_pause_24)
            }
        }
    }

    private fun setPowerState() {
        Log.d(tag,"update Power State state: ${viewModel.powerstate.value} ...!")
        when (viewModel.powerstate.value) {
            "off" -> {
                buttonPower.setBackgroundResource(R.drawable.button_key_power_off)
            }
            "on" -> {
                buttonPower.setBackgroundResource(R.drawable.button_key_power_on)
            }
            else -> {
                buttonPower.setBackgroundResource(R.drawable.button_key_grey)
            }
        }
    }

/*
    private fun targetNotImplemented(target: String) {
        Log.d(tag,"\"${target}\" is not implemented yet!")
        //Toast.makeText(applicationContext, "$target is not implemented yet!", Toast.LENGTH_LONG).show()
    }

 */

}

