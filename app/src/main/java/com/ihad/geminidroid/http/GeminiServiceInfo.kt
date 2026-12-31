package com.ihad.geminidroid.http

import android.net.nsd.NsdServiceInfo
import java.net.InetAddress

class GeminiServiceInfo(nsdServiceInfo: NsdServiceInfo) {
    val service by lazy { nsdServiceInfo }
    private var _isUserDef: Boolean = false
    private var _isTarget: Boolean = false
    private var _dns: String = ""
    private var _id: Long = -1L

    var serviceName: String
        get() = this.service.serviceName
        set(value) {
            this.service.serviceName = value
        }

    var host: InetAddress
        get() = this.service.host
        set(value) {
            this.service.host = value
        }

    var port: Int
        get() = this.service.port
        set(value) {
            this.service.port = value
        }

    var id: Long
        get() = this._id
        set(value) {
            this._id = value
        }

    var isUserDef: Boolean
        get() = this._isUserDef
        set(value) {
            this._isUserDef = value
        }

    var isTarget: Boolean
        get() = this._isTarget
        set(value) {
            this._isTarget = value
        }

    val isDns: Boolean
        get() = _dns.isNotEmpty()

    var dns: String
        get() = this._dns
        set(value) {
            this._dns = value
        }

}