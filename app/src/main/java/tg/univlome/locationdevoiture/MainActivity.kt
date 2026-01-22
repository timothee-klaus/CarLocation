package tg.univlome.locationdevoiture

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import tg.univlome.locationdevoiture.navigation.NavGraph
import tg.univlome.locationdevoiture.navigation.Routes
import tg.univlome.locationdevoiture.ui.theme.LocationDeVoitureTheme

/**
 * Activité principale de l'application
 * Utilise Jetpack Compose pour l'interface utilisateur
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LocationDeVoitureTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    // Déterminer la destination de départ en fonction de l'état d'authentification
                    val startDestination = if (FirebaseAuth.getInstance().currentUser != null) {
                        Routes.HOME
                    } else {
                        Routes.LOGIN
                    }

                    NavGraph(
                        navController = navController,
                        startDestination = startDestination
                    )
                }
            }
        }
    }
}