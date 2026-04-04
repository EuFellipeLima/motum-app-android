package dev.felima.motum.utils

import android.content.Context

fun Context.getStringFromJsonKey(key: String): String {
    val resourceName = "val_$key"
    val resId = resources.getIdentifier(resourceName, "string", packageName)

    return if (resId != 0) getString(resId) else key
}