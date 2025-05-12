package barbera.msoe.avianassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import barbera.msoe.avianassistant.ui.theme.AvianAssistantTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AvianAssistantTheme {
                AvianAssistantApp()
            }
        }
    }
}