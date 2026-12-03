package com.kelompok3.reelog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.kelompok3.reelog.core.ReelogAppContainer
import com.kelompok3.reelog.ui.navigation.ReelogApp
import com.kelompok3.reelog.ui.theme.ReelogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appContainer = remember { ReelogAppContainer(applicationContext) }
            ReelogTheme {
                ReelogApp(appContainer = appContainer)
            }
        }
    }
}
