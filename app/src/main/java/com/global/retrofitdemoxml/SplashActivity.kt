package com.global.retrofitdemoxml

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.global.retrofitdemoxml.login.session.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

//The Default Test Credentials:
//
//Username: emilys
//
//Password: emilyspass

class SplashActivity : ComponentActivity() {
    private var isWaiting = true
    override fun onCreate(savedInstanceState: Bundle?) {
        // Handle the system splash screen animation
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Optional: Keep splash visible for 1 second for branding
         splashScreen.setKeepOnScreenCondition { isWaiting }
        lifecycleScope.launch {
            delay(2000)
            isWaiting = false
            checkSessionAndNavigate()
        }

    }
    private fun checkSessionAndNavigate() {
        val sessionManager = SessionManager(this)
        val destination = if (sessionManager.getAuthToken() != null) {
            MainActivity::class.java
        } else {
            LoginActivity::class.java
        }
        startActivity(Intent(this, destination))
        finish()
    }
}