package com.ihad.geminidroid

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ihad.geminidroid.databinding.ActivityEntityBinding
import java.util.regex.Pattern

class EntityActivity  : AppCompatActivity() {
    private val tag = javaClass.simpleName
    private val partialIpAddress: Pattern = Pattern.compile(PAT_IPV4_ADDRESS)
    private val partialIpv6Address: Pattern = Pattern.compile(PAT_IPV6_ADDRESS)
    private val partialDnsAddress: Pattern = Pattern.compile(PAT_DNS_ADDRESS)

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityEntityBinding.inflate(layoutInflater)
            setContentView(binding.root)

        val editName = binding.editName
        val editHost = binding.editHost
        val editPort = binding.editPort
        val defaultSwitch = binding.switchDefault
        val buttonSave = binding.buttonSave
        val buttonDelete = binding.buttonDelete
        val extras = intent.extras
        var defaultDreambox = false
        var id = ""

        extras?.getString("id")?.let { reply ->
            id = reply
            Log.d(tag, "id: $id")
        }
        extras?.getString("name")?.let { reply ->
            editName.setText(reply) //reply
        }
        extras?.getString("host")?.let { reply ->
            editHost.setText(reply)
        }
        extras?.getString("port")?.let { reply ->
            editPort.setText(reply)
        }
        extras?.getString("target")?.let { reply ->
            Log.d(tag, "target: $reply")
            defaultDreambox = reply.toBoolean()
            defaultSwitch.isChecked = reply.toBoolean()
        }

        if (id == "") {
            title = getString(R.string.add_new_dreambox_profile)
                buttonDelete.visibility = View.INVISIBLE
        }
        else {
            title = getString(R.string.edit_dreambox_profile)
        }
        val ip = editHost.text.toString()

        buttonSave.setOnClickListener noValidHost@ {
            val replyIntent = Intent()
            if (TextUtils.isEmpty(editName.text)) {
                Log.d(tag, "button.setOnClickListener: TextUtils.isEmpty(editNameView.text)")
                setResult(Activity.RESULT_CANCELED, replyIntent)
            } else {
                //Log.d(tag, "button.setOnClickListener: else")
                val host = editHost.text.toString()
                Log.d(tag, "button.setOnClickListener: host: $host")
                if(partialIpAddress.matcher(host).matches() ||
                    partialIpv6Address.matcher(host).matches()) {
                    Log.d(tag, "button.setOnClickListener: ipv4/ipv6")
                    replyIntent.putExtra(EXTRA_HOST_REPLY, host)
                } else if(partialDnsAddress.matcher(host).matches()) {
                    Log.d(tag, "button.setOnClickListener: dns")
                    replyIntent.putExtra(EXTRA_HOST_REPLY, host)
                    replyIntent.putExtra(EXTRA_DNS_HOST_REPLY, "true")
                } else {
                    Log.d(tag, "button.setOnClickListener: host ist else")
                    MaterialAlertDialogBuilder(this)
                        .setTitle(getString(R.string.error))
                        .setMessage(getString(R.string.no_valid_address, host))
                        .setPositiveButton(R.string.ok) { _, _ -> }
                        .show()

                    editHost.setText(ip)
                    return@noValidHost
                }

                val port = editPort.text.toString()
                if (port != "") {
                    replyIntent.putExtra(EXTRA_PORT_REPLY, port)
                } else {
                    replyIntent.putExtra(EXTRA_PORT_REPLY, "0")
                }

                val name = editName.text.toString()
                replyIntent.putExtra(EXTRA_NAME_REPLY, name)
                replyIntent.putExtra(EXTRA_ID_REPLY, id)
                replyIntent.putExtra(EXTRA_TARGET_REPLY, defaultDreambox.toString())
                setResult(Activity.RESULT_OK, replyIntent)
            }
            finish()
        }

        buttonDelete.setOnClickListener {
            val replyIntent = Intent()
            replyIntent.putExtra(EXTRA_ID_REPLY, id)
            replyIntent.putExtra(EXTRA_REMOVE_REPLY, "true")
            setResult(Activity.RESULT_OK, replyIntent)
            finish()
        }

