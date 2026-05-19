package com.example.eldenbuilds

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.example.eldenbuilds.data.BuildDatabaseHelper
import com.example.eldenbuilds.data.BuildRepository
import com.example.eldenbuilds.data.EldenApiClient
import com.example.eldenbuilds.data.UserPreferencesRepository
import com.example.eldenbuilds.data.UserSettings
import com.example.eldenbuilds.model.AppState
import com.example.eldenbuilds.model.Build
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
        val userPreferencesRepository = UserPreferencesRepository(applicationContext)
        val buildRepository = BuildRepository(
            apiClient = EldenApiClient(),
            database = BuildDatabaseHelper(applicationContext)
        )
        setContent {
            val userSettings by userPreferencesRepository.settings.collectAsState(
                initial = UserSettings()
            )
            AppState.userName = userSettings.userName
            AppState.isLoggedIn = userSettings.userName.isNotBlank()

            EldenBuildsTheme(themeMode = userSettings.themeMode) {
                App(
                    buildRepository = buildRepository,
                    userSettings = userSettings,
                    userPreferencesRepository = userPreferencesRepository
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun App(
    buildRepository: BuildRepository,
    userSettings: UserSettings,
    userPreferencesRepository: UserPreferencesRepository
) {
    val context = LocalContext.current
    val screenSize = calculateCurrentScreenSize(context as ComponentActivity)

    val navController = rememberNavController()
    val builds: SnapshotStateList<Build> = remember { mutableStateListOf() }

    LaunchedEffect(Unit) {
        try {
            builds.clear()
            builds.addAll(buildRepository.loadApiBuilds())
        } catch (_: Exception) {
            builds.clear()
            Toast.makeText(
                context,
                "No se pudo cargar la API. Se muestran datos de ejemplo.",
                Toast.LENGTH_LONG
            ).show()
        }
        val localFavorites = buildRepository.loadFavorites()
        localFavorites.forEach { favorite ->
            val existing = builds.indexOfFirst { it.apiId == favorite.apiId }
            if (existing >= 0) {
                builds[existing] = builds[existing].copy(
                    isFavorite = true,
                    comments = favorite.comments
                )
            } else {
                builds.add(favorite)
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = ElemList.route
    ) {
        composable(ElemList.route) {
            ElemListScreen(navController, builds, screenSize, buildRepository)
        }
        if (screenSize == ScreenSize.COMPACT) {

            composable(
                route = DetailItem.route,
                arguments = listOf(navArgument("buildId") { type = NavType.IntType })
            ) { backStackEntry ->
                val buildId = backStackEntry.arguments?.getInt("buildId") ?: return@composable
                DetailItemScreenCompact(buildId, navController, builds, buildRepository)
            }
            composable(
                route = DetailFav.route,
                arguments = listOf(navArgument("buildId") { type = NavType.IntType })
            ) { backStackEntry ->
                val buildId = backStackEntry.arguments?.getInt("buildId") ?: return@composable
                DetailFavScreen(buildId, navController, builds, buildRepository, userSettings)
            }
        }

        // Otras pantallas
        composable(FavList.route) { FavListScreen(navController, builds, buildRepository) }
        composable(Profile.route) {
            ProfileScreen(
                navController = navController,
                userSettings = userSettings,
                userPreferencesRepository = userPreferencesRepository
            )
        }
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
    val context = LocalContext.current
    EldenBuildsTheme {
        App(
            buildRepository = BuildRepository(
                apiClient = EldenApiClient(),
                database = BuildDatabaseHelper(context)
            ),
            userSettings = UserSettings(),
            userPreferencesRepository = UserPreferencesRepository(context)
        )
    }
}