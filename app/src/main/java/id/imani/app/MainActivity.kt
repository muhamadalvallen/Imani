package id.imani.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import id.imani.app.ui.navigation.ImaniApp
import id.imani.app.ui.theme.ImaniTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ImaniTheme {
                ImaniApp()
            }
        }
    }
}
