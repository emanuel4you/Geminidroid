package com.ihad.geminidroid

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import com.ihad.geminidroid.databinding.ActivityProgressBinding


open class ProgressActivity : AppCompatActivity() {
    private val channelId = "Progress Notification"
    var progressBar: ProgressBar? = null

    override fun setContentView(view: View?) {
        init().addView(view)
    }

    override fun setContentView(layoutResID: Int) {
        layoutInflater.inflate(layoutResID, init(), true)
    }

    override fun setContentView(view: View?, params: ViewGroup.LayoutParams?) {
        init().addView(view, params)
    }

    fun createNotificationChannels(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel1 = NotificationChannel(
                channelId,
                "Progress Notification",
                //IMPORTANCE_HIGH = shows a notification as peek notification.
                //IMPORTANCE_LOW = shows the notification in the status bar.
                NotificationManager.IMPORTANCE_HIGH
            )
            channel1.description = "Progress Notification Channel"
            val manager = getSystemService(
                NotificationManager::class.java
            )
            manager.createNotificationChannel(channel1)
        }
    }

    private fun init(): ViewGroup {
        val binding = ActivityProgressBinding.inflate(layoutInflater)
        super.setContentView(binding.root)
        progressBar = binding.activityBar
        return binding.activityFrame
    }
}