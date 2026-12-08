package com.droiddistro.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TermuxEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_EVENT) return

        val prefs = context.getSharedPreferences("droiddistro", Context.MODE_PRIVATE)
        val suppliedToken = intent.getStringExtra("token") ?: return
        val savedToken = prefs.getString("eventToken", null)
        if (savedToken.isNullOrBlank() || suppliedToken != savedToken) return

        val state = intent.getStringExtra("state")?.take(40) ?: "UNKNOWN"
        val message = intent.getStringExtra("message")?.take(4500) ?: "Termux event received"
        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val previousLog = prefs.getString("logText", "") ?: ""
        val updatedLog = (previousLog + "[$time] [$state] $message\n").takeLast(16000)
        val isControlCenterEvent = intent.getStringExtra("source") == "control-center"
        val editor = prefs.edit().putString("logText", updatedLog)

        if (isControlCenterEvent) {
            when (state) {
                "CENTER_RUNNING", "CENTER_DONE", "CENTER_ERROR" -> editor.putString("centerStatus", message)
                "OUTPUT" -> editor.putString("centerOutput", message)
                "INVENTORY" -> {
                    val names = message.lineSequence()
                        .map { it.trim() }
                        .filter { it.matches(Regex("[A-Za-z0-9][A-Za-z0-9_.-]{0,31}")) }
                        .distinct()
                        .joinToString("\n")
                    editor.putString("containerInventory", names)
                }
            }
        } else {
            editor.putString("installState", state).putString("lastMessage", message)
            val distro = intent.getStringExtra("distro")
            val desktop = intent.getStringExtra("desktop")
            when (state) {
                "READY" -> {
                    editor.putBoolean("installed", true)
                    if (!distro.isNullOrBlank()) editor.putString("installedDistro", distro)
                    if (!desktop.isNullOrBlank()) editor.putString("installedDesktop", desktop)
                }
                "NOT_INSTALLED" -> editor.putBoolean("installed", false)
                "ERROR" -> editor.putBoolean("installed", false)
            }
        }
        editor.apply()
    }

    companion object {
        const val ACTION_EVENT = "com.droiddistro.app.TERMUX_EVENT"
    }
}
