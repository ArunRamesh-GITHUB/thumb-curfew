package com.thumbcurfew.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : ComponentActivity() {

    private var serviceOn by mutableStateOf(false)
    private var instagramOn by mutableStateOf(true)
    private var tiktokOn by mutableStateOf(true)

    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> refresh() }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        refresh()
        setContent {
            MaterialTheme(colorScheme = Colors) {
                MainScreen(
                    serviceOn = serviceOn,
                    instagramOn = instagramOn,
                    tiktokOn = tiktokOn,
                    onInstagram = { Prefs.setInstagram(this, it) },
                    onTiktok = { Prefs.setTiktok(this, it) },
                    onOpenAccessibility = ::openAccessibilitySettings,
                    onOpenUrl = ::openUrl
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Prefs.of(this).registerOnSharedPreferenceChangeListener(prefListener)
        refresh()
    }

    override fun onPause() {
        Prefs.of(this).unregisterOnSharedPreferenceChangeListener(prefListener)
        super.onPause()
    }

    private fun refresh() {
        serviceOn = Prefs.serviceEnabled(this)
        instagramOn = Prefs.instagramOn(this)
        tiktokOn = Prefs.tiktokOn(this)
    }

    private fun openAccessibilitySettings() {
        try {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
        }
    }
}

private val Accent = Color(0xFF3D5AFE)
private val Background = Color(0xFFF6F6FA)
private val Ink = Color(0xFF1C1B22)
private val Muted = Color(0xFF5D5B66)
private val Good = Color(0xFF1E9E5A)
private val Off = Color(0xFFC62828)

private val Colors = lightColorScheme(
    primary = Accent,
    background = Background,
    surface = Color.White,
    onSurface = Ink,
)

@Composable
private fun MainScreen(
    serviceOn: Boolean,
    instagramOn: Boolean,
    tiktokOn: Boolean,
    onInstagram: (Boolean) -> Unit,
    onTiktok: (Boolean) -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    var showDisclosure by remember { mutableStateOf(false) }
    val sourceUrl = stringResource(R.string.source_code_url)
    val privacyUrl = stringResource(R.string.privacy_policy_url)

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(stringResource(R.string.app_name), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(4.dp))
        Text(stringResource(R.string.main_tagline), fontSize = 16.sp, color = Muted)
        Spacer(Modifier.height(24.dp))

        // Status
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(12.dp)
                            .background(if (serviceOn) Good else Off, CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        stringResource(if (serviceOn) R.string.main_status_on else R.string.main_status_off),
                        fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Ink
                    )
                }
                if (!serviceOn) {
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.main_status_off_detail), color = Muted, fontSize = 14.sp)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { showDisclosure = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) { Text(stringResource(R.string.main_turn_on), fontSize = 16.sp) }
                } else {
                    Spacer(Modifier.height(4.dp))
                    TextButton(onClick = onOpenAccessibility) {
                        Text(stringResource(R.string.main_open_settings))
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        ToggleCard(
            title = stringResource(R.string.main_instagram_title),
            detail = stringResource(R.string.main_instagram_detail),
            checked = instagramOn,
            onChange = onInstagram
        )
        Spacer(Modifier.height(12.dp))
        ToggleCard(
            title = stringResource(R.string.main_tiktok_title),
            detail = stringResource(R.string.main_tiktok_detail),
            checked = tiktokOn,
            onChange = onTiktok
        )

        Spacer(Modifier.height(28.dp))
        Text(stringResource(R.string.main_privacy), color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        Text(stringResource(R.string.main_not_affiliated), color = Muted, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (privacyUrl.isNotBlank()) {
                TextButton(onClick = { onOpenUrl(privacyUrl) }) {
                    Text(stringResource(R.string.main_privacy_policy))
                }
            }
            if (sourceUrl.isNotBlank()) {
                TextButton(onClick = { onOpenUrl(sourceUrl) }) {
                    Text(stringResource(R.string.main_source_code))
                }
            }
        }
    }

    if (showDisclosure) {
        AlertDialog(
            onDismissRequest = { showDisclosure = false },
            title = { Text(stringResource(R.string.disclosure_title)) },
            text = { Text(stringResource(R.string.disclosure_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showDisclosure = false
                    onOpenAccessibility()
                }) { Text(stringResource(R.string.disclosure_agree)) }
            },
            dismissButton = {
                TextButton(onClick = { showDisclosure = false }) {
                    Text(stringResource(R.string.disclosure_decline))
                }
            }
        )
    }
}

@Composable
private fun ToggleCard(title: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Spacer(Modifier.height(4.dp))
                Text(detail, fontSize = 14.sp, color = Muted)
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                colors = SwitchDefaults.colors(checkedTrackColor = Accent)
            )
        }
    }
}
