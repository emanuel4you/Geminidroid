package com.ihad.geminidroid.http

import com.google.gson.JsonObject

fun JsonObject.optBoolean(name: String, value: Boolean): Boolean {
    return if (this.get(name) != null) {
        this.get(name).asBoolean
    } else {
        value
    }
}

fun JsonObject.optString(name: String, value: String): String {
    return if (this.get(name) != null) {
        this.get(name).asString
    } else {
        value
    }
}

fun JsonObject.optInt(name: String, value: Int): Int {
    return if (this.get(name) != null) {
        this.get(name).asInt
    } else {
        value
    }
}
