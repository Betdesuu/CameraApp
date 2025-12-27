package lt.vilniustech.gsk.mkdfu_22.cameraappnew

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import lt.vilniustech.gsk.mkdfu_22.cameraappnew.navigation.AppNavHost
import lt.vilniustech.gsk.mkdfu_22.cameraappnew.ui.theme.CameraAppNewTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CameraAppNewTheme {
                AppNavHost()  // ← Artık uygulama navigation ile başlıyor
            }
        }
    }
}
