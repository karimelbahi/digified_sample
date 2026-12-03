package com.example.digifiedsample

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.digifiedsample.ui.theme.DigifiedSampleTheme
import io.digified.mobile.android.sdk.data.CaptureMode
import io.digified.mobile.android.sdk.ekyc.DigifiedEKYCManager

/**
 * Minimal sample that launches the Digified eKYC SDK.
 *
 * The staging base URL and license key below come straight from the Digified SDK repo
 * (core/data DevEnvConfig). They are a shared staging license, so it is fine to hard-code
 * them here instead of injecting them through BuildConfig / local.properties.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DigifiedSampleTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    DigifiedScreen(activity = this)
                }
            }
        }
    }

    companion object {
        const val STAGING_BASE_URL = "https://ekyc-staging.digified.dev"
        const val STAGING_API_KEY = "digified-all-license"
    }
}

@androidx.compose.runtime.Composable
private fun DigifiedScreen(activity: MainActivity) {
    var baseUrl by rememberSaveable { mutableStateOf(MainActivity.STAGING_BASE_URL) }
    var apiKey by rememberSaveable { mutableStateOf(MainActivity.STAGING_API_KEY) }
    var status by remember {
        mutableStateOf("Enter the base URL and API key (prefilled with staging), then start.")
    }

    val cameraPermission = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            launchDigified(activity, baseUrl, apiKey) { status = it }
        } else {
            status = "Camera permission is required to scan a document."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = baseUrl,
            onValueChange = { baseUrl = it },
            label = { Text("Digified base URL (https://…)") },
            singleLine = true,
            modifier = Modifier.fillMaxSize(),
        )
        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("Digified API key") },
            singleLine = true,
            modifier = Modifier.fillMaxSize(),
        )
        Button(
            onClick = {
                if (baseUrl.isBlank() || apiKey.isBlank()) {
                    status = "Enter both the base URL and the API key."
                    return@Button
                }
                val granted = ContextCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.CAMERA,
                ) == PackageManager.PERMISSION_GRANTED
                if (granted) {
                    launchDigified(activity, baseUrl, apiKey) { status = it }
                } else {
                    cameraPermission.launch(Manifest.permission.CAMERA)
                }
            },
            modifier = Modifier.fillMaxSize(),
        ) {
            Text("Start verification")
        }
        Text(text = status)
    }
}

private fun launchDigified(
    activity: MainActivity,
    baseUrl: String,
    apiKey: String,
    onStatus: (String) -> Unit,
) {
    onStatus("Starting Digified…")
    var sessionId: String? = null

    DigifiedEKYCManager.launch(
        context = activity,
        baseUrl = baseUrl.trim(),
        apiKey = apiKey.trim(),
        isFaceMatchRequired = true,
        captureMode = CaptureMode.Auto,
        shouldDownloadImages = true,
        phoneNumber = "01148204886",
        onTerminated = { reason ->
            activity.runOnUiThread { onStatus("Terminated: $reason") }
        },
        onDataReady = { result ->
            activity.runOnUiThread {
                onStatus(
                    buildString {
                        appendLine("Verification finished")
                        appendLine(  "Session: ${sessionId ?: "-"}")
                        appendLine(      "Address: ${result?.address ?: "-"}")

                        appendLine("Token: ${result?.token ?: "-"}")
                    },
                )
            }
        },
    ) { ekycSessionId ->
        sessionId = ekycSessionId
        activity.runOnUiThread { onStatus("Session: $ekycSessionId") }
    }
}
