package com.tfg.taclink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.tfg.taclink.ui.auth.AuthViewModel
import com.tfg.taclink.ui.navigation.AppNavigation
import com.tfg.taclink.ui.theme.TacLinkTheme

class MainActivity : ComponentActivity() {

    // Firebase se inicializa solo gracias al plugin google-services; no hace falta initializeApp().
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TacLinkTheme {
                AppNavigation(authViewModel = authViewModel)
            }
        }
    }
}
