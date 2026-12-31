package com.ihad.geminidroid.timer

import android.os.CountDownTimer

internal class TimeoutTimer(private val mOnTimeoutListener: OnTimeoutListener, milliseconds: Long) {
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
                mOnTimeoutListener.onTimeout()
            }
        }
    }

    internal interface OnTimeoutListener {
        fun onTimeout()
    }

    init {
        timer = createTimer(milliseconds)
    }
}