        defaultSwitch.setOnCheckedChangeListener { _, isChecked ->
            defaultDreambox = isChecked
        }

        editHost.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                // Fires right as the text is being changed (even supplies the range of text)
                Log.d(tag, "onTextChanged: s: $s start: $start before: $before count: $count")
                //editText.setText("")
                if (s.isNotEmpty()) {
                    Log.d(tag, "onTextChanged: s.isNotEmpty()")

                    if(partialIpAddress.matcher(s).matches() || partialIpv6Address.matcher(s).matches() || partialDnsAddress.matcher(s).matches()){
                        Log.d(tag, "onTextChanged: s is valid ip")
                        buttonSave.isEnabled = true
                    } else {
                        Log.d(tag, "onTextChanged: s no is valid ip")
                        buttonSave.isEnabled = false
                    }
                    //Log.d(tag, "InetAddress: "+InetAddress.getByName(s.toString()).toString())
                }
            }

            override fun beforeTextChanged(
                s: CharSequence, start: Int, count: Int,
                after: Int
            ) {
                // Fires right before text is changing
                Log.d(tag, "beforeTextChanged: chars: $s start: $start count: $count after: $after")
                if (s.isNotEmpty()) {
                    Log.d(tag, "beforeTextChanged: s.isNotEmpty()")
                } else {
                    Log.d(tag, "beforeTextChanged: !s.isNotEmpty()")
                }
            }

            override fun afterTextChanged(s: Editable) {
                Log.d(tag, "afterTextChanged: $s")
            }
        })

        editPort.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                // Fires right as the text is being changed (even supplies the range of text)
                Log.d(tag, "onTextChanged: s: $s start: $start before: $before count: $count")
                //editText.setText("")
                if (s.isNotEmpty()) {
                    if (s.toString().toInt() in 0..65535)  {
                        Log.d(tag, "port in range of 0..65535")
                    }
                    else {
                        Log.d(tag, "port out of range 0..65535")
                        editPort.setText(getString(R.string.default_port))
                    }
                    Log.d(tag, "onTextChanged: s.isNotEmpty()")
                }
                else {
                    Log.d(tag, "port is empty")
                    //editPort.setText("9190")
                }
            }

            override fun beforeTextChanged(
                s: CharSequence, start: Int, count: Int,
                after: Int
            ) {
                // Fires right before text is changing
                Log.d(tag, "beforeTextChanged: chars: $s start: $start count: $count after: $after")
                if (s.isNotEmpty()) {
                    Log.d(tag, "beforeTextChanged: s.isNotEmpty()")
                } else {
                    Log.d(tag, "beforeTextChanged: !s.isNotEmpty()")
                }
            }

            override fun afterTextChanged(s: Editable) {
                Log.d(tag, "afterTextChanged: $s")

            }
        })

    }

    companion object {
        const val EXTRA_ID_REPLY = "com.ihad.geminidroid.dreambox_db.ID_REPLY"
        const val EXTRA_NAME_REPLY = "com.ihad.geminidroid.dreambox_db.NAME_REPLY"
        const val EXTRA_HOST_REPLY = "com.ihad.geminidroid.dreambox_db.HOST_REPLY"
        const val EXTRA_DNS_HOST_REPLY = "com.ihad.geminidroid.dreambox_db.DNS_HOST_REPLY"
        const val EXTRA_PORT_REPLY = "com.ihad.geminidroid.dreambox_db.PORT_REPLY"
        const val EXTRA_REMOVE_REPLY = "com.ihad.geminidroid.dreambox_db.REMOVE_REPLY"
        const val EXTRA_TARGET_REPLY = "com.ihad.geminidroid.dreambox_db.TARGET_REPLY"

        const val PAT_IPV4_ADDRESS = "^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
        const val PAT_IPV6_ADDRESS = "^(?:[A-Fa-f0-9]{1,4}:){7}[A-Fa-f0-9]{1,4}$"
        const val PAT_DNS_ADDRESS = "^(([a-zA-Z0-9]|[a-zA-Z0-9][a-zA-Z0-9\\-]*[a-zA-Z0-9])\\.)*([A-Za-z0-9]|[A-Za-z0-9][A-Za-z0-9\\-]*[A-Za-z0-9])$"

    }
}
