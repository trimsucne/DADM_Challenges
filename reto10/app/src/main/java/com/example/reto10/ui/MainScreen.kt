package com.example.reto10.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.reto10.data.PosconsumoPoint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    mainViewModel: MainViewModel,
    authViewModel: AuthViewModel
) {
    val state by mainViewModel.uiState.collectAsState()
    val authUser by authViewModel.userState.collectAsState()
    val authStatusMessage by authViewModel.statusMessage.collectAsState()
    val context = LocalContext.current

    var depExpanded by remember { mutableStateOf(false) }
    var catExpanded by remember { mutableStateOf(false) }
    var showJumpToPageDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Reto 10: Autenticación Delegada", fontWeight = FontWeight.Bold)
                        Text("Directorio Open Data + Google Sign-In", style = MaterialTheme.typography.labelSmall)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    TextButton(onClick = { mainViewModel.fetchPuntos() }) {
                        Text("Actualizar", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Delegated Auth Banner (No passwords stored)
            DelegatedAuthBanner(
                user = authUser,
                onLoginClick = { authViewModel.loginWithGoogleDelegated() },
                onProfileClick = { mainViewModel.setShowAuthProfileDialog(true) }
            )

            // Auth Status Alert Banner
            authStatusMessage?.let { status ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(status, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        TextButton(onClick = { authViewModel.dismissStatusMessage() }) {
                            Text("OK")
                        }
                    }
                }
            }

            // Search Input
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { mainViewModel.onSearchQueryChanged(it) },
                label = { Text("Buscar en datos.gov.co...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Filter Dropdowns Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Department Filter
                ExposedDropdownMenuBox(
                    expanded = depExpanded,
                    onExpandedChange = { depExpanded = !depExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = state.selectedDepartamento,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Departamento") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = depExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = depExpanded,
                        onDismissRequest = { depExpanded = false }
                    ) {
                        mainViewModel.departamentosList.forEach { dep ->
                            DropdownMenuItem(
                                text = { Text(dep) },
                                onClick = {
                                    mainViewModel.onDepartamentoSelected(dep)
                                    depExpanded = false
                                }
                            )
                        }
                    }
                }

                // Category Filter
                ExposedDropdownMenuBox(
                    expanded = catExpanded,
                    onExpandedChange = { catExpanded = !catExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = state.selectedCategoria,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Grupo Cultivo") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = catExpanded,
                        onDismissRequest = { catExpanded = false }
                    ) {
                        mainViewModel.categoriasList.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    mainViewModel.onCategoriaSelected(cat)
                                    catExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Pagination Controls Bar
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { mainViewModel.onPreviousPage() },
                        enabled = state.currentPage > 1 && !state.isLoading,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Anterior", fontSize = 13.sp, maxLines = 1)
                    }

                    AssistChip(
                        onClick = { showJumpToPageDialog = true },
                        label = {
                            Text(
                                text = "Pág. ${state.currentPage} ▾",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    )

                    Button(
                        onClick = { mainViewModel.onNextPage() },
                        enabled = state.puntos.size >= state.pageSize && !state.isLoading,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Siguiente", fontSize = 13.sp, maxLines = 1)
                    }
                }
            }

            // Navigation Tabs (Lista | Mapa | Estadísticas | Favoritos)
            Surface(
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                TabRow(selectedTabIndex = state.activeTab.ordinal) {
                    Tab(
                        selected = state.activeTab == MainTab.LISTA,
                        onClick = { mainViewModel.onTabSelected(MainTab.LISTA) },
                        text = { Text("Lista (${state.puntos.size})") }
                    )
                    Tab(
                        selected = state.activeTab == MainTab.MAPA,
                        onClick = { mainViewModel.onTabSelected(MainTab.MAPA) },
                        text = { Text("Mapa") }
                    )
                    Tab(
                        selected = state.activeTab == MainTab.ESTADISTICAS,
                        onClick = { mainViewModel.onTabSelected(MainTab.ESTADISTICAS) },
                        text = { Text("Estadísticas") }
                    )
                    Tab(
                        selected = state.activeTab == MainTab.FAVORITOS,
                        onClick = { mainViewModel.onTabSelected(MainTab.FAVORITOS) },
                        text = { Text("★ Favoritos") }
                    )
                }
            }

            // Content Area (clipToBounds() ensures OsmMapView NEVER overlaps TabRow)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
            ) {
                if (state.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    when (state.activeTab) {
                        MainTab.LISTA -> {
                            if (state.puntos.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No se encontraron registros para la página ${state.currentPage}.")
                                }
                            } else {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(state.puntos, key = { it.id }) { point ->
                                        PosconsumoCard(
                                            point = point,
                                            onToggleFavorite = { mainViewModel.toggleFavorite(point) },
                                            onClick = { mainViewModel.onPointSelected(point) }
                                        )
                                    }
                                }
                            }
                        }
                        MainTab.MAPA -> {
                            OsmMapView(
                                puntos = state.puntos,
                                onPointSelected = { mainViewModel.onPointSelected(it) },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        MainTab.ESTADISTICAS -> {
                            EstadisticasView(
                                puntos = state.puntos,
                                currentPage = state.currentPage
                            )
                        }
                        MainTab.FAVORITOS -> {
                            if (state.favorites.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Aún no has guardado favoritos. ¡Toca la estrella ★ en los registros para guardarlos!")
                                }
                            } else {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(state.favorites, key = { it.id }) { point ->
                                        PosconsumoCard(
                                            point = point,
                                            onToggleFavorite = { mainViewModel.toggleFavorite(point) },
                                            onClick = { mainViewModel.onPointSelected(point) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Profile Dialog
    if (state.showAuthProfileDialog) {
        AuthProfileDialog(
            user = authUser,
            onLogout = { authViewModel.logout() },
            onDismiss = { mainViewModel.setShowAuthProfileDialog(false) }
        )
    }

    // Jump To Page Dialog
    if (showJumpToPageDialog) {
        JumpToPageDialog(
            currentPage = state.currentPage,
            onGoToPage = { target ->
                mainViewModel.onGoToPage(target)
                showJumpToPageDialog = false
            },
            onDismiss = { showJumpToPageDialog = false }
        )
    }

    // Detail Dialog
    state.selectedPoint?.let { point ->
        AlertDialog(
            onDismissRequest = { mainViewModel.onPointSelected(null) },
            title = { Text(point.nombrePunto, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Ubicación: ${point.municipio}, ${point.departamento}", fontWeight = FontWeight.SemiBold)
                    Text("Grupo Cultivo: ${point.tipoResiduo}", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    if (point.direccion.isNotBlank()) {
                        Text("Área Sembrada: ${point.direccion} Hectáreas")
                    }
                    if (point.horario.isNotBlank()) {
                        Text("Producción: ${point.horario} Toneladas")
                    }
                    if (point.latitud != 0.0 && point.longitud != 0.0) {
                        Text("Coordenadas GPS: Lat %.4f, Lon %.4f".format(point.latitud, point.longitud), style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                if (point.latitud != 0.0 && point.longitud != 0.0) {
                    Button(
                        onClick = {
                            val geoUri = Uri.parse("geo:${point.latitud},${point.longitud}?q=${point.latitud},${point.longitud}(${Uri.encode(point.nombrePunto)})")
                            val intent = Intent(Intent.ACTION_VIEW, geoUri)
                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${point.latitud},${point.longitud}"))
                                context.startActivity(webIntent)
                            }
                        }
                    ) {
                        Text("Cómo Llegar / Navegar")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { mainViewModel.onPointSelected(null) }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
fun PosconsumoCard(
    point: PosconsumoPoint,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = point.nombrePunto,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorite) {
                        Text(if (point.isFavorite) "★" else "☆", fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    AssistChip(
                        onClick = {},
                        label = { Text("${point.municipio}, ${point.departamento}", fontSize = 11.sp) }
                    )
                }
            }

            Text("Grupo: ${point.tipoResiduo}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            if (point.direccion.isNotBlank()) {
                Text("Área Sembrada: ${point.direccion} ha • Producción: ${point.horario} t", style = MaterialTheme.typography.bodySmall)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onClick) {
                    Text("Ver Detalles")
                }
            }
        }
    }
}

@Composable
fun JumpToPageDialog(
    currentPage: Int,
    onGoToPage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var pageInput by remember { mutableStateOf(currentPage.toString()) }
    val quickPages = listOf(1, 5, 10, 20, 50, 100, 200, 500)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar Página", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Página actual: $currentPage", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)

                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { pageInput = it },
                    label = { Text("Número de página") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Saltos rápidos:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(quickPages) { p ->
                        FilterChip(
                            selected = (pageInput == p.toString()),
                            onClick = { pageInput = p.toString() },
                            label = { Text("Pág $p") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = pageInput.toIntOrNull()
                    if (parsed != null && parsed >= 1) {
                        onGoToPage(parsed)
                    }
                }
            ) {
                Text("Ir a Página")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun EstadisticasView(
    puntos: List<PosconsumoPoint>,
    currentPage: Int
) {
    val catCounts = puntos.groupBy { it.tipoResiduo }.mapValues { it.value.size }
    val depCounts = puntos.groupBy { it.departamento }.mapValues { it.value.size }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().padding(4.dp)
    ) {
        item {
            Text("Estadísticas de la Página $currentPage (${puntos.size} registros de datos.gov.co):", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Distribución por Categoria / Grupo:", fontWeight = FontWeight.Bold)
                    catCounts.forEach { (cat, count) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(cat, style = MaterialTheme.typography.bodySmall)
                            Text("$count registros", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        }
                        LinearProgressIndicator(
                            progress = { if (puntos.isNotEmpty()) count.toFloat() / puntos.size else 0f },
                            modifier = Modifier.fillMaxWidth().height(6.dp)
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Distribución por Departamento:", fontWeight = FontWeight.Bold)
                    depCounts.forEach { (dep, count) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(dep, style = MaterialTheme.typography.bodySmall)
                            Text("$count registros", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
