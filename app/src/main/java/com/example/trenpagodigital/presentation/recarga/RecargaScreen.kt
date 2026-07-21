package com.example.trenpagodigital.presentation.recarga

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trenpagodigital.domain.model.EstadoPago
import com.example.trenpagodigital.presentation.home.translateError
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecargaScreen(
    viewModel: RecargaViewModel,
    onNavigateBack: () -> Unit,
    onSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    LaunchedEffect(uiState.recargaExitosa) {
        if (uiState.recargaExitosa) {
            kotlinx.coroutines.delay(5000)
            onSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recargar", fontWeight = FontWeight.Bold) },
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            uiState.tarjeta?.let { tarjeta ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = tarjeta.alias, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(text = "**** **** **** ${tarjeta.numero.takeLast(4)}", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Saldo actual: S/ ${"%.2f".format(Locale.US, tarjeta.saldo)}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Text("Monto a recargar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            val montos = listOf(5.0, 10.0, 20.0, 50.0, 100.0)
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                maxItemsInEachRow = 3
            ) {
                montos.forEach { monto ->
                    FilterChip(
                        selected = uiState.montoSeleccionado == monto,
                        onClick = { viewModel.seleccionarMonto(monto) },
                        label = { Text("S/ ${monto.toInt()}", modifier = Modifier.padding(vertical = 8.dp)) },
                        modifier = Modifier.padding(4.dp),
                        shape = MaterialTheme.shapes.medium
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.confirmarRecarga() },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                enabled = uiState.montoSeleccionado > 0 && !uiState.isLoading,
                shape = MaterialTheme.shapes.large
            ) {
                Text(
                    "Pagar S/ ${"%.2f".format(Locale.US, uiState.montoSeleccionado)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (uiState.error != null && uiState.estadoPago != EstadoPago.RECHAZADO) {
                Text(text = translateError(uiState.error!!), color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (uiState.isLoading || uiState.estadoPago != EstadoPago.PENDIENTE) {
        ProcessingOverlay(uiState = uiState, onDismiss = { viewModel.resetError() })
    }
}

@Composable
fun ProcessingOverlay(uiState: RecargaUiState, onDismiss: () -> Unit) {
    val context = LocalContext.current
    Dialog(onDismissRequest = { if (uiState.estadoPago == EstadoPago.RECHAZADO) onDismiss() }) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (uiState.estadoPago) {
                    EstadoPago.PROCESANDO -> {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                        Text("Procesando pago...", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Esto puede tardar unos segundos", style = MaterialTheme.typography.bodySmall)
                    }
                    EstadoPago.APROBADO -> {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(80.dp))
                        Text("¡Recarga Exitosa!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        
                        uiState.transaccion?.let { tx ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ReceiptRow("Operación:", tx.id?.take(8) ?: "-")
                                    ReceiptRow("Fecha:", tx.fecha)
                                    ReceiptRow("Monto:", "S/ ${"%.2f".format(Locale.US, tx.monto)}")
                                }
                            }
                        }
                        
                        Button(
                            onClick = {
                                val sendIntent: Intent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, "Recarga TrenPago: S/ ${uiState.montoSeleccionado} exitosa. Operación: ${uiState.transaccion?.id}")
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, null)
                                context.startActivity(shareIntent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Compartir Comprobante")
                        }
                    }
                    EstadoPago.RECHAZADO -> {
                        Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(80.dp))
                        Text("Pago Rechazado", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        Text(translateError(uiState.error ?: ""), style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
                            Text("Reintentar")
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
fun ReceiptRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
