package com.isoapp

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.isoapp.data.initializer.DefaultPartsInitializer
import com.isoapp.presentation.ui.DrawingScreen
import com.isoapp.presentation.ui.HomeScreen
import com.isoapp.presentation.ui.PartLibraryScreen
import com.isoapp.presentation.ui.Viewer3DScreen
import com.isoapp.ui.theme.ISOAppTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

// --- ISOApplication.kt ---
@HiltAndroidApp
class ISOApplication : Application() {
    @Inject
    lateinit var initializer: DefaultPartsInitializer

    override fun onCreate() {
        super.onCreate()
        initializer.initialize()
    }
}

// --- MainActivity.kt ---
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ISOAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

// --- AppNavigation.kt ---
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "home") {
        composable("home") { HomeScreen(navController) }
        composable("library") { PartLibraryScreen(navController) }
        composable(
            "drawing/{drawingId}",
            arguments = listOf(navArgument("drawingId") { type = NavType.StringType })
        ) { entry ->
            DrawingScreen(navController, entry.arguments?.getString("drawingId") ?: "")
        }
        composable(
            "viewer/{drawingId}",
            arguments = listOf(navArgument("drawingId") { type = NavType.StringType })
        ) { entry ->
            Viewer3DScreen(navController, entry.arguments?.getString("drawingId") ?: "")
        }
    }
}

# Wegen der Komplexität des Aufbaus der AppInfrastructure.kt in eine einzige Datei,
# teilen wir sie in die tatsächlichen Dateien auf.

# Theme.kt (Minimal)
cat << 'EOF' > ISOApp/app/src/main/java/com/isoapp/ui/theme/Theme.kt
package com.isoapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF005F99), // Stahlblau
    secondary = Color(0xFFFF6600), // Orange
    background = Color(0xFF1C1C1C) // Dunkles Grau
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF007ACC), // Stahlblau
    secondary = Color(0xFFFF6600), // Orange
    background = Color(0xFFFFFFFF) // Weiß
)

@Composable
fun ISOAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}
