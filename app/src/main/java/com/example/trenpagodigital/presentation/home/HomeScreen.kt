package com.example.trenpagodigital.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trenpagodigital.R
import com.example.trenpagodigital.domain.model.Tarjeta
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onLogout: () -> Unit,
    onNavigateToRecarga: (String) -> Unit,
    onNavigateToHistorial: (String) -> Unit,
    onNavigateToPerfil: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAyuda: () -> Unit,
    onNavigateToEstaciones: () -> Unit,
    onNavigateToFaq: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.logoutExitoso) {
        if (uiState.logoutExitoso) {
            onLogout()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(12.dp))
                Text(
                    "TrenPago Digital",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider()
                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.profile_title)) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; onNavigateToPerfil() },
                    icon = { Icon(Icons.Default.AccountCircle, null) }
                )
                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.stations_title)) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; onNavigateToEstaciones() },
                    icon = { Icon(Icons.Default.Map, null) }
                )
                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.faq_title)) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; onNavigateToFaq() },
                    icon = { Icon(Icons.Default.QuestionAnswer, null) }
                )
                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.help_title)) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; onNavigateToAyuda() },
                    icon = { Icon(Icons.AutoMirrored.Filled.Help, null) }
                )
                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.settings_title)) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; onNavigateToSettings() },
                    icon = { Icon(Icons.Default.Settings, null) }
                )
                Spacer(Modifier.weight(1f))
                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.logout_button)) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; viewModel.logout() },
                    icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, null) },
                    colors = NavigationDrawerItemDefaults.colors(unselectedIconColor = MaterialTheme.colorScheme.error, unselectedTextColor = MaterialTheme.colorScheme.error)
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.home_title), fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.cargarTarjetas() }) {
                            Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh_button))
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_card_fab))
                }
            }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.welcome_message, uiState.usuario?.nombre ?: ""),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            uiState.lastSync?.let {
                                Text(
                                    text = stringResource(R.string.last_sync_label, it),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }

                    if (uiState.isLoading && uiState.tarjetas.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (uiState.tarjetas.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.no_cards_message), style = MaterialTheme.typography.bodyLarge)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(uiState.tarjetas) { tarjeta ->
                                TarjetaItem(
                                    tarjeta = tarjeta,
                                    onClick = { onNavigateToRecarga(tarjeta.id ?: "") },
                                    onHistoryClick = { onNavigateToHistorial(tarjeta.id ?: "") },
                                    onDeleteClick = { viewModel.desvincularTarjeta(tarjeta.id ?: "") }
                                )
                            }
                        }
                    }
                }
                
                if (uiState.error != null) {
                    Snackbar(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                        action = { TextButton(onClick = { viewModel.cargarTarjetas() }) { Text("REINTENTAR", color = MaterialTheme.colorScheme.inversePrimary) } }
                    ) {
                        Text(translateError(uiState.error!!))
                    }
                }
            }

            if (showAddDialog) {
                AddTarjetaDialog(
                    onDismiss = { showAddDialog = false },
                    onConfirm = { numero, alias ->
                        viewModel.vincularTarjeta(numero, alias)
                        showAddDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun TarjetaItem(
    tarjeta: Tarjeta,
    onClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.CreditCard,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = tarjeta.alias, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = "**** **** **** ${tarjeta.numero.takeLast(4)}", style = MaterialTheme.typography.bodySmall)
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "S/ ${"%.2f".format(Locale.US, tarjeta.saldo)}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    IconButton(onClick = onHistoryClick) {
                        Icon(Icons.Default.History, contentDescription = "Historial", tint = MaterialTheme.colorScheme.secondary)
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun AddTarjetaDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var numero by remember { mutableStateOf("") }
    var alias by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Vincular Nueva Tarjeta") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = numero,
                    onValueChange = { if (it.length <= 10) numero = it },
                    label = { Text("Número de tarjeta (10 dígitos)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = alias,
                    onValueChange = { alias = it },
                    label = { Text("Alias (ej. Mi Tarjeta)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(numero, alias) }) {
                Text("Vincular")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

fun translateError(error: String): String {
    return when {
        error.contains("network", true) -> "Error de conexión. Verifica tu internet."
        error.contains("invalid", true) -> "Datos inválidos. Reintenta."
        error.contains("limit", true) -> "Has alcanzado el límite permitido."
        else -> "Ha ocurrido un error inesperado. Por favor, intenta de nuevo."
    }
}
