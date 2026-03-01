package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.location.Geocoder
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.ui.theme.Student
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

class StudentViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Firebase.firestore
    private var userId: String? = null

    private val _students = MutableStateFlow<List<Student>>(emptyList())
    val students: StateFlow<List<Student>> = _students.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(Firebase.auth.currentUser != null)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _contactInfo = MutableStateFlow<Pair<String, String>?>(null)
    val contactInfo: StateFlow<Pair<String, String>?> = _contactInfo.asStateFlow()

    val totalRevenue: Double
        get() = _students.value.sumOf { it.totalPrice }

    init {
        Firebase.auth.addAuthStateListener { auth ->
            val user = auth.currentUser
            _isLoggedIn.value = user != null
            userId = user?.uid
            if (userId != null) {
                loadStudents()
            } else {
                _students.value = emptyList()
            }
        }
    }

    fun onContactSelected(name: String, number: String) {
        _contactInfo.value = name to number
    }

    fun dismissContactInfo() {
        _contactInfo.value = null
    }

    private fun loadStudents() {
        userId?.let {
            db.collection("users").document(it).collection("students")
                .addSnapshotListener { snapshot, e ->
                    if (e != null) {
                        // Handle error
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val studentList = snapshot.toObjects(Student::class.java)
                        _students.value = studentList
                    }
                }
        }
    }

    fun registerClass(studentId: String) {
        userId?.let {
            val studentRef = db.collection("users").document(it).collection("students").document(studentId)
            db.runTransaction { transaction ->
                val snapshot = transaction.get(studentRef)
                val student = snapshot.toObject(Student::class.java) ?: return@runTransaction
                if (student.classCount < student.totalClasses) {
                    val newClassCount = student.classCount + 1
                    val newClassDates = student.classDates.toMutableList().apply {
                        add(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                    }
                    transaction.update(studentRef, "classCount", newClassCount)
                    transaction.update(studentRef, "classDates", newClassDates)
                }
            }
        }
    }

    fun addStudent(clientName: String, studentName: String, address: String, phoneNumber: String, totalClasses: Int, totalPrice: Double, classDays: String, schedule: String) {
        userId?.let {
            viewModelScope.launch(Dispatchers.IO) {
                val geocoder = Geocoder(getApplication())
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        geocoder.getFromLocationName(address, 1) { addresses ->
                            val latitude = addresses.firstOrNull()?.latitude ?: 0.0
                            val longitude = addresses.firstOrNull()?.longitude ?: 0.0
                            val newStudent = Student(
                                id = UUID.randomUUID().toString(),
                                clientName = clientName, studentName = studentName, address = address, phoneNumber = phoneNumber,
                                latitude = latitude, longitude = longitude,
                                totalClasses = totalClasses, totalPrice = totalPrice,
                                classDays = classDays, schedule = schedule
                            )
                            db.collection("users").document(it).collection("students").document(newStudent.id).set(newStudent)
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        val addresses = geocoder.getFromLocationName(address, 1)
                        val latitude = addresses?.firstOrNull()?.latitude ?: 0.0
                        val longitude = addresses?.firstOrNull()?.longitude ?: 0.0
                        val newStudent = Student(
                            id = UUID.randomUUID().toString(),
                            clientName = clientName, studentName = studentName, address = address, phoneNumber = phoneNumber,
                            latitude = latitude, longitude = longitude,
                            totalClasses = totalClasses, totalPrice = totalPrice,
                            classDays = classDays, schedule = schedule
                        )
                        db.collection("users").document(it).collection("students").document(newStudent.id).set(newStudent)
                    }
                } catch (e: Exception) {
                    // Fallback en caso de error: crear el estudiante sin coordenadas
                    val newStudent = Student(
                        id = UUID.randomUUID().toString(),
                        clientName = clientName, studentName = studentName, address = address, phoneNumber = phoneNumber,
                        latitude = 0.0, longitude = 0.0, // Coordenadas de respaldo
                        totalClasses = totalClasses, totalPrice = totalPrice,
                        classDays = classDays, schedule = schedule
                    )
                    db.collection("users").document(it).collection("students").document(newStudent.id).set(newStudent)
                    e.printStackTrace()
                }
            }
        }
    }

    fun removeStudent(studentId: String) {
        userId?.let { 
            db.collection("users").document(it).collection("students").document(studentId).delete()
        }
    }

    fun resetStudent(studentId: String) {
        userId?.let {
            db.collection("users").document(it).collection("students").document(studentId)
                .update("classCount", 0, "classDates", emptyList<String>())
        }
    }

    fun editStudent(studentId: String, newPhoneNumber: String, newTotalClasses: Int, newTotalPrice: Double) {
        userId?.let {
            db.collection("users").document(it).collection("students").document(studentId)
                .update("phoneNumber", newPhoneNumber, "totalClasses", newTotalClasses, "totalPrice", newTotalPrice)
        }
    }
}
