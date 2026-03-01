package com.example.myapplication.ui.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun AddStudentDialog(
    contactName: String,
    contactNumber: String,
    onDismiss: () -> Unit,
    onStudentAdd: (Student) -> Unit
) {
    var studentName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var totalClasses by remember { mutableStateOf("") }
    var totalPrice by remember { mutableStateOf("") }
    var classDays by remember { mutableStateOf("") }
    var schedule by remember { mutableStateOf("") }

    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        title = { Text("Añadir Nuevo Estudiante", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column {
                TextField(value = contactName, onValueChange = {}, label = { Text("Nombre del Cliente") }, enabled = false)
                Spacer(modifier = Modifier.height(8.dp))
                TextField(value = studentName, onValueChange = { studentName = it }, label = { Text("Nombre del Alumno") })
                Spacer(modifier = Modifier.height(8.dp))
                TextField(value = address, onValueChange = { address = it }, label = { Text("Dirección") })
                Spacer(modifier = Modifier.height(8.dp))
                TextField(value = contactNumber, onValueChange = {}, label = { Text("Número de Teléfono") }, enabled = false)
                Spacer(modifier = Modifier.height(8.dp))
                TextField(value = classDays, onValueChange = { classDays = it }, label = { Text("Días de clase") })
                Spacer(modifier = Modifier.height(8.dp))
                TextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Horario") })
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = totalClasses,
                    onValueChange = { totalClasses = it },
                    label = { Text("Total de Clases") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = totalPrice,
                    onValueChange = { totalPrice = it },
                    label = { Text("Precio Total del Paquete") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newStudent = Student(
                        clientName = contactName,
                        studentName = studentName,
                        address = address,
                        phoneNumber = contactNumber,
                        totalClasses = totalClasses.toIntOrNull() ?: 0,
                        totalPrice = totalPrice.toDoubleOrNull() ?: 0.0,
                        classDays = classDays,
                        schedule = schedule
                    )
                    onStudentAdd(newStudent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Añadir", color = MaterialTheme.colorScheme.onPrimary)
            }
        },
        dismissButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                Text("Cancelar", color = MaterialTheme.colorScheme.onSecondary)
            }
        }
    )
}
