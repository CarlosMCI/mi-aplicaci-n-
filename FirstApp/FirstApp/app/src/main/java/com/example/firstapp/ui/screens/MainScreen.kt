package com.example.firstapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firstapp.domain.model.Tarea
import com.example.firstapp.viewModel.MainViewModel

@Composable
fun MainAppContainer(viewModel: MainViewModel) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Tareas", "Responsables")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = Color.White,
            contentColor = Color(0xFF6750A4)
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = tabIndex == index,
                    onClick = { tabIndex = index },
                    text = { Text(title, fontWeight = FontWeight.Bold) }
                )
            }
        }

        when (tabIndex) {
            0 -> TareasTab(viewModel)
            1 -> ResponsablesTab(viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TareasTab(viewModel: MainViewModel) {
    val state = viewModel.uiState
    var expanded by remember { mutableStateOf(false) }

    // Filtro de tareas en tiempo real
    val tareasFiltradas = state.tareas.filter {
        it.nombre.contains(state.queryBusquedaTarea, ignoreCase = true)
    }

    LaunchedEffect(Unit) {
        viewModel.sincronizarConNube()
        viewModel.cargarResponsables()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Gestión de Tareas", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(12.dp))

        // --- FORMULARIO PARA AGREGAR/EDITAR ---
        TextField(
            value = state.description,
            onValueChange = { viewModel.onDescripcionChange(it) },
            label = { Text("Nombre de la tarea") },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(unfocusedContainerColor = Color(0xFFF3EDF7))
        )

        Spacer(modifier = Modifier.height(8.dp))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            val responsableSeleccionado = state.listaResponsables.find { it.id == state.responsableIdSeleccionado }
            val textoMostrar = responsableSeleccionado?.let { "${it.nombre} ${it.apellido_paterno}" } ?: "Seleccionar Responsable"

            TextField(
                value = textoMostrar,
                onValueChange = {},
                readOnly = true,
                label = { Text("Responsable") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth(),
                colors = TextFieldDefaults.colors(unfocusedContainerColor = Color(0xFFF3EDF7))
            )

            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                state.listaResponsables.forEach { resp ->
                    DropdownMenuItem(
                        text = { Text("${resp.nombre} ${resp.apellido_paterno}") },
                        onClick = {
                            resp.id?.let { viewModel.onResponsableChange(it) }
                            expanded = false
                        }
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = state.marca, onCheckedChange = { viewModel.marcador(it) })
            Text("¿Está completada?")
        }

        Button(
            onClick = { viewModel.agregarTarea() },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
        ) {
            Text(if (state.editarTarea != null) "GUARDAR CAMBIOS" else "AGREGAR TAREA")
        }

        if (state.editarTarea != null) {
            TextButton(onClick = { viewModel.cancelarEdicion() }, modifier = Modifier.fillMaxWidth()) {
                Text("Cancelar Edición", color = Color.Red)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        // --- BUSCADOR DE TAREAS ---
        OutlinedTextField(
            value = state.queryBusquedaTarea,
            onValueChange = { viewModel.onQueryTareaChange(it) },
            label = { Text("Buscar tarea...") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // --- LISTA DE TAREAS ---
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(tareasFiltradas) { tarea ->
                val nombreResp = state.listaResponsables.find { it.id == tarea.responsableId }?.nombre ?: "Sin asignar"
                ListItem(
                    headlineContent = { Text(tarea.nombre) },
                    supportingContent = { Text("Responsable: $nombreResp") },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { viewModel.seleccionarParaEditar(tarea) }) {
                                Icon(Icons.Default.Edit, "Editar", tint = Color.Gray)
                            }
                            IconButton(onClick = { viewModel.eliminarTarea(tarea) }) {
                                Icon(Icons.Default.Delete, "Borrar", tint = Color(0xFFB00020))
                            }
                        }
                    },
                    leadingContent = { Text(if (tarea.esCompletada) "✅" else "⏳") }
                )
                HorizontalDivider(thickness = 0.5.dp)
            }
        }
    }
}

@Composable
fun ResponsablesTab(viewModel: MainViewModel) {
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

    val listaFiltrada = state.listaResponsables.filter {
        it.nombre.contains(state.queryBusqueda, ignoreCase = true) ||
                it.apellido_paterno.contains(state.queryBusqueda, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Nuevo Responsable", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        CustomLilaField("Nombre", state.resNombre) { viewModel.onResNombreChange(it) }
        CustomLilaField("Apellido Paterno", state.resApPaterno) { viewModel.onResApPaternoChange(it) }
        CustomLilaField("Apellido Materno", state.resApMaterno) { viewModel.onResApMaternoChange(it) }
        CustomLilaField("Edad", state.resEdad) { viewModel.onResEdadChange(it) }
        CustomLilaField("Teléfono", state.resTelefono) { viewModel.onResTelefonoChange(it) }
        CustomLilaField("Email", state.resEmail) { viewModel.onResEmailChange(it) }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { viewModel.guardarResponsable() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
        ) {
            Text(if (state.responsableAEditar != null) "Guardar Cambios" else "Añadir Responsable")
        }

        if (state.responsableAEditar != null) {
            TextButton(onClick = { viewModel.limpiarFormularioRes() }, modifier = Modifier.fillMaxWidth()) {
                Text("Cancelar Edición", color = Color.Red)
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

        OutlinedTextField(
            value = state.queryBusqueda,
            onValueChange = { viewModel.onQueryChange(it) },
            label = { Text("Buscar responsable...") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (listaFiltrada.isEmpty() && state.queryBusqueda.isNotEmpty()) {
            Text("No se encontraron resultados", color = Color.Gray, modifier = Modifier.padding(8.dp))
        }

        listaFiltrada.forEach { res ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFBF8FD))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${res.nombre} ${res.apellido_paterno}", fontWeight = FontWeight.Bold)
                        Text(res.email, fontSize = 12.sp, color = Color.Gray)
                    }
                    IconButton(onClick = { viewModel.prepararEdicionRes(res) }) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF6750A4))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(60.dp))
    }
}

@Composable
fun CustomLilaField(label: String, value: String, onValueChange: (String) -> Unit) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = Color(0xFFE8E1EA),
            focusedContainerColor = Color(0xFFE8E1EA)
        ),
        shape = RoundedCornerShape(8.dp)
    )
}