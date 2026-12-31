package com.ihad.geminidroid

import android.annotation.SuppressLint
import android.app.ActionBar
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.IntRange
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.ihad.geminidroid.dao.Dreambox
import com.ihad.geminidroid.dao.DreamboxApplication
import com.ihad.geminidroid.databinding.ActivityMainBinding

class MainActivity : ProgressActivity() {
    private val tag = javaClass.simpleName //"MainActivity"
    private lateinit var recyclerView: RecyclerView
    private lateinit var scanButton: MenuItem
    private lateinit var swipeContainer: SwipeRefreshLayout

    val addEntityActivity =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intentData: Intent? = result.data
                var host = ""
                var name = ""
                var dns = false
                var target = false
                var port = 0

                intentData?.getStringExtra(EntityActivity.EXTRA_NAME_REPLY)?.let { reply ->
                    name = reply
                }

                intentData?.getStringExtra(EntityActivity.EXTRA_HOST_REPLY)?.let { reply ->
                    host = reply
                }

                intentData?.getStringExtra(EntityActivity.EXTRA_DNS_HOST_REPLY)?.let { reply ->
                    dns = reply.toBoolean()
                }

                intentData?.getStringExtra(EntityActivity.EXTRA_PORT_REPLY)?.let { reply ->
                    port = reply.toInt()
                }

                intentData?.getStringExtra(EntityActivity.EXTRA_TARGET_REPLY)?.let { reply ->
                    target = reply.toBoolean()
                }

                val box: Dreambox = if (dns) {
                    Dreambox(name, "127.0.0.1", port, host, target)

                } else {
                    Dreambox(name, host, port, "", target)
                }

                if (target) {
                    viewModel.noTargetToAll()
                }
                viewModel.insert(box)

