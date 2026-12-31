package com.ihad.geminidroid.timer

import android.os.CountDownTimer

internal class UpdateTimer(private val mOnUpdateTimerListener: OnUpdateTimerListener, milliseconds: Long) {
    private var timer: CountDownTimer?
    private var _isTicking: Boolean = false

    val isTicking: Boolean
        get() = this._isTicking

    fun start() {
        _isTicking = true
        timer!!.start()
    }

    fun cancel() {
        timer!!.cancel()
        _isTicking = false
    }

    fun reset() {
        timer!!.cancel()
        timer!!.start()
    }
/*
    fun timeout(milliseconds: Long) {
        timer!!.cancel()
        timer = null
        timer = createTimer(milliseconds)
    }

 */
    private fun createTimer(milliseconds: Long): CountDownTimer {
        return object : CountDownTimer(milliseconds, milliseconds) {
            override fun onTick(millisUntilFinished: Long) {}
            override fun onFinish() {
                _isTicking = false
                mOnUpdateTimerListener.onUpdateTimeout()
            }
        }
    }

    internal interface OnUpdateTimerListener {
        fun onUpdateTimeout()
    }

    init {
        timer = createTimer(milliseconds)
    }
}
