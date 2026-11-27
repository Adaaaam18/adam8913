package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.ChannelHubScreen
import com.example.ui.ChannelHubViewModel
import com.example.ui.theme.NexusGGTheme

class MainActivity : ComponentActivity() {
    private val viewModel: ChannelHubViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            NexusGGTheme {
                ChannelHubScreen(viewModel = viewModel)
            }
        }
    }
}
