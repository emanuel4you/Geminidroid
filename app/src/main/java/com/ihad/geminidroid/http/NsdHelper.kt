package com.ihad.geminidroid.http

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.util.Log
import com.ihad.geminidroid.timer.TimeoutTimer
import java.util.*
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.collections.ArrayList

@Suppress("LeakingThis")
abstract class NsdHelper(private val context: Context)  : TimeoutTimer.OnTimeoutListener {
    private val tag = javaClass.simpleName //"NsdHelper"

    // Declare DNS-SD related variables for service discovery
    private val nsdManager: NsdManager? by lazy { context.getSystemService(Context.NSD_SERVICE) as NsdManager? }
    private var discoveryListener: NsdManager.DiscoveryListener? = null
    private var resolveListener: NsdManager.ResolveListener? = null
    private var resolveListenerBusy = AtomicBoolean(false)
    private var pendingGeminiServices = ConcurrentLinkedQueue<GeminiServiceInfo>()
    private var resolvedGeminiServices: MutableList<GeminiServiceInfo>
        = Collections.synchronizedList(ArrayList<GeminiServiceInfo>())

    private var discoveryTimeout: Long = 5000
    private val discoveryTimer by lazy { TimeoutTimer(this, discoveryTimeout) }

    companion object {
        // Type of services to look for
        const val NSD_SERVICE_TYPE: String = "_geminireceive._tcp."
        //const val NSD_SERVICE_TYPE: String = "_xbmc-jsonrpc-h._tcp."

        // Services' Names must start with this
        //const val NSD_SERVICE_NAME: String = "dm920"

        // Services' service port
        //const val NSD_SERVICE_PORT: Int = 9090
    }

    val geminiServices: List<GeminiServiceInfo>
    get() = this.resolvedGeminiServices

    // Initialize Listeners
    fun initializeNsd() {
        // Initialize only resolve listener
        initializeResolveListener()
    }

    // Instantiate DNS-SD discovery listener
    // used to discover available Sonata audio servers on the same network
    private fun initializeDiscoveryListener() {

        // Instantiate a new DiscoveryListener
        discoveryListener = object : NsdManager.DiscoveryListener {

            override fun onDiscoveryStarted(regType: String) {
                // Called as soon as service discovery begins.
                Log.d(tag, "Service discovery started: $regType")
            }

            override fun onServiceFound(service: NsdServiceInfo) {
                // A service was found! Do something with it
                discoveryTimer.reset()
                Log.d(tag, "Service discovery success: $service")

                if (service.serviceType == NSD_SERVICE_TYPE //&&
                    //service.serviceName.startsWith(NSD_SERVICE_NAME)
                    //&& service.port == NSD_SERVICE_PORT
                ) {
                    // Both service type and service name are the ones we want
                    // If the resolver is free, resolve the service to get all the details
                    if (resolveListenerBusy.compareAndSet(false, true)) {
                        nsdManager?.resolveService(service, resolveListener)
                    } else {
                        // Resolver was busy. Add the service to the list of pending services
                        pendingGeminiServices.add(GeminiServiceInfo(service))
                    }
                } else {
                    // Not our service. Log message but do nothing else
                    Log.d(
                        tag,
                        "Not our Service - Name: ${service.serviceName}, Type: ${service.serviceType}"
                    )
                }
            }

            override fun onServiceLost(service: NsdServiceInfo) {
                Log.d(tag, "Service lost: $service")

                // If the lost service was in the queue of pending services, remove it
                val iterator = pendingGeminiServices.iterator()
                while (iterator.hasNext()) {
                    if (iterator.next().serviceName == service.serviceName)
                        iterator.remove()
                }

                // If the lost service was in the list of resolved services, remove it
                synchronized(resolvedGeminiServices) {
                    resolvedGeminiServices.listIterator()
                    while (iterator.hasNext()) {
                        if (iterator.next().serviceName == service.serviceName)
                            iterator.remove()
                    }
                }

                // Do the rest of the processing for the lost service
                onNsdServiceLost(GeminiServiceInfo(service))
            }

            override fun onDiscoveryStopped(serviceType: String) {
                Log.i(tag, "Discovery stopped: $serviceType")
            }

            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                Log.e(tag, "Start Discovery failed: Error code: $errorCode")
                stopDiscovery()
            }

            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                Log.e(tag, "Stop Discovery failed: Error code: $errorCode")
                nsdManager?.stopServiceDiscovery(this)
            }
        }
    }

    // Instantiate DNS-SD resolve listener to get extra information about the service
    private fun initializeResolveListener() {
        resolveListener = object : NsdManager.ResolveListener {

            override fun onServiceResolved(service: NsdServiceInfo) {
                Log.d(tag, "Resolve Succeeded: $service")

                // Register the newly resolved service into our list of resolved services
                resolvedGeminiServices.add(GeminiServiceInfo(service))
                // Process the newly resolved service
                onNsdServiceResolved(GeminiServiceInfo(service))

                // Process the next service waiting to be resolved
                resolveNextInQueue()
            }

            override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                // Called when the resolve fails. Use the error code to debug.
                Log.e(tag, "Resolve failed: $serviceInfo - Error code: $errorCode")

                // Process the next service waiting to be resolved
                resolveNextInQueue()
            }
        }
    }

    // Start discovering services on the network
    fun discoverServices() {
        // Cancel any existing discovery request
        stopDiscovery()
        resolvedGeminiServices.clear()

        initializeDiscoveryListener()
        discoveryTimer.start()
        // Start looking for available audio channels in the network
        nsdManager?.discoverServices(
            NSD_SERVICE_TYPE,
            NsdManager.PROTOCOL_DNS_SD,
            discoveryListener
        )
    }

    // Stop DNS-SD service discovery
    fun stopDiscovery() {
        discoveryTimer.cancel()
        if (discoveryListener != null) {
            try {
                nsdManager?.stopServiceDiscovery(discoveryListener)
            } finally {
            }
            discoveryListener = null
        }
    }

    // Resolve next NSD service pending resolution
    private fun resolveNextInQueue() {
        // Get the next NSD service waiting to be resolved from the queue
        val nextNsdService = pendingGeminiServices.poll()
        if (nextNsdService != null) {
            // There was one. Send to be resolved.
            nsdManager?.resolveService(nextNsdService.service, resolveListener)
        } else {
            // There was no pending service. Release the flag
            resolveListenerBusy.set(false)
        }
    }
/*
    fun setDiscoveryTimeout(seconds: Int) {
        require(seconds >= 0) { "Timeout has to be greater or equal 0!" }
        discoveryTimeout = if (seconds == 0) Int.MAX_VALUE.toLong() else seconds.toLong()
        discoveryTimer.timeout(discoveryTimeout)
    }
*/
    // Function to be overridden with custom logic for new service resolved
    abstract fun onNsdServiceResolved(service: GeminiServiceInfo)

    // Function to be overridden with custom logic for service lost
    abstract fun onNsdServiceLost(service: GeminiServiceInfo)
}
