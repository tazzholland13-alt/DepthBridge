package dev.depthbridge

import android.content.Context
import android.content.Intent

/** Kustom's documented SEND_VAR broadcast protocol. */
object KustomBridge {
    private const val ACTION = "org.kustom.action.SEND_VAR"
    private const val EXT_NAME = "org.kustom.action.EXT_NAME"
    private const val VAR_NAME = "org.kustom.action.VAR_NAME"
    private const val VAR_VALUE = "org.kustom.action.VAR_VALUE"
    private const val SOURCE = "depthbridge"

    fun send(context: Context, name: String, value: String) {
        val intent = Intent(ACTION).apply {
            setPackage("org.kustom.wallpaper")
            putExtra(EXT_NAME, SOURCE)
            putExtra(VAR_NAME, name)
            putExtra(VAR_VALUE, value)
        }
        context.sendBroadcast(intent)
    }
}
