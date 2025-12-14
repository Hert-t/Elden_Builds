package com.example.eldenbuilds

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eldenbuilds.ui.theme.RuneBlue

@Composable
fun BuildCard(
    buildName: String,
    score: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Nombre de la Build (Usando tipografía Headline y color Primario)
            Text(
                text = buildName,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Fila para mostrar la puntuación
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Puntuación de Sensatez:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = score,
                    style = MaterialTheme.typography.headlineLarge,
                    // Usamos el color personalizado RuneBlue para indicar éxito o eficiencia
                    color = RuneBlue
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = 8.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.secondary
            )

            Text(
                text = "Pulsa para ver detalles de armas y stats...",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun EpicActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        // Estilo de botón personalizado
        colors = ButtonDefaults.buttonColors(
            // Fondo del botón: Nuestro color primario (Dorado)
            containerColor = MaterialTheme.colorScheme.primary,
            // Texto del botón: El color que se ve bien sobre el primario
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        // Sombra de elevación más notable
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 8.dp,
            pressedElevation = 2.dp
        ),
        shape = MaterialTheme.shapes.medium // Puedes usar una forma más agresiva si lo deseas
    ) {
        Text(
            text = text.uppercase(), // Texto en mayúsculas para más énfasis
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp) // Usamos la tipografía de label
        )
    }
}

