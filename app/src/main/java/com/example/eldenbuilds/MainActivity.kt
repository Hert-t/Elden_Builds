package com.example.eldenbuilds

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eldenbuilds.ui.theme.EldenBuildsTheme
import androidx.compose.runtime.Composable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EldenBuildsTheme {
                App();
            }
        }
    }
}

@Composable
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Preview
fun App() {
    EldenBuildsTheme {
        Scaffold(
            topBar = { com.example.eldenbuilds.Toolbar() },
            content = { com.example.eldenbuilds.Greeting("Android", Modifier.padding(16.dp)) }
        )
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    var contador by rememberSaveable { mutableIntStateOf(0) }
    LazyColumn(
        modifier = Modifier
            .padding(start = 20.dp, top = 75.dp, end = 20.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {item {
        Text("Temática")
        Text("Aplicación que es una red social para un juego")
        Text("\nDescripción")
        Text("Es una aplicación la cual pones tu build del elden ring (Armas y stadisticas) y " +
                "en base a ello da una puntuación para saber si tiene sentido la build. Tambien la " +
                "app publica tu build al publico para que la gente pueda verla y comentar como " +
                "mejorarla")
        Text("\nVersión de la app")
        Text("Elden Builds 0.1")
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Toolbar(){
    val context = LocalContext.current  // <- Context necesario

    TopAppBar(
        title = { Text("Elden Builds", color = colorResource(id = R.color.golden)) },
        actions = {
            IconButton(onClick = {
                val destinatario = arrayOf("correo@ejemplo.com")

                val intentEmail = Intent(Intent.ACTION_SEND).apply {
                    type = "message/rfc822"
                    putExtra(Intent.EXTRA_EMAIL, destinatario)
                    putExtra(Intent.EXTRA_SUBJECT, "Información sobre la Aplicación")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        """
                        ¡Hola!

                        Gracias por usar Elden Builds la app de ranking de builds mas confiable
                        y por participar en nuestra comunidad
                        

                        Saludos,
                        El equipo de desarrollo.
                        """.trimIndent()
                    )
                }
                try {
                    context.startActivity(Intent.createChooser(intentEmail,
                        "Enviar correo con..."))
                } catch (e: Exception) {
                    Toast.makeText(context, "No hay aplicaciones de correo instaladas.",
                        Toast.LENGTH_SHORT).show()
                }
            }) {
                Icon(
                    imageVector = Icons.Outlined.MailOutline,
                    contentDescription = "Enviar correo",
                    tint = colorResource(id = R.color.golden),
                    modifier = Modifier.size(50.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorResource(id = R.color.black)
        )
    )
}

@SuppressLint("UnrememberedAnimatable")
@Composable
fun SplashScreen(navController: NavController) {
    val scale = Animatable(0f)

    LaunchedEffect(key1 = true) {
        // Animación de expansión
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 1000
            )
        )
        // Espera 1.5 segundos y navega a Main
        delay(1500)
        navController.navigate("main") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.eldenbuildsimg),
            contentDescription = "Logo Elden Builds",
            modifier = Modifier
                .graphicsLayer(
                    scaleX = scale.value,
                    scaleY = scale.value
                )
        )
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController) }
        composable("main") { App() } // Tu Composable principal
    }
}