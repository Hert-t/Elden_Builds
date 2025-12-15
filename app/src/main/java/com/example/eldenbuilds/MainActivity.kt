package com.example.eldenbuilds

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.eldenbuilds.ui.screens.AboutScreen
import com.example.eldenbuilds.ui.screens.DetailFavScreen
import com.example.eldenbuilds.ui.screens.DetailItemScreenCompact
import com.example.eldenbuilds.ui.screens.ElemListScreen
import com.example.eldenbuilds.ui.screens.FavListScreen
import com.example.eldenbuilds.ui.screens.ProfileScreen
import com.example.eldenbuilds.ui.screens.Screen
import com.example.eldenbuilds.ui.theme.EldenBuildsTheme
import com.example.eldenbuilds.ui.utils.ScreenSize
import com.example.eldenbuilds.ui.utils.calculateCurrentScreenSize
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.model.sampleBuilds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EldenBuildsTheme {
                App()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun App() {
    val activity = LocalContext.current
    val screenSize = calculateCurrentScreenSize(activity as ComponentActivity)

    val navController = rememberNavController()
    val builds: SnapshotStateList<Build> = remember { sampleBuilds }

    NavHost(
        navController = navController,
        startDestination = Screen.ElemList.route
    ) {
        composable(Screen.ElemList.route) {
            ElemListScreen(navController, builds, screenSize)
        }
        if (screenSize == ScreenSize.COMPACT) {
            composable(
                route = Screen.DetailItem.route,
                arguments = listOf(navArgument("buildId") { type = NavType.IntType })
            ) { backStackEntry ->
                val buildId = backStackEntry.arguments?.getInt("buildId") ?: return@composable
                DetailItemScreenCompact(buildId, navController, builds)
            }
            composable(
                route = Screen.DetailFav.route,
                arguments = listOf(navArgument("buildId") { type = NavType.IntType })
            ) { backStackEntry ->
                val buildId = backStackEntry.arguments?.getInt("buildId") ?: return@composable
                DetailFavScreen(buildId, navController, builds)
            }
        }
        composable(Screen.FavList.route) { FavListScreen(navController, builds) }
        composable(Screen.Profile.route) { ProfileScreen(navController) }
        composable(Screen.About.route) { AboutScreen(navController) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Toolbar(navController: NavController, title: String) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    TopAppBar(
        title = { Text(title, color = colorResource(id = R.color.golden)) },
        navigationIcon = {
            if (currentRoute != Screen.ElemList.route) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = colorResource(id = R.color.golden)
                    )
                }
            }
        },
        actions = {
            val navigateAction: (String) -> Unit = { route ->
                navController.navigate(route) {
                    popUpTo(Screen.ElemList.route) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            IconButton(onClick = { navigateAction(Screen.Profile.route) }) {
                Icon(Icons.Filled.AccountCircle, "Perfil", tint = colorResource(id = R.color.golden))
            }
            IconButton(onClick = { navigateAction(Screen.FavList.route) }) {
                Icon(Icons.Filled.Star, "Favoritos", tint = colorResource(id = R.color.golden))
            }
            IconButton(onClick = { navigateAction(Screen.About.route) }) {
                Icon(Icons.Filled.Info, "Acerca de", tint = colorResource(id = R.color.golden))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorResource(id = R.color.black)
        )
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewApp() {
    EldenBuildsTheme {
        App()
    }
}