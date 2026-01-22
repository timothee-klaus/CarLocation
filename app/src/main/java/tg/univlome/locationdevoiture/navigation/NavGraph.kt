package tg.univlome.locationdevoiture.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import tg.univlome.locationdevoiture.ui.auth.LoginScreen
import tg.univlome.locationdevoiture.ui.auth.RegisterScreen

/**
 * Graphe de navigation principal de l'application
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Routes.LOGIN
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Authentification
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Home - À implémenter
        composable(Routes.HOME) {
            // HomeScreen sera implémenté ensuite
            PlaceholderScreen(
                title = "Accueil",
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // Véhicules - À implémenter
        composable(Routes.VEHICLES) {
            PlaceholderScreen(title = "Véhicules")
        }

        // Détail véhicule
        composable(
            route = Routes.VEHICLE_DETAIL,
            arguments = listOf(
                navArgument("vehicleId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId") ?: ""
            PlaceholderScreen(title = "Détail véhicule: $vehicleId")
        }

        // Mes réservations - À implémenter
        composable(Routes.MY_BOOKINGS) {
            PlaceholderScreen(title = "Mes réservations")
        }

        // Profil - À implémenter
        composable(Routes.PROFILE) {
            PlaceholderScreen(title = "Profil")
        }
    }
}

/**
 * Écran temporaire pour les routes non implémentées
 */
@Composable
private fun PlaceholderScreen(
    title: String,
    onLogout: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge
        )

        if (onLogout != null) {
            Spacer(
                modifier = Modifier
                    .height(24.dp)
            )
            Button(onClick = onLogout) {
                Text("Se déconnecter")
            }
        }
    }
}
