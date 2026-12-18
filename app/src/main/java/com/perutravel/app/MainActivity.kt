package com.perutravel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.perutravel.app.core.designsystem.PeruTravelTheme
import com.perutravel.app.core.navigation.PeruTravelAppRoot
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PeruTravelTheme {
                PeruTravelAppRoot()
            }
        }
    }
}
