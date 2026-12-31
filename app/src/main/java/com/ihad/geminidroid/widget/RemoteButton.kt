package com.ihad.geminidroid.widget

import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.content.Context
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.SoundEffectConstants
import com.ihad.geminidroid.timer.TimeoutTimer

class RemoteButton(context: Context, attrs: AttributeSet?) : TimeoutTimer.OnTimeoutListener, androidx.appcompat.widget.AppCompatImageView(context, attrs) {
    private val tag = javaClass.simpleName //"RemoteButton"
    private val shortPressTimer by lazy { TimeoutTimer(this,500L) }
    private var listener: OnLongPressClickListener? = null
    private var key: String = ""
    private var sendLong = false

    interface OnLongPressClickListener {
        /**
         * Called when a view has been clicked.
         *
         * @param gpKey The view that was long clicked.
         */
        fun onLongPressClick(gpKey: String, sendLong: Boolean = true)
    }

    fun setOnLongClickListener(listener: OnLongPressClickListener, gpKey: String, sendLong: Boolean = true) {
        this.key = gpKey
        this.listener = listener
        this.sendLong = sendLong
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN ->  {
                handleActionDown()
                //Log.d(tag,"MotionEvent.ACTION_DOWN")
                return true
            }

            MotionEvent.ACTION_UP -> {
                //Log.d(tag,"MotionEvent.ACTION_UP")
                handleActionUp()
                return true
            }
        }
        return false
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    private fun handleActionDown() {
        if (listener != null) {
            shortPressTimer.start()
        }
        super.setPressed(true)
        vibrate()

        val mBackgroundDrawable = background
        if (mBackgroundDrawable is StateListDrawable) {
            mBackgroundDrawable.state = intArrayOf(android.R.attr.state_pressed)

        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && mBackgroundDrawable is RippleDrawable) {
            mBackgroundDrawable.state =
                intArrayOf(android.R.attr.state_enabled, android.R.attr.state_pressed)
            mBackgroundDrawable.setHotspot(
                (measuredWidth / 2).toFloat(),
                (measuredHeight / 2).toFloat()
            )
            mBackgroundDrawable.setVisible(true, true)
        }

    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    private fun handleActionUp() {
        super.setPressed(false)
        if (listener != null) {
            if (shortPressTimer.isTicking) {
                Log.d(tag,"handleActionUp: short Press")
                shortPressTimer.cancel()
                super.callOnClick()
            }
            else {
                Log.d(tag,"handleActionUp: long Press")
                listener?.onLongPressClick(this.key, this.sendLong)
            }
        } else {
            Log.d(tag,"handleActionUp: short Press")
            super.callOnClick()
        }

        val mBackgroundDrawable = background
        if (mBackgroundDrawable is StateListDrawable) {
            mBackgroundDrawable.state = intArrayOf(android.R.attr.state_empty)

        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && mBackgroundDrawable is RippleDrawable) {
            mBackgroundDrawable.state = intArrayOf(android.R.attr.state_empty)
            mBackgroundDrawable.setHotspot(
                (measuredWidth / 2).toFloat(),
                (measuredHeight / 2).toFloat()
            )
            mBackgroundDrawable.setVisible(true, true)
        }
    }

    private fun playSound() {
        playSoundEffect(SoundEffectConstants.CLICK)
    }


    @Suppress("DEPRECATION")
    private fun vibrate() {
        val vibrator: Vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } else {
            vibrator.vibrate(10)
        }
        playSound()
    }

    override fun onTimeout() {
        Log.d(tag,"onTimeout()")
        vibrate()
    }
}