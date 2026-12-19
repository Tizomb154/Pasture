package com.farm.cattlemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.farm.cattlemanager.core.ui.FarmApp
import com.farm.cattlemanager.core.ui.FarmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FarmTheme {
                FarmApp()
            }
        }
    }
}
