package com.ihad.geminidroid

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.lifecycle.*
import com.ihad.geminidroid.DreamboxViewModel.Companion.Player.*
import com.ihad.geminidroid.dao.Dreambox
import com.ihad.geminidroid.dao.DreamboxRepository
import com.ihad.geminidroid.http.*
import com.ihad.geminidroid.timer.UpdateTimer
import kotlinx.coroutines.launch

class DreamboxViewModel(private val repository: DreamboxRepository, applicationContext: Context) :
    UpdateTimer.OnUpdateTimerListener,
    ViewModel() {

    private val tag = javaClass.simpleName //"MainViewModel"
    // Get application context
    @SuppressLint("StaticFieldLeak")
    private val context: Context = applicationContext
    private val _geminiServices = MutableLiveData<List<GeminiServiceInfo>>()
    private val _allDreamboxes: LiveData<List<Dreambox>> = repository.allDreamboxes.asLiveData()
    private val _timeout = MutableLiveData<Boolean>()
    private val _mute = MutableLiveData<Boolean>()
    private val _volume = MutableLiveData<Int>()
    private val _player = MutableLiveData<Int>()
    private val _state = MutableLiveData<String>()
    private val _length = MutableLiveData<Int>()
    private val _position = MutableLiveData<Int>()
    private val _count = MutableLiveData<String>()
    private val _powerstate = MutableLiveData<String>()

    private val retroFitGetHelper = RetroFitGetHelper()

    private var baseUrl = ""
    private var getList: ArrayList<String>? = null
    private val updateTimer by lazy { UpdateTimer(this, 1000L) }

    companion object {
        enum class Player(val id: Int, val playerName: String) {
            IDLE(0,""),
            PICPLAYER(1,"PicPlayer"),
            MOVIPLAYER(2,"MoviePlayer"),
            SOUNDPLAYER(3,"SoundPlayer"),
            WEBBROWSER(4,"WebBrowser"),
            PDFVIEW(5,"PdfViewer"),
        }
    }

    val geminiServices: MutableLiveData<List<GeminiServiceInfo>>
        get() = this._geminiServices

    val timeout: MutableLiveData<Boolean>
        get() = this._timeout

    val mute: MutableLiveData<Boolean>
        get() = this._mute

    val volume: MutableLiveData<Int>
        get() = this._volume

    val player: MutableLiveData<Int>
        get() = this._player

    val state: MutableLiveData<String>
        get() = this._state
/*
    val length: MutableLiveData<Int>
        get() = this._length

    val position: MutableLiveData<Int>
        get() = this._position
*/
    val count: MutableLiveData<String>
        get() = this._count

    val powerstate: MutableLiveData<String>
        get() = this._powerstate

    val allDreamboxes: LiveData<List<Dreambox>>
        get() = this._allDreamboxes

    private val nsdHelper: NsdHelper = object : NsdHelper(context) {
        override fun onNsdServiceResolved(service: GeminiServiceInfo) {
            // A new network service is available
            Log.d(tag, "add service: $service")
            _geminiServices.postValue(geminiServices)
        }

        override fun onTimeout() {
            Log.d(tag, "onNsdDiscoveryTimeout: stopDiscovery()")
            stopDiscovery()
            _timeout.postValue(true)
        }

        override fun onNsdServiceLost(service: GeminiServiceInfo) {
            // A network service is no longer available
            Log.d(tag, "lost service: $service")
            _geminiServices.postValue(geminiServices)
        }
    }

    // Block that is run when the view model is created
    init {
        // set MutableLiveData
        _timeout.postValue(false)
        _mute.postValue(false)
        _volume.postValue(0)
        _player.postValue(IDLE.id)
        _state.postValue("none")
        _length.postValue(0)
        _position.postValue(0)
        _count.postValue("0/0")
        _powerstate.postValue("none")

        // Initialize DNS-SD service discovery
        nsdHelper.initializeNsd()
        // Start looking for available audio channels in the network
        nsdHelper.discoverServices()

        retroFitGetHelper.setRetroFitGetListener(getRetroFitGetListener())
    }

    // Called when the view model is destroyed
    override fun onCleared() {
        nsdHelper.stopDiscovery()
        Log.d(tag, "onCleared called")
        super.onCleared()
    }

    fun rescan() {
        _timeout.postValue(false)
        nsdHelper.discoverServices()
    }

    fun startGetUpdate(url: String, urls: ArrayList<String>) {
        baseUrl = url
        getList = urls
        if (updateTimer.isTicking) {
            updateTimer.cancel()
        }
        retroFitGetHelper.get(url, urls)
        updateTimer.start()
    }

    fun stopGetUpdate() {
        updateTimer.cancel()
    }

    override fun onUpdateTimeout() {
        //Log.d(tag, "onUpdateTimeout")
        getList?.let { retroFitGetHelper.get(baseUrl, it) }
        updateTimer.start()
    }

    private fun getRetroFitGetListener(): RetroFitGetHelper.RetroFitGetListener {
        return object : RetroFitGetHelper.RetroFitGetListener {
            override fun onVolumeResponse(volume: Int, mute: Boolean) {
                //Log.d(tag, "onVolumeResponse")
                if (volume != _volume.value) {
                    _volume.postValue(volume)
                    Log.d(tag, "onVolumeResponse new value for Volume: $volume")
                }
                /*
                else {
                    Log.d(tag, "onVolumeResponse no new value for Volume: $volume")
                }
                 */
                if (mute != _mute.value) {
                    _mute.postValue(mute)
                    Log.d(tag, "onVolumeResponse new value for Mute: $mute")
                }
                /*
                else {
                    Log.d(tag, "onVolumeResponse no new value for Volume: $volume")
                }
                */
            }

            override fun onPlayerResponse(player: String) {
                Log.d(tag, "onPlayerResponse Player: $player")
                val playerId = when (player) {
                    PICPLAYER.playerName -> {
                        PICPLAYER.id
                    }
                    MOVIPLAYER.playerName -> {
                        MOVIPLAYER.id
                    }
                    SOUNDPLAYER.playerName -> {
                        SOUNDPLAYER.id
                    }
                    WEBBROWSER.playerName -> {
                        WEBBROWSER.id
                    }
                    PDFVIEW.playerName -> {
                        PDFVIEW.id
                    }
                    else -> {
                        IDLE.id
                    }
                }
                Log.d(tag, "onPlayerResponse playerId: $playerId")
            }

            override fun onPlayerStatusResponse(length: Int, position: Int, state: String, count: String) {
                Log.d(tag, "onPlayerResponse PlayerStatus: length: $length, position: $position, state: $state, count: $count")
                if (length != _length.value) {
                    _length.postValue(length)
                }
                if (position != _position.value) {
                    _position.postValue(position)
                }
                if (state != _state.value) {
                    _state.postValue(state)
                }
                if (count != _count.value) {
                    _count.postValue(count)
                }
            }

            override fun onPowerStatusResponse(powerState: String) {
                Log.d(tag, "onPowerStatusResponse PowerStatus: $powerState")
                if (powerState != _powerstate.value) {
                    _powerstate.postValue(powerState)
                }
            }
            override fun onCurrentServiceResponse(name: String, type: Int, epgNowDuration: Int, epgNowTitle: String, epgStartTime: String, epgEndTime: String)
            {
                Log.d(tag, "onCurrentServiceResponse")
                Log.d(tag, "onCurrentServiceResponse name: $name, type: $type, epgNowDuration: $epgNowDuration, epgNowTitle: $epgNowTitle, epgStartTime: $epgStartTime, epgEndTime: $epgEndTime")
            }
        }
    }

    fun insert(dreambox: Dreambox) = viewModelScope.launch {
        repository.insert(dreambox)
    }

    fun update(dreambox: Dreambox) = viewModelScope.launch {
        repository.update(dreambox)
    }

    fun deleteDreamboxById(id: Long) = viewModelScope.launch {
        repository.deleteDreamboxById(id)
    }

    fun noTargetToAll() = viewModelScope.launch {
        repository.noTargetToAll()
    }
}

class DreamboxViewModelFactory(private val repository: DreamboxRepository, private val applicationContext: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DreamboxViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DreamboxViewModel(repository, applicationContext) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
        }
}


