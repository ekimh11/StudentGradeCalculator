package com.example.kotlin_app

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kotlin_app.model.Student
import com.example.kotlin_app.ui.theme.KotlinappTheme
import com.example.kotlin_app.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KotlinappTheme {
                SmartGradeApp(viewModel)
            }
        }
    }
}

@Composable
fun SmartGradeApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val students by viewModel.students.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") {
            DashboardScreen(
                onFileSelected = { uri ->
                    viewModel.loadExcelFile(context, uri)
                    navController.navigate("results")
                },
                isLoading = isLoading
            )
        }
        composable("results") {
            ResultsScreen(
                students = students,
                onBack = { navController.popBackStack() },
                onExportPdf = { uri ->
                    viewModel.exportToPdf(context, uri)
                },
                isLoading = isLoading
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(onFileSelected: (Uri) -> Unit, isLoading: Boolean) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { onFileSelected(it) }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Smart Grade Calculator") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Welcome, Teacher!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Upload an Excel file to calculate grades automatically.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))
            
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = { launcher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") },
                    modifier = Modifier.height(56.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload Excel File")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    students: List<Student>,
    onBack: () -> Unit,
    onExportPdf: (Uri) -> Unit,
    isLoading: Boolean
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        uri?.let { onExportPdf(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Results") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { launcher.launch("Grades_Report.pdf") }) {
                        Icon(Icons.Default.Share, contentDescription = "Export PDF")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                item {
                    StudentHeaderRow()
                }
                items(students) { student ->
                    StudentRow(student)
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun StudentHeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Name", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold)
        Text("Total", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Grade", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StudentRow(student: Student) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(2f)) {
            Text(student.name, fontWeight = FontWeight.Medium)
            Text(student.matricule, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
        Text("%.1f".format(student.totalScore), modifier = Modifier.weight(1f))
        Text(
            student.grade,
            modifier = Modifier.weight(1f),
            color = if (student.grade == "F") Color.Red else Color.Unspecified,
            fontWeight = FontWeight.Bold
        )
    }
}
