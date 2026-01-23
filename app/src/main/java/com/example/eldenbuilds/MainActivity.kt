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
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.eldenbuilds.model.Build
import com.example.eldenbuilds.model.sampleBuilds
import com.example.eldenbuilds.ui.screens.About
import com.example.eldenbuilds.ui.screens.AboutScreen
import com.example.eldenbuilds.ui.screens.DetailFav
import com.example.eldenbuilds.ui.screens.DetailItem
import com.example.eldenbuilds.ui.screens.DetailItemScreenCompact
import com.example.eldenbuilds.ui.screens.ElemList
import com.example.eldenbuilds.ui.screens.ElemListScreen
import com.example.eldenbuilds.ui.screens.FavList
import com.example.eldenbuilds.ui.screens.FavListScreen
import com.example.eldenbuilds.ui.screens.Profile
import com.example.eldenbuilds.ui.screens.ProfileScreen
import com.example.eldenbuilds.ui.theme.EldenBuildsTheme
import com.example.eldenbuilds.ui.utils.ScreenSize
import com.example.eldenbuilds.ui.utils.calculateCurrentScreenSize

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
        startDestination = ElemList.route
    ) {
        composable(ElemList.route) {
            ElemListScreen(navController, builds, screenSize)
        }
        if (screenSize == ScreenSize.COMPACT) {

            composable(
                route = DetailItem.route,
                arguments = listOf(navArgument("buildId") { type = NavType.IntType })
            ) { backStackEntry ->
                val buildId = backStackEntry.arguments?.getInt("buildId") ?: return@composable
                DetailItemScreenCompact(buildId, navController, builds)
            }
            composable(
                route = DetailFav.route,
                arguments = listOf(navArgument("buildId") { type = NavType.IntType })
            ) { backStackEntry ->
                val buildId = backStackEntry.arguments?.getInt("buildId") ?: return@composable
                DetailFavScreen(buildId, navController, builds)
            }
        }

        // Otras pantallas
        composable(FavList.route) { FavListScreen(navController, builds) }
        composable(Profile.route) { ProfileScreen(navController) }
        composable(About.route) { AboutScreen(navController) }
    }
}

@Composable
fun DetailFavScreen(x0: Int, x1: NavHostController, x2: SnapshotStateList<Build>) {
    // Aquí podrías implementar la pantalla de detalle para favoritos o reusar DetailItemScreenCompact
    // Por ahora se deja el TODO como en el original
    TODO("Not yet implemented")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Toolbar(navController: NavController, title: String) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    TopAppBar(
        title = { Text(title, color = colorResource(id = R.color.golden)) },
        navigationIcon = {
            if (currentRoute != ElemList.route) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(id = R.string.dialog_accept), // O crea uno específico para "Volver"
                        tint = colorResource(id = R.color.golden)
                    )
                }
            }
        },
        actions = {
            val navigateAction: (String) -> Unit = { route ->
                navController.navigate(route) {
                    popUpTo(ElemList.route) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            IconButton(onClick = { navigateAction(Profile.route) }) {
                Icon(
                    imageVector = Icons.Filled.AccountCircle,
                    contentDescription = stringResource(id = R.string.title_profile),
                    tint = colorResource(id = R.color.golden)
                )
            }
            IconButton(onClick = { navigateAction(FavList.route) }) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = stringResource(id = R.string.title_fav_list),
                    tint = colorResource(id = R.color.golden)
                )
            }
            IconButton(onClick = { navigateAction(About.route) }) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = stringResource(id = R.string.title_about),
                    tint = colorResource(id = R.color.golden)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorResource(id = R.color.black)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolbarMasterDetail(title: String) {
    // Esta es una versión simplificada para cuando no necesitas navegación hacia atrás (Master-Detail)
    TopAppBar(
        title = { Text(title, color = colorResource(id = R.color.golden)) },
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