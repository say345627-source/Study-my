package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SubjectEntity
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVideoScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var youtubeUrl by remember { mutableStateOf("") }
    var selectedGrade by remember { mutableStateOf("9th") }
    var subjects by remember { mutableStateOf<List<SubjectEntity>>(emptyList()) }
    var selectedSubjectId by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("20 دقيقة") }
    var message by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedGrade) {
        val list = viewModel.subjects.first() // or specific query
        subjects = list.filter { it.grade == selectedGrade }
        if (subjects.isNotEmpty() && (selectedSubjectId.isEmpty() || subjects.none { it.id == selectedSubjectId })) {
            selectedSubjectId = subjects.first().id
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إضافة فيديو تعليمي جديد") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "بيانات الدرس",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("اسم الفيديو / الدرس") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = youtubeUrl,
                onValueChange = { youtubeUrl = it },
                label = { Text("رابط يوتيوب (YouTube URL)") },
                placeholder = { Text("https://www.youtube.com/watch?v=...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Text(
                text = "المرحلة الدراسية:",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { selectedGrade = "9th" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selectedGrade == "9th") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text("🎒 التاسع")
                }
                OutlinedButton(
                    onClick = { selectedGrade = "baccalaureate" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selectedGrade == "baccalaureate") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text("🎓 البكالوريا")
                }
            }

            Text(
                text = "اختر المادة:",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            // Subject selection chips / buttons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                subjects.forEach { subject ->
                    OutlinedButton(
                        onClick = { selectedSubjectId = subject.id },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selectedSubjectId == subject.id) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Text(subject.name)
                    }
                }
            }

            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it },
                label = { Text("مدة الدرس (مثال: 25 دقيقة)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            if (message != null) {
                Text(
                    text = message!!,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (title.isBlank() || youtubeUrl.isBlank() || selectedSubjectId.isBlank()) {
                        message = "الرجاء تعبئة كافة الحقول المطلوبة"
                        return@Button
                    }
                    scope.launch {
                        val res = viewModel.addVideo(title, youtubeUrl, selectedSubjectId, selectedGrade, duration)
                        if (res.isSuccess) {
                            message = "تمت إضافة الفيديو بنجاح! ✔"
                            title = ""
                            youtubeUrl = ""
                        } else {
                            message = "حدث خطأ أثناء الإضافة"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("إضافة الفيديو للمنهج", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
