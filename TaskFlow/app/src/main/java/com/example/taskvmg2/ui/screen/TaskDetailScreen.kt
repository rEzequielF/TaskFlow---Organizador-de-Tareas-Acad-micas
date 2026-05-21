package com.example.taskvmg2.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.taskvmg2.ui.model.Priority
import com.example.taskvmg2.ui.model.Task
import com.example.taskvmg2.ui.viewmodel.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    navController: NavController,
    taskId: Int,
    viewModel: TaskViewModel = viewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(taskId) {
        if (taskId == -1) {
            viewModel.clearForm()
        } else {
            viewModel.loadTask(taskId)
        }
    }

    val id by viewModel.id.collectAsState()
    val title by viewModel.title.collectAsState()
    val completed by viewModel.completed.collectAsState()
    val priority by viewModel.priority.collectAsState()

    var priorityExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (taskId == -1) "Nueva Tarea" else "Editar Tarea") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Detalles",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    // ID is shown only when editing an existing task
                    if (taskId != -1) {
                        OutlinedTextField(
                            value = id,
                            onValueChange = { viewModel.onIdChange(it) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("ID") },
                            leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            enabled = false // always read‑only
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { viewModel.onTitleChange(it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Título") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Selector de Prioridad
                    ExposedDropdownMenuBox(
                        expanded = priorityExpanded,
                        onExpandedChange = { priorityExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = priority.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Prioridad") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = priorityExpanded,
                            onDismissRequest = { priorityExpanded = false }
                        ) {
                            Priority.values().forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p.name) },
                                    onClick = {
                                        viewModel.onPriorityChange(p)
                                        priorityExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = { navController.popBackStack() }
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cancelar")
                        }
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                // For a new task we generate the ID automatically.
                                val newId = if (taskId == -1) {
                                    // Get the max existing id and add 1 (or start at 1)
                                    val currentIds = viewModel.tasks.value.map { it.id }
                                    (currentIds.maxOrNull() ?: 0) + 1
                                } else {
                                    id.toIntOrNull()
                                }
                                if (newId != null && title.isNotBlank()) {
                                    viewModel.addTask(
                                        Task(
                                            id = newId,
                                            title = title,
                                            completed = completed,
                                            priority = priority
                                        )
                                    )
                                    navController.popBackStack()
                                } else {
                                    Toast.makeText(context, "Verifique los datos", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardar")
                        }
                    }
                }
            }
        }
    }
}