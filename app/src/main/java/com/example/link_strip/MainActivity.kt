package com.example.link_strip

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Common tracking parameters to strip by default
val DEFAULT_TRACKERS = setOf(
    "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content",
    "igsh", "igshid", "si", "fbclid", "gclid", "tt_medium", "tt_content", "smid", "ref_src", "ref_url"
)

class SettingsManager(context: Context) {
    private val prefs = context.getSharedPreferences("link_stripper_prefs", Context.MODE_PRIVATE)

    var autoShare: Boolean
        get() = prefs.getBoolean("auto_share", false)
        set(value) = prefs.edit().putBoolean("auto_share", value).apply()

    var aggressiveMode: Boolean
        get() = prefs.getBoolean("aggressive_mode", false)
        set(value) = prefs.edit().putBoolean("aggressive_mode", value).apply()

    var whitelist: Set<String>
        get() = prefs.getStringSet("whitelist", setOf("v", "id", "q")) ?: setOf("v", "id", "q")
        set(value) = prefs.edit().putStringSet("whitelist", value).apply()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settings = SettingsManager(this)

        // 1. Check if the app was opened via a Share action
        var incomingText = ""
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            incomingText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""
        }

        val cleanedForAutoShare = cleanText(incomingText, settings.whitelist, settings.aggressiveMode)

        // 2. Handle Auto-Share functionality
        if (incomingText.isNotEmpty() && settings.autoShare) {
            Toast.makeText(this, "Link stripped & ready to share!", Toast.LENGTH_SHORT).show()
            shareText(cleanedForAutoShare)
            finish() // Close our app immediately so the system share dialog takes over
            return
        }

        // 3. Render the UI if auto-share is off or opened normally
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppScreen(initialText = incomingText, settings = settings, onShare = ::shareText)
                }
            }
        }
    }

    private fun shareText(text: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Cleaned Link"))
    }
}

// --- Stripping Logic ---
fun cleanText(text: String, whitelist: Set<String>, aggressiveMode: Boolean): String {
    val urlRegex = "(https?://[^\\s]+)".toRegex()
    return urlRegex.replace(text) { matchResult ->
        try {
            val url = matchResult.value
            val uri = Uri.parse(url)
            val builder = uri.buildUpon().clearQuery()

            uri.queryParameterNames.forEach { param ->
                val isWhitelisted = whitelist.contains(param)
                val isTracker = DEFAULT_TRACKERS.contains(param)

                // If aggressive, strip everything UNLESS whitelisted.
                // If not aggressive, strip only known trackers, keeping everything else (and whitelist).
                val shouldKeep = if (aggressiveMode) {
                    isWhitelisted
                } else {
                    !isTracker || isWhitelisted
                }

                if (shouldKeep) {
                    uri.getQueryParameters(param).forEach { value ->
                        builder.appendQueryParameter(param, value)
                    }
                }
            }
            builder.build().toString()
        } catch (e: Exception) {
            matchResult.value // Fallback to original text if URL parsing fails
        }
    }
}

// --- UI Components ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScreen(initialText: String, settings: SettingsManager, onShare: (String) -> Unit) {
    var inputText by remember { mutableStateOf(initialText) }
    var autoShare by remember { mutableStateOf(settings.autoShare) }
    var aggressiveMode by remember { mutableStateOf(settings.aggressiveMode) }
    var whitelist by remember { mutableStateOf(settings.whitelist.toList()) }
    var newWhitelistItem by remember { mutableStateOf("") }

    val cleanedText = remember(inputText, whitelist, aggressiveMode) {
        cleanText(inputText, whitelist.toSet(), aggressiveMode)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Link Stripper") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                label = { Text("Original Shared Text / Link") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = cleanedText,
                onValueChange = {},
                readOnly = true,
                label = { Text("Cleaned Link") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onShare(cleanedText) },
                modifier = Modifier.fillMaxWidth(),
                enabled = cleanedText.isNotEmpty()
            ) {
                Text("Share Cleaned Link")
            }

            Divider(modifier = Modifier.padding(vertical = 24.dp))

            Text("Settings", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Auto-share instantly", modifier = Modifier.weight(1f))
                Switch(
                    checked = autoShare,
                    onCheckedChange = {
                        autoShare = it
                        settings.autoShare = it
                    }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Aggressive Mode")
                    Text("Strips ALL parameters except the whitelist below.", style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = aggressiveMode,
                    onCheckedChange = {
                        aggressiveMode = it
                        settings.aggressiveMode = it
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Whitelist (Parameters to NEVER strip)", fontWeight = FontWeight.Bold)

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = newWhitelistItem,
                    onValueChange = { newWhitelistItem = it },
                    label = { Text("e.g., 'v' for YouTube") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    if (newWhitelistItem.isNotBlank() && !whitelist.contains(newWhitelistItem)) {
                        val updatedList = whitelist + newWhitelistItem.trim()
                        whitelist = updatedList
                        settings.whitelist = updatedList.toSet()
                        newWhitelistItem = ""
                    }
                }) {
                    Text("Add")
                }
            }

            LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                items(whitelist) { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Text(item, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            val updatedList = whitelist.filter { it != item }
                            whitelist = updatedList
                            settings.whitelist = updatedList.toSet()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove")
                        }
                    }
                }
            }
        }
    }
}