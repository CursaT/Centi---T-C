package com.centi.app.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.centi.app.data.KeyStore
import com.centi.app.data.OcrHelper
import com.centi.app.domain.SampleTrap
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CentiApp(vm: CentiViewModel, keyStore: KeyStore, systemPrompt: String) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var apiKey by remember { mutableStateOf(keyStore.apiKey) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var scanning by remember { mutableStateOf(false) }

    fun say(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scanning = true
            OcrHelper.recognize(
                context = context,
                uri = uri,
                onDone = { text ->
                    scanning = false
                    if (text.isBlank()) {
                        say("No text found in that photo.")
                    } else {
                        vm.appendText(text)
                        say("Text added from the photo.")
                    }
                },
                onFail = { message ->
                    scanning = false
                    say(message)
                }
            )
        }
    }

    val phase = vm.phase

    BackHandler(enabled = phase !is Phase.Input) {
        if (phase is Phase.Loading) vm.cancel() else vm.backToInput()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyTop, NavyBottom)))
            .drawBehind {
                // A faint green glow in the bottom-left corner
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(CentiGreen.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(0f, size.height),
                        radius = size.width * 1.2f
                    )
                )
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = TextPrimary,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = { CentiTopBar(onSettings = { showSettings = true }) }
        ) { padding ->
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                when (phase) {
                    is Phase.Result -> ResultScreen(
                        analysis = phase.analysis,
                        onScanAnother = { vm.scanAnother() }
                    )
                    else -> InputScreen(
                        text = vm.inputText,
                        loading = phase is Phase.Loading,
                        scanning = scanning,
                        hasKey = apiKey.isNotBlank(),
                        error = vm.error,
                        onTextChange = { vm.inputText = it },
                        onPaste = {
                            val clip = clipboard.getText()?.text.orEmpty()
                            if (clip.isBlank()) say("Your clipboard is empty.") else vm.inputText = clip
                        },
                        onScan = { photoPicker.launch("image/*") },
                        onSample = {
                            vm.inputText = SampleTrap.TEXT
                            say("Loaded a fake, deliberately sneaky EULA.")
                        },
                        onAnalyze = {
                            if (apiKey.isBlank()) {
                                showSettings = true
                                say("Add your free Google key first.")
                            } else {
                                vm.analyze(apiKey, systemPrompt)
                            }
                        },
                        onClear = { vm.clearInput() },
                        onCancel = { vm.cancel() },
                        onOpenSettings = { showSettings = true }
                    )
                }
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            currentKey = apiKey,
            onSave = { newKey ->
                if (keyStore.save(newKey)) {
                    apiKey = newKey
                    showSettings = false
                    say("Key saved.")
                } else {
                    say("Couldn't save the key securely on this device.")
                }
            },
            onRemove = {
                keyStore.clear()
                apiKey = ""
                showSettings = false
                say("Key removed.")
            },
            onDismiss = { showSettings = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CentiTopBar(onSettings: () -> Unit) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CentipedeLogo(modifier = Modifier.size(44.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Centi",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        },
        actions = {
            IconButton(onClick = onSettings) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = TextMuted)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = TextPrimary,
            actionIconContentColor = TextMuted
        )
    )
}

@Composable
private fun SettingsDialog(
    currentKey: String,
    onSave: (String) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    var key by remember { mutableStateOf(currentKey) }
    var visible by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF181D2D),
        title = { Text("Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Google AI Studio API key",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    singleLine = true,
                    placeholder = { Text("Paste your key") },
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        TextButton(onClick = { visible = !visible }) {
                            Text(if (visible) "Hide" else "Show")
                        }
                    }
                )
                Text(
                    text = "Your key is encrypted and stays on this device. Centi uses it to ask Google's Gemini to read the fine print.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = {
                        try {
                            uriHandler.openUri("https://aistudio.google.com/apikey")
                        } catch (e: Exception) {
                            // No browser available; the address is shown below anyway.
                        }
                    }
                ) {
                    Text("Get a free key")
                }
                Text(
                    text = "aistudio.google.com/apikey",
                    style = MaterialTheme.typography.bodySmall,
                    color = CentiGreen
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(key.trim()) }, enabled = key.isNotBlank()) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                if (currentKey.isNotEmpty()) {
                    TextButton(onClick = onRemove) { Text("Remove") }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
