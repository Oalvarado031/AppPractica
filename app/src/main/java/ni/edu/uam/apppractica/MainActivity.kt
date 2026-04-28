package ni.edu.uam.apppractica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ni.edu.uam.apppractica.ui.theme.AppPracticaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppPracticaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavegacion(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AppNavegacion(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Inicio.route,
        modifier = modifier
    ) {
        // ── Pantalla 1: Login ──
        composable(Screen.Inicio.route) {
            PantallaLogin(
                onNavegar = { navController.navigate(Screen.Detalle.route) }
            )
        }

        // ── Pantalla 2: Dashboard ──
        composable(Screen.Detalle.route) {
            PantallaDashboard(
                onNavegar = { navController.navigate(Screen.Perfil.route) }
            )
        }

        // ── Pantalla 3: Perfil ──
        composable(Screen.Perfil.route) {
            PantallaPerfil(
                onNavegar = {
                    navController.navigate(Screen.Inicio.route) {
                        popUpTo(Screen.Inicio.route) { inclusive = true }
                    }
                }
            )
        }
    }
}