package com.centi.app.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.centi.app.data.KeyStore

class MainActivity : ComponentActivity() {

    private lateinit var vm: CentiViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        vm = ViewModelProvider(this)[CentiViewModel::class.java]
        val keyStore = KeyStore(this)
        val systemPrompt = assets.open("system_prompt.txt").bufferedReader().use { it.readText() }

        if (savedInstanceState == null) handleShare(intent)

        setContent {
            CentiTheme {
                CentiApp(vm = vm, keyStore = keyStore, systemPrompt = systemPrompt)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShare(intent)
    }

    /** Text shared from a browser or another app lands in the input box. */
    private fun handleShare(incoming: Intent?) {
        if (incoming == null) return
        if (incoming.action == Intent.ACTION_SEND && incoming.type == "text/plain") {
            val shared = incoming.getStringExtra(Intent.EXTRA_TEXT)
            if (!shared.isNullOrBlank()) {
                vm.scanAnother()
                vm.inputText = shared
            }
        }
    }
}
