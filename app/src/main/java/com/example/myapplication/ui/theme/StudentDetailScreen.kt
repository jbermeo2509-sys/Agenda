package com.example.myapplication.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.ui.viewmodel.StudentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailScreen(
    studentId: String,
    navController: NavController,
    viewModel: StudentViewModel,
    onEditClicked: () -> Unit
) {
    val students by viewModel.students.collectAsState()
    val student = students.find { it.id == studentId }
    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(student?.studentName ?: "Detalles del Alumno") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.resetStudent(studentId) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reiniciar Mes", tint = MaterialTheme.colorScheme.secondary)
                    }
                    IconButton(onClick = onEditClicked) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar Contrato", tint = MaterialTheme.colorScheme.secondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        student?.let { studentData ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Cliente: ${studentData.clientName}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = "Teléfono: ${studentData.phoneNumber}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        Text(text = "Días de clase: ${studentData.classDays}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        Text(text = "Horario: ${studentData.schedule}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    }
                    IconButton(onClick = { openWhatsApp(context, studentData) }) {
                        Icon(Icons.Default.Message, contentDescription = "Mensaje de WhatsApp", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Dirección: ${studentData.address}",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = { openMap(context, studentData.latitude, studentData.longitude, studentData.address) }) {
                        Icon(Icons.Default.Place, contentDescription = "Abrir en Google Maps", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = { callPhone(context, studentData.phoneNumber) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                    Text("Llamar al Cliente", color = MaterialTheme.colorScheme.onPrimary)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Clases: ${studentData.classCount}/${studentData.totalClasses}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (studentData.classCount < studentData.totalClasses) MaterialTheme.colorScheme.primary else Silver
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Precio del paquete: $${studentData.totalPrice}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.registerClass(studentData.id) },
                        enabled = studentData.classCount < studentData.totalClasses,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Registrar Clase", color = MaterialTheme.colorScheme.onPrimary)
                    }
                    Button(
                        onClick = { openWhatsApp(context, studentData) },
                        enabled = studentData.classCount == studentData.totalClasses,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Cobrar", color = MaterialTheme.colorScheme.onSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Historial de Clases:", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                LazyColumn {
                    itemsIndexed(studentData.classDates) { index, date ->
                        Text(
                            text = "Clase ${index + 1}: $date",
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        if (index < studentData.classDates.lastIndex) {
                            Divider()
                        }
                    }
                }
            }
        }
    }
}
