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
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.eldenbuilds.ui.theme.EldenBuildsTheme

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
    Scaffold(
        topBar = { Toolbar() }
    ) { paddingValues ->
        Greeting(
            name = "Android",
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text("Temática")
            Text("Aplicación que es una red social para un juego")
            Text("\nDescripción")
            Text(
                "Es una aplicación la cual pones tu build del elden ring (Armas y estadisticas) " +
                        "y en base a ello da una puntuación para saber si tiene sentido la build. " +
                        "También la app publica tu build al público para que la gente pueda verla " +
                        "y comentar cómo mejorarla."
            )
            Text("\nVersión de la app")
            Text("Elden Builds 0.1")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Toolbar() {
    val context = LocalContext.current

    TopAppBar(
        title = { Text("Elden Builds", color = colorResource(id = R.color.golden)) },
        actions = {
            IconButton(
                onClick = {
                    val destinatario = arrayOf("correo@ejemplo.com")

                    val intentEmail = Intent(Intent.ACTION_SEND).apply {
                        type = "message/rfc822"
                        putExtra(Intent.EXTRA_EMAIL, destinatario)
                        putExtra(Intent.EXTRA_SUBJECT, "Información sobre la Aplicación")
                        putExtra(
                            Intent.EXTRA_TEXT,
                            """
                                ¡Hola!

                                Gracias por usar Elden Builds, la app de ranking de builds más confiable 
                                y por participar en nuestra comunidad.

                                Saludos,
                                El equipo de desarrollo.
                            """.trimIndent()
                        )
                    }

                    try {
                        context.startActivity(
                            Intent.createChooser(
                                intentEmail,
                                "Enviar correo con..."
                            )
                        )
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "No hay aplicaciones de correo instaladas.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            ) {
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

@Preview(showBackground = true)
@Composable
fun PreviewApp() {
    EldenBuildsTheme {
        App()
    }
}
