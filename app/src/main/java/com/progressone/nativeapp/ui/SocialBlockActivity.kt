package com.progressone.nativeapp.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.SocialBlockerLogic

/** Full-screen cooldown shield launched when a social app hits its daily limit. */
class SocialBlockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pkg = intent.getStringExtra(EXTRA_PACKAGE).orEmpty()
        val appName = intent.getStringExtra(EXTRA_APP_NAME).orEmpty().ifBlank { pkg }
        val used = intent.getIntExtra(EXTRA_USED_MINUTES, 0)
        val limit = intent.getIntExtra(EXTRA_LIMIT_MINUTES, 0)

        setContent {
            val lang = remember {
                runCatching {
                    LocalStore(applicationContext).use {
                        AppLocalization.resolveLanguage(it.setting("app_language", "system"))
                    }
                }.getOrDefault("en")
            }
            AppLocalization.currentLanguage = lang
            ProgressTheme(theme = "oled", language = lang) {
                Surface(modifier = Modifier.fillMaxSize(), color = Night) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Ice,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            tr("Daily limit reached"),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Ice,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            trf("%s · %d / %d min today", appName, used, limit),
                            style = MaterialTheme.typography.titleMedium,
                            color = Mist,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            tr("Protect your focus. Step back or take a short 5-minute snooze."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Mist,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(28.dp))
                        Button(
                            onClick = {
                                startActivity(
                                    Intent(Intent.ACTION_MAIN)
                                        .addCategory(Intent.CATEGORY_HOME)
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                                finish()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(tr("Back to Home"))
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                if (pkg.isNotBlank()) {
                                    runCatching {
                                        LocalStore(applicationContext).use { store ->
                                            store.setSetting(
                                                "social_snooze_$pkg",
                                                (System.currentTimeMillis() + SocialBlockerLogic.SNOOZE_DURATION_MS).toString()
                                            )
                                        }
                                    }
                                }
                                finish()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(tr("5 min snooze"))
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_PACKAGE = "blocked_package"
        const val EXTRA_APP_NAME = "blocked_app_name"
        const val EXTRA_USED_MINUTES = "used_minutes"
        const val EXTRA_LIMIT_MINUTES = "limit_minutes"
    }
}
