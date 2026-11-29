package dev.kairo.filedating

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.kairo.filedating.ui.navigation.FileDatingNavHost
import dev.kairo.filedating.ui.theme.FileDatingTheme

/**
 * Single-activity Compose host configured for dark edge-to-edge rendering.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        val appContainer = (application as FileDatingApp).container

        setContent {
            FileDatingTheme {
                FileDatingNavHost(appContainer = appContainer)
            }
        }
    }
}
