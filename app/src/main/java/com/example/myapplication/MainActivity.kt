package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.theme.AddStudentDialog
import com.example.myapplication.ui.theme.CalendarScreen
import com.example.myapplication.ui.theme.EditStudentDialog
import com.example.myapplication.ui.theme.ElegantTheme
import com.example.myapplication.ui.theme.LoginScreen
import com.example.myapplication.ui.theme.Student
import com.example.myapplication.ui.theme.StudentDashboard
import com.example.myapplication.ui.theme.StudentDetailScreen
import com.example.myapplication.ui.theme.SummaryScreen
import com.example.myapplication.ui.viewmodel.StudentViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class MainActivity : ComponentActivity() {

    private val studentViewModel: StudentViewModel by viewModels { StudentViewModelFactory(application) }
    private lateinit var googleSignInClient: GoogleSignInClient

    private val selectContactLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val contactUri = result.data?.data ?: return@registerForActivityResult
            val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER)
            contentResolver.query(contactUri, projection, null, null, null)?.use {
                if (it.moveToFirst()) {
                    val name = it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME))
                    val number = it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                    studentViewModel.onContactSelected(name, number)
                }
            }
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (isGranted) {
            val intent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
            selectContactLauncher.launch(intent)
        }
    }

    private val signInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        if (task.isSuccessful) {
            val account = task.result
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            Firebase.auth.signInWithCredential(credential)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        setContent {
            val isLoggedIn by studentViewModel.isLoggedIn.collectAsState()

            ElegantTheme {
                if (!isLoggedIn) {
                    LoginScreen(onSignInClick = { signInLauncher.launch(googleSignInClient.signInIntent) })
                } else {
                    AppContent(viewModel = studentViewModel, requestPermissionLauncher = requestPermissionLauncher)
                }
            }
        }
    }
}

@Composable
fun AppContent(viewModel: StudentViewModel, requestPermissionLauncher: ActivityResultLauncher<String>) {
    val contactInfo by viewModel.contactInfo.collectAsState()
    var studentToEdit by rememberSaveable { mutableStateOf<Student?>(null) }

    contactInfo?.let {
        AddStudentDialog(
            contactName = it.first,
            contactNumber = it.second,
            onDismiss = { viewModel.dismissContactInfo() },
            onStudentAdd = { newStudent ->
                viewModel.addStudent(
                    clientName = newStudent.clientName,
                    studentName = newStudent.studentName,
                    address = newStudent.address,
                    phoneNumber = newStudent.phoneNumber,
                    totalClasses = newStudent.totalClasses,
                    totalPrice = newStudent.totalPrice,
                    classDays = newStudent.classDays,
                    schedule = newStudent.schedule
                )
                viewModel.dismissContactInfo()
            }
        )
    }

    studentToEdit?.let {
        EditStudentDialog(
            student = it,
            onDismiss = { studentToEdit = null },
            onConfirm = { newPhoneNumber, newTotalClasses, newTotalPrice ->
                viewModel.editStudent(it.id, newPhoneNumber, newTotalClasses, newTotalPrice)
                studentToEdit = null
            }
        )
    }

    AppNavigation(viewModel = viewModel, requestPermissionLauncher = requestPermissionLauncher, onEditStudentRequest = { studentToEdit = it })
}

@Composable
fun AppNavigation(
    viewModel: StudentViewModel,
    requestPermissionLauncher: ActivityResultLauncher<String>,
    onEditStudentRequest: (Student) -> Unit
) {
    val navController = rememberNavController()
    val students by viewModel.students.collectAsState()

    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") {
            StudentDashboard(
                students = students,
                onStudentClicked = { studentId ->
                    navController.navigate("studentDetail/$studentId")
                },
                onAddStudentClicked = {
                    requestPermissionLauncher.launch(android.Manifest.permission.READ_CONTACTS)
                },
                onRemoveStudentClicked = { studentId ->
                    viewModel.removeStudent(studentId)
                },
                onSummaryClicked = { navController.navigate("summary") },
                onCalendarClicked = { navController.navigate("calendar") }
            )
        }
        composable("studentDetail/{studentId}") { backStackEntry ->
            backStackEntry.arguments?.getString("studentId")?.let { studentId ->
                StudentDetailScreen(
                    studentId = studentId,
                    navController = navController,
                    viewModel = viewModel,
                    onEditClicked = {
                        val student = students.find { it.id == studentId }
                        if (student != null) {
                            onEditStudentRequest(student)
                        }
                    }
                )
            }
        }
        composable("summary") {
            SummaryScreen(navController = navController, viewModel = viewModel)
        }
        composable("calendar") {
            CalendarScreen(navController = navController, viewModel = viewModel)
        }
    }
}
