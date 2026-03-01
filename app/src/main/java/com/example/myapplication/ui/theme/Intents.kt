package com.example.myapplication.ui.theme

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import java.net.URLEncoder

/**
 * Abre Google Maps en la ubicación del estudiante.
 * Si las coordenadas son válidas, las usa para mostrar un marcador. Si no, busca la dirección.
 * Si Google Maps no está instalado, abre el mapa en el navegador.
 */
fun openMap(context: Context, latitude: Double, longitude: Double, address: String) {
    val gmmIntentUri = if (latitude != 0.0 && longitude != 0.0) {
        Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude(${Uri.encode(address)})")
    } else {
        Uri.parse("geo:0,0?q=${Uri.encode(address)}")
    }
    
    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)

    // Intenta abrir con Google Maps si está instalado
    mapIntent.setPackage("com.google.android.apps.maps")
    if (mapIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(mapIntent)
    } else {
        // Si no, abre en el navegador
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(address)}"))
        context.startActivity(webIntent)
    }
}

/**
 * Abre WhatsApp para enviar un mensaje predefinido.
 * Si están instaladas ambas versiones (Normal y Business), muestra un selector.
 */
fun openWhatsApp(context: Context, student: Student) {
    try {
        val phoneNumber = student.phoneNumber.replace("+", "").replace(" ", "")
        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = Uri.parse("https://api.whatsapp.com/send?phone=$phoneNumber")

        val pm = context.packageManager
        val whatsappInstalled = try {
            pm.getPackageInfo("com.whatsapp", PackageManager.GET_ACTIVITIES)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }

        val whatsappBusinessInstalled = try {
            pm.getPackageInfo("com.whatsapp.w4b", PackageManager.GET_ACTIVITIES)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }

        when {
            whatsappInstalled && whatsappBusinessInstalled -> {
                val targetedIntents = mutableListOf<Intent>()
                val whatsappIntent = Intent(intent).setPackage("com.whatsapp")
                val businessIntent = Intent(intent).setPackage("com.whatsapp.w4b")
                targetedIntents.add(whatsappIntent)
                targetedIntents.add(businessIntent)

                val chooserIntent = Intent.createChooser(targetedIntents.removeAt(0), "Enviar mensaje con...")
                chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, targetedIntents.toTypedArray())
                context.startActivity(chooserIntent)
            }
            whatsappInstalled -> {
                intent.setPackage("com.whatsapp")
                context.startActivity(intent)
            }
            whatsappBusinessInstalled -> {
                intent.setPackage("com.whatsapp.w4b")
                context.startActivity(intent)
            }
            else -> {
                Toast.makeText(context, "No tienes WhatsApp instalado", Toast.LENGTH_SHORT).show()
            }
        }

    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Error al abrir WhatsApp", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Abre el marcador del teléfono con el número del cliente.
 */
fun callPhone(context: Context, phoneNumber: String) {
    val intent = Intent(Intent.ACTION_DIAL).apply {
        data = Uri.parse("tel:$phoneNumber")
    }
    context.startActivity(intent)
}
