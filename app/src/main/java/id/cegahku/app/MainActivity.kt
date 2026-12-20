package id.cegahku.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import id.cegahku.app.ui.navigation.CegahKuNavGraph
import id.cegahku.app.ui.theme.CegahKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CegahKuTheme {
                CegahKuNavGraph()
            }
        }
    }
}
