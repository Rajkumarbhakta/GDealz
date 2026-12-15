package com.rkbapps.gdealz.util

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.platform.UriHandler
import com.rkbapps.gdealz.R

private const val TAG = "SafeOpenUri"

/**
 * Opens [uri] like [UriHandler.openUri], but never crashes.
 *
 * `AndroidUriHandler.openUri` throws [IllegalArgumentException] (wrapping
 * `ActivityNotFoundException`) when no app can handle the link, for example a device
 * with no browser or email app, or a blank or malformed URL from the API.
 * When that happens a short toast tells the user instead.
 *
 * @return true if the URI was handed to another app, false otherwise.
 */
fun UriHandler.safeOpenUri(uri: String?, context: Context): Boolean {
    if (uri.isNullOrBlank()) {
        Log.w(TAG, "Ignoring blank uri")
        context.showNoAppToast()
        return false
    }
    return try {
        openUri(uri)
        true
    } catch (e: Exception) {
        Log.e(TAG, "Unable to open uri: $uri", e)
        context.showNoAppToast()
        false
    }
}

private fun Context.showNoAppToast() {
    Toast.makeText(this, R.string.no_app_to_open_link, Toast.LENGTH_SHORT).show()
}
