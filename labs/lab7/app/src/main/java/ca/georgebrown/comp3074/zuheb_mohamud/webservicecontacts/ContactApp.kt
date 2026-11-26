package ca.georgebrown.comp3074.zuheb_mohamud.webservicecontacts

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ca.georgebrown.comp3074.zuheb_mohamud.webservicecontacts.ui.ContactDetailsScreen
import ca.georgebrown.comp3074.zuheb_mohamud.webservicecontacts.ui.ContactListScreen

// sets up the two screens and how to move between them
@Composable
fun ContactApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "contacts") {
        composable("contacts") {
            ContactListScreen(onContactClick = { id ->
                navController.navigate("details/$id")
            })
        }
        composable("details/{userId}") { backStackEntry ->
            // the id comes in as a string so turn it back into an int
            val userId = backStackEntry.arguments?.getString("userId")?.toIntOrNull()
            ContactDetailsScreen(
                userId = userId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
