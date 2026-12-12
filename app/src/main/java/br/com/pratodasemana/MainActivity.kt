package br.com.pratodasemana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.pratodasemana.ui.navigation.AppNavigation
import br.com.pratodasemana.ui.theme.PratoDaSemanaTheme

/** Única Activity do app: toda a interface é Compose e a navegação é feita pelo Navigation 3. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as PratoDaSemanaApplication).container
        setContent {
            PratoDaSemanaTheme {
                AppNavigation(container)
            }
        }
    }
}