                Log.d(tag, "name: $name host: $host port: $port dns: $dns target: $target")
            }
        }

    val editEntityActivity =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intentData: Intent? = result.data

                var host = ""
                var name = ""
                var dns = false
                var target = false
                var remove = false
                var port = 0
                var id = 0L

                intentData?.getStringExtra(EntityActivity.EXTRA_ID_REPLY)?.let { reply ->
                    id = reply.toLong()
                    Log.d(tag, "launchEditDreamboxActivity: reply: $reply")
                }

                intentData?.getStringExtra(EntityActivity.EXTRA_NAME_REPLY)?.let { reply ->
                    name = reply
                }

                intentData?.getStringExtra(EntityActivity.EXTRA_HOST_REPLY)?.let { reply ->
                    host = reply
                }
                intentData?.getStringExtra(EntityActivity.EXTRA_DNS_HOST_REPLY)?.let { reply ->
                    dns = reply.toBoolean()
                }
                intentData?.getStringExtra(EntityActivity.EXTRA_PORT_REPLY)?.let { reply ->
                    port = reply.toInt()
                }

                intentData?.getStringExtra(EntityActivity.EXTRA_REMOVE_REPLY)?.let { reply ->
                    remove = reply.toBoolean()
                }

                intentData?.getStringExtra(EntityActivity.EXTRA_TARGET_REPLY)?.let { reply ->
                    target = reply.toBoolean()
                }

                Log.d(tag, "launchEditDreamboxActivity: id: $id")

                if (remove) {
                    Log.d(tag, "launchEditDreamboxActivity: id: $id")
                    viewModel.deleteDreamboxById(id)
                }
                else {
                    val box: Dreambox = if (dns) {
                        Dreambox(name, "127.0.0.1", port, host, target, id)
                    } else {
                        Dreambox(name, host, port, "", target, id)
                    }

                    if (target) {
                        viewModel.noTargetToAll()
                    }
                    viewModel.update(box)
                    Log.d(tag, "name: $name host: $host port: $port dns: $dns target: $target")
                }
            }
            // your operation...
        }

    private val viewModel: DreamboxViewModel by viewModels {
        DreamboxViewModelFactory((application as DreamboxApplication).repository, this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannels()

        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val fab = binding.fab
        fab.setOnClickListener {
            Log.d(tag,"fab pressed")
            val intent = Intent(this@MainActivity, EntityActivity::class.java)
            addEntityActivity.launch(intent)
        }

        swipeContainer = binding.swipeContainer
        // Setup refresh listener which triggers new data loading
        swipeContainer.setOnRefreshListener {
            // Your code to refresh the list here.
            // Make sure you call swipeContainer.setRefreshing(false)
            // once the network request has completed successfully.
            rescan()
        }

        progressBar?.visibility = View.INVISIBLE
        initTitleLayout()

        recyclerView = binding.recyclerView
        // Sets the LinearLayoutManager of the recyclerview
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = DreamboxAdapter(this)

        when (getConnectionType(this)){
            1 -> {
                Log.d(tag,"getConnectionType: TRANSPORT_CELLULAR")
            }
            2 -> {
                Log.d(tag,"getConnectionType: TRANSPORT_WIFI")
            }
            3 -> {
                Log.d(tag,"getConnectionType: TRANSPORT_VPN")
            }
            else -> {
                val intent = Intent("android.settings.WIFI_SETTINGS")
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                Log.d(tag,"getConnectionType: can not get ConnectionType!")
            }
        }

        viewModel.geminiServices.observe(this, { newServices ->
            Log.d(tag,"newServices: $newServices")
            (recyclerView.adapter as DreamboxAdapter).setItems(newServices)
        })

        viewModel.timeout.observe(this, { timeout ->
            showScanIcon(timeout)
            if (timeout) {
                swipeContainer.isRefreshing = !timeout
            }
        })

        viewModel.allDreamboxes.observe(this, { newUserServices ->
            Log.d(tag,"newDreamboxes: $newUserServices")
            (recyclerView.adapter as DreamboxAdapter).setUserItems(newUserServices)
        })

        when (intent?.action) {
            Intent.ACTION_SEND, Intent.ACTION_SEND_MULTIPLE, Intent.ACTION_MAIN -> {
                (recyclerView.adapter as DreamboxAdapter).setIntent(intent)
            }
            else -> {
                // Handle other intents, such as being started from the home screen
                Log.e(tag,"Handle other intents")
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        when (intent?.action) {
            Intent.ACTION_SEND, Intent.ACTION_SEND_MULTIPLE, Intent.ACTION_MAIN -> {
                (recyclerView.adapter as? DreamboxAdapter)?.setIntent(intent)
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.layout_menu, menu)

        scanButton = menu.findItem(R.id.action_scan_layout)
        scanButton.isEnabled = false

        return true
    }

    private fun showScanIcon(timeout: Boolean) {
        if (!this::scanButton.isInitialized)
            return
        scanButton.isEnabled = timeout
        swipeContainer.isRefreshing = !timeout
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle item selection
        return when (item.itemId) {
            R.id.action_scan_layout -> {
                viewModel.rescan()
                //Toast.makeText(this, "rescanning network...", Toast.LENGTH_LONG).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    @Suppress("DEPRECATION")
    @IntRange(from=0,to=3)
    private fun getConnectionType(context: Context): Int {
        var result = 0 // Returns connection type. 0: none; 1: mobile data; 2: wifi
        val conManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager?
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            conManager?.run {
                conManager.getNetworkCapabilities(conManager.activeNetwork)?.run {
                    when {
                        hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                            result = 2
                        }
                        hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                            result = 1
                        }
                        hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> {
                            result = 3
                        }
                    }
                }
            }
        } else {
            conManager?.run {
                conManager.activeNetworkInfo?.run {
                    when (type) {
                        ConnectivityManager.TYPE_WIFI -> {
                            result = 2
                        }
                        ConnectivityManager.TYPE_MOBILE -> {
                            result = 1
                        }
                        ConnectivityManager.TYPE_VPN -> {
                            result = 3
                        }
                    }
                }
            }
        }
        return result
    }

    fun rescan() {
        viewModel.rescan()
    }

    @Suppress("DEPRECATION")
    @SuppressLint("WrongConstant")
    private fun initTitleLayout() {
        val tv = TextView(this)
        val typeface = ResourcesCompat.getFont(this, R.font.captpod)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            tv.setTextColor(resources.getColor(R.color.white, null))
        }
        else {
            tv.setTextColor(resources.getColor(R.color.white))
        }

        tv.typeface = typeface
        tv.text = getString(R.string.app_name)
        tv.textSize = 55f
        tv.textScaleX = 0.55f
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            tv.letterSpacing = 0.08f
        }
        supportActionBar!!.displayOptions = ActionBar.DISPLAY_SHOW_CUSTOM
        supportActionBar!!.customView = tv
    }

/*
    fun uploadFiles(postUrl: String, intent: Intent) {
        this.viewModel.uploadFiles(postUrl, intent)
    }

 */
}

