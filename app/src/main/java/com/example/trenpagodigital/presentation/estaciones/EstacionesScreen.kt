package com.example.trenpagodigital.presentation.estaciones

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstacionesScreen(onNavigateBack: () -> Unit) {
    val estaciones = listOf(
        "Villa El Salvador", "Pumacahua", "Parque Industrial", "Maria Auxiliadora",
        "San Juan", "Atocongo", "Ayacucho", "Cabitos", "Angamos", "San Borja Sur",
        "La Cultura", "Arriola", "Gamarra", "Grau", "El Angel", "Presbitero Maestro",
        "Caja de Agua", "Piramide del Sol", "Los Jardines", "Los Postes", "San Carlos",
        "San Martin", "Santa Rosa", "Bayovar"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Estaciones Línea 1") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(16.dp)) {
            items(estaciones) { estacion ->
                ListItem(
                    headlineContent = { Text(estacion) },
                    leadingContent = { Icon(Icons.Default.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                )
                HorizontalDivider()
            }
        }
    }
}
