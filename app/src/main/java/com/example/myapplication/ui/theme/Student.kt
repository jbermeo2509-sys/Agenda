package com.example.myapplication.ui.theme

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class Student(
    val id: String = "",
    val clientName: String = "",
    val studentName: String = "",
    val address: String = "",
    val phoneNumber: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val classCount: Int = 0,
    val totalClasses: Int = 0,
    val classDates: List<String> = emptyList(),
    val totalPrice: Double = 0.0,
    val classDays: String = "",
    val schedule: String = ""
)
