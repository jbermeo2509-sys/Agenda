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
fun EditStudentDialog(
    student: Student,
    onDismiss: () -> Unit,
    onConfirm: (newPhoneNumber: String, newTotalClasses: Int, newTotalPrice: Double) -> Unit
) {
    var phoneNumber by remember { mutableStateOf(student.phoneNumber) }
    var totalClasses by remember { mutableStateOf(student.totalClasses.toString()) }
    var totalPrice by remember { mutableStateOf(student.totalPrice.toString()) }

    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        title = { Text("Editar Contrato de ${student.studentName}", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column {
                TextField(value = phoneNumber, onValueChange = { phoneNumber = it }, label = { Text("Número de Teléfono") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = totalClasses,
                    onValueChange = { totalClasses = it },
                    label = { Text("Nuevo Total de Clases") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = totalPrice,
                    onValueChange = { totalPrice = it },
                    label = { Text("Nuevo Precio Total") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        phoneNumber,
                        totalClasses.toIntOrNull() ?: student.totalClasses,
                        totalPrice.toDoubleOrNull() ?: student.totalPrice
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Guardar Cambios", color = MaterialTheme.colorScheme.onPrimary)
            }
        },
        dismissButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                Text("Cancelar", color = MaterialTheme.colorScheme.onSecondary)
            }
        }
    )
}
