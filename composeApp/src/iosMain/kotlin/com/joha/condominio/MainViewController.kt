package com.joha.condominio

import androidx.compose.ui.window.ComposeUIViewController

actual val apiBaseUrl: String = "https://baker-prominent-gather-alert.trycloudflare.com"

fun MainViewController() = ComposeUIViewController { App() }
