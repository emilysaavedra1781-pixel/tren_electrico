package com.example.trenpagodigital.presentation.ayuda

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trenpagodigital.presentation.home.translateError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyudaScreen(
    viewModel: AyudaViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Centro de Ayuda", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Reportar")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text("Mis Reportes de Incidencias", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            
            if (uiState.isLoading && uiState.incidencias.isEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else if (uiState.incidencias.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No has reportado incidencias aún", style = MaterialTheme.typography.bodyLarge)
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
                items(uiState.incidencias) { incidencia ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(text = incidencia.categoria, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text(incidencia.estado, style = MaterialTheme.typography.labelSmall) },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = if (incidencia.estado == "ABIERTA") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                            Text(text = incidencia.descripcion, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Chat, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.outline)
                                Spacer(Modifier.width(4.dp))
                                Text(text = incidencia.fecha, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            ReportarDialog(
                onDismiss = { showDialog = false },
                onConfirm = { cat, desc ->
                    viewModel.reportarIncidencia(cat, desc)
                    showDialog = false
                }
            )
        }
        
        if (uiState.error != null) {
            AlertDialog(
                onDismissRequest = { /* ... */ },
                confirmButton = { TextButton(onClick = { /* ... */ }) { Text("OK") } },
                title = { Text("Error") },
                text = { Text(translateError(uiState.error!!)) }
            )
        }
    }
}

@Composable
fun ReportarDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var categoria by remember { mutableStateOf("Pago no procesado") }
    var descripcion by remember { mutableStateOf("") }
    val categorias = listOf("Pago no procesado", "Saldo no actualizado", "Tarjeta no reconocida", "Otro")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reportar Incidencia") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Selecciona una categoría:", style = MaterialTheme.typography.labelMedium)
                categorias.forEach { cat ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = (categoria == cat), onClick = { categoria = cat })
                        Text(cat, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Cuéntanos qué pasó...") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = MaterialTheme.shapes.medium
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (descripcion.isNotBlank()) onConfirm(categoria, descripcion) }) { Text("Enviar Reporte") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
