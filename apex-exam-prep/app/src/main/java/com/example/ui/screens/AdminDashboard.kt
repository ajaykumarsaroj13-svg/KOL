package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.viewmodel.MainViewModel

@Composable
fun AdminPanelMainScreen(viewModel: MainViewModel) {
    var adminSectionTab by remember { mutableStateOf(0) } // 0 = Dashboard Stats, 1 = Subjects & Chapters, 2 = Question Pool, 3 = Test Builder, 4 = Videos & Notes, 5 = Banners & Alerts

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Apex Admin Control Tower",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Dynamic real-time platform database management suite.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        // Horizontal navigation tabs for admin sections
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf("Dashboard Stats", "Subjects & Chapters", "Question Pool", "Test Builder", "Videos & Notes", "Banners & Alerts")
            items(tabs.size) { index ->
                val selected = adminSectionTab == index
                FilterChip(
                    selected = selected,
                    onClick = { adminSectionTab = index },
                    label = { Text(tabs[index]) },
                    modifier = Modifier.testTag("admin_chip_num_$index")
                )
            }
        }

        Divider()

        Box(modifier = Modifier.weight(1f)) {
            when (adminSectionTab) {
                0 -> AdminDashboardStatsSection(viewModel)
                1 -> AdminSubjectsChaptersSection(viewModel)
                2 -> AdminQuestionPoolSection(viewModel)
                3 -> AdminTestBuilderSection(viewModel)
                4 -> AdminVideosNotesSection(viewModel)
                5 -> AdminBannersAlertsSection(viewModel)
            }
        }
    }
}

@Composable
fun AdminDashboardStatsSection(viewModel: MainViewModel) {
    val subjects by viewModel.subjects.collectAsState()
    val chapters by viewModel.chapters.collectAsState()
    val questions by viewModel.questions.collectAsState()
    val tests by viewModel.mockTests.collectAsState()
    val attempts by viewModel.testAttempts.collectAsState()

    var mockNotifyText by remember { mutableStateOf("") }
    var showPushAlert by remember { mutableStateOf(false) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Text(text = "Aggregated Real-time Database Metrics", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }

        // Metrics grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Card(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Total Students", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "252 Active", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                    Card(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Mock Tests Available", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "${tests.size} Active", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Card(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Syllabus Subjects", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "${subjects.size} Bound", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                    Card(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Equations & Questions", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "${questions.size} Solved", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }

        // Send simulated announcements
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Broadcasting Push Notification Terminal", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                    OutlinedTextField(
                        value = mockNotifyText,
                        onValueChange = { mockNotifyText = it },
                        placeholder = { Text("Write flash announcement (e.g. JEE/NDA registrations extended...)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notif_box"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = {
                            if (mockNotifyText.isNotBlank()) {
                                showPushAlert = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_send_notif_button")
                    ) {
                        Text("Broadcast Notification Now")
                    }
                }
            }
        }

        // Student lists mockup management
        item {
            Text(text = "Verified student roster and account bans", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val students = listOf(
                        Triple("Rahul Sharma (IIT Aspirant)", "rahul@gmail.com", "Active"),
                        Triple("Major Amit Kumar (NDA Prep)", "amit.nda@gov.in", "Active"),
                        Triple("Priya Venkat (IISER Candidate)", "priya@gmail.com", "Active"),
                        Triple("SpamUser Bot Account", "spambot@robot.ru", "Banned")
                    )
                    students.forEach { (name, email, status) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = "$email • Class 12", fontSize = 11.sp, color = Color.Gray)
                            }
                            AssistChip(
                                onClick = { /* Simulator Ban switch */ },
                                label = { Text(if (status == "Active") "Account Safe" else "Revoked access") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (status == "Active") Icons.Default.CheckCircle else Icons.Default.Block,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (status == "Active") Color(0xFF137333) else Color.Red
                                    )
                                }
                            )
                        }
                        Divider()
                    }
                }
            }
        }
    }

    if (showPushAlert) {
        AlertDialog(
            onDismissRequest = { showPushAlert = false },
            title = { Text("Broadcast Success") },
            text = { Text("Database triggered! Real-time alerts successfully pushed to all 252 registered mobile app users:\n\n\"$mockNotifyText\"") },
            confirmButton = {
                TextButton(onClick = {
                    showPushAlert = false
                    mockNotifyText = ""
                }) { Text("Confirm Dismiss") }
            }
        )
    }
}

@Composable
fun AdminSubjectsChaptersSection(viewModel: MainViewModel) {
    val subjects by viewModel.subjects.collectAsState()
    val chapters by viewModel.chapters.collectAsState()

    var subjectName by remember { mutableStateOf("") }
    var courseTag by remember { mutableStateOf("JEE Main") }
    var chapterName by remember { mutableStateOf("") }
    var selectedSubjectIdForChapter by remember { mutableStateOf<Long?>(null) }
    var orderIndexStr by remember { mutableStateOf("1") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Add New Subject", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = { subjectName = it },
                        label = { Text("Subject Line (e.g. Inorganic Chemistry, English)") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_subject_name_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    val coursesList = listOf("JEE Main", "JEE Advanced", "NDA", "IISER", "Class 11", "Class 12")
                    var dropdownExpanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { dropdownExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Assign Course Syllabus: $courseTag")
                        }
                        DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                            coursesList.forEach { tag ->
                                DropdownMenuItem(
                                    text = { Text(tag) },
                                    onClick = {
                                        courseTag = tag
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (subjectName.isNotBlank()) {
                                viewModel.createSubject(subjectName, courseTag)
                                subjectName = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_subject_button")
                    ) {
                        Text("Add Subject to Database")
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Add New Chapter", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = chapterName,
                        onValueChange = { chapterName = it },
                        label = { Text("Chapter Title (e.g. Chemical Bonding)") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_chapter_name_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    var subjectDropdownExpanded by remember { mutableStateOf(false) }
                    val currentSelectedSubject = subjects.find { it.id == selectedSubjectIdForChapter }
                    Box {
                        OutlinedButton(onClick = { subjectDropdownExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(currentSelectedSubject?.name?.let { "Target Subject: $it [${currentSelectedSubject.courseTag}]" } ?: "Select target subject library")
                        }
                        DropdownMenu(expanded = subjectDropdownExpanded, onDismissRequest = { subjectDropdownExpanded = false }) {
                            if (subjects.isEmpty()) {
                                DropdownMenuItem(text = { Text("No subjects. Please add subject first.") }, onClick = {})
                            } else {
                                subjects.forEach { sub ->
                                    DropdownMenuItem(
                                        text = { Text("${sub.name} (${sub.courseTag})") },
                                        onClick = {
                                            selectedSubjectIdForChapter = sub.id
                                            subjectDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = orderIndexStr,
                        onValueChange = { orderIndexStr = it },
                        label = { Text("Syllabus Order Index Index (e.g. 1, 2, 3)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            val subId = selectedSubjectIdForChapter
                            val indexVal = orderIndexStr.toIntOrNull() ?: 1
                            if (chapterName.isNotBlank() && subId != null) {
                                viewModel.createChapter(subId, chapterName, indexVal)
                                chapterName = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_chapter_button"),
                        enabled = selectedSubjectIdForChapter != null
                    ) {
                        Text("Append Chapter under selected Subject")
                    }
                }
            }
        }

        // Config lists
        item {
            Text(text = "Syllabus Structure Overview", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }

        items(subjects) { sub ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "${sub.name} (${sub.courseTag})", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { viewModel.deleteSubject(sub) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                    val subChaps = chapters.filter { it.subjectId == sub.id }
                    if (subChaps.isEmpty()) {
                        Text(text = "No chapters declared", fontSize = 11.sp, color = Color.Gray)
                    } else {
                        subChaps.forEach { chap ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 8.dp, top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "• Chapter ${chap.orderIndex}: ${chap.name}", fontSize = 12.sp)
                                IconButton(onClick = { viewModel.deleteChapter(chap) }, modifier = Modifier.size(24.dp)) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Delete chap", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminQuestionPoolSection(viewModel: MainViewModel) {
    val chapters by viewModel.chapters.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val questions by viewModel.questions.collectAsState()

    var chapterIdValue by remember { mutableStateOf<Long?>(null) }
    var qType by remember { mutableStateOf("MCQ") }
    var questionText by remember { mutableStateOf("") }
    var optionA by remember { mutableStateOf("") }
    var optionB by remember { mutableStateOf("") }
    var optionC by remember { mutableStateOf("") }
    var optionD by remember { mutableStateOf("") }
    var correctAns by remember { mutableStateOf("") }
    var explanation by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf("Medium") }
    var tags by remember { mutableStateOf("") }
    var isPyq by remember { mutableStateOf(false) }
    var pyqYearStr by remember { mutableStateOf("") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Insert Question into Pool", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                    // Chapter binding picker selection
                    var dropdownChapExpanded by remember { mutableStateOf(false) }
                    val activeChap = chapters.find { it.id == chapterIdValue }
                    Box {
                        OutlinedButton(onClick = { dropdownChapExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(activeChap?.let { "Unit: ${it.name}" } ?: "Select Chapter target context")
                        }
                        DropdownMenu(expanded = dropdownChapExpanded, onDismissRequest = { dropdownChapExpanded = false }) {
                            chapters.forEach { chap ->
                                val subName = subjects.find { it.id == chap.subjectId }?.name ?: "S"
                                DropdownMenuItem(
                                    text = { Text("$subName | ${chap.name}") },
                                    onClick = {
                                        chapterIdValue = chap.id
                                        dropdownChapExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Question type toggler
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = qType == "MCQ", onClick = { qType = "MCQ" }, label = { Text("MCQ") })
                        FilterChip(selected = qType == "Numerical", onClick = { qType = "Numerical" }, label = { Text("Numerical") })
                        FilterChip(selected = qType == "Integer", onClick = { qType = "Integer" }, label = { Text("Integer") })
                    }

                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        label = { Text("Question prompt text formulas etc") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (qType == "MCQ") {
                        OutlinedTextField(value = optionA, onValueChange = { optionA = it }, label = { Text("Option A") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        OutlinedTextField(value = optionB, onValueChange = { optionB = it }, label = { Text("Option B") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        OutlinedTextField(value = optionC, onValueChange = { optionC = it }, label = { Text("Option C") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        OutlinedTextField(value = optionD, onValueChange = { optionD = it }, label = { Text("Option D") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    }

                    OutlinedTextField(
                        value = correctAns,
                        onValueChange = { correctAns = it },
                        label = { Text(if (qType == "MCQ") "Correct Answer Option key (A, B, C or D)" else "Correct Numerical / Integer value") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_correct_answer_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = explanation,
                        onValueChange = { explanation = it },
                        label = { Text("Step-by-step solved derivation explanation") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Classify as Previous Year Question (PYQ)")
                        Switch(checked = isPyq, onCheckedChange = { isPyq = it })
                    }

                    if (isPyq) {
                        OutlinedTextField(
                            value = pyqYearStr,
                            onValueChange = { pyqYearStr = it },
                            label = { Text("PYQ Exam Year (e.g. 2024)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Button(
                        onClick = {
                            val activeChId = chapterIdValue ?: 0L
                            val pyqYearVal = pyqYearStr.toIntOrNull()
                            val examTagVal = subjects.find { it.id == chapters.find { c -> c.id == activeChId }?.subjectId }?.courseTag ?: "Unknown"

                            viewModel.createQuestion(
                                chapterId = activeChId,
                                type = qType,
                                questionText = questionText,
                                optionA = optionA,
                                optionB = optionB,
                                optionC = optionC,
                                optionD = optionD,
                                correctAnswer = correctAns,
                                explanation = explanation,
                                difficulty = difficulty,
                                tags = tags,
                                isPyq = isPyq,
                                pyqYear = pyqYearVal,
                                examTag = examTagVal
                            )

                            // Clear entries
                            questionText = ""
                            optionA = ""
                            optionB = ""
                            optionC = ""
                            optionD = ""
                            correctAns = ""
                            explanation = ""
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_question_button"),
                        enabled = chapterIdValue != null && questionText.isNotBlank() && correctAns.isNotBlank()
                    ) {
                        Text("Add Equation to Chapter Pool")
                    }
                }
            }
        }

        // Questions viewer
        item {
            Text(text = "Active Questions database (${questions.size} entries)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }

        items(questions) { q ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Type: ${q.type} • Exam tag: ${q.examTag ?: "N/A"}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    Text(text = q.questionText, fontWeight = FontWeight.Bold)
                    Text(text = "Correct answer key: ${q.correctAnswer}", fontSize = 12.sp, color = Color(0xFF137333))
                    IconButton(onClick = { viewModel.deleteQuestion(q) }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTestBuilderSection(viewModel: MainViewModel) {
    val questions by viewModel.questions.collectAsState()
    val mockTests by viewModel.mockTests.collectAsState()

    var testTitle by remember { mutableStateOf("") }
    var examType by remember { mutableStateOf("JEE Main") }
    var testType by remember { mutableStateOf("Full Syllabus") }
    var durationMinutesStr by remember { mutableStateOf("45") }
    var positiveMarkVal by remember { mutableStateOf("4") }
    var negativeMarkVal by remember { mutableStateOf("1") }

    val selectedQuestionsId = remember { mutableStateListOf<Long>() }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Build Mock Quiz Simulator", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                    OutlinedTextField(
                        value = testTitle,
                        onValueChange = { testTitle = it },
                        label = { Text("Mock Practice Quiz Title name") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_test_title_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val exams = listOf("JEE Main", "JEE Advanced", "NDA", "IISER", "Class 11", "Class 12")
                        var drop1 by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(onClick = { drop1 = true }, modifier = Modifier.fillMaxWidth()) { Text(examType) }
                            DropdownMenu(expanded = drop1, onDismissRequest = { drop1 = false }) {
                                exams.forEach { ex -> DropdownMenuItem(text = { Text(ex) }, onClick = { examType = ex; drop1 = false }) }
                            }
                        }

                        val types = listOf("Full Syllabus", "Chapter-wise", "Topic Quiz")
                        var drop2 by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(onClick = { drop2 = true }, modifier = Modifier.fillMaxWidth()) { Text(testType) }
                            DropdownMenu(expanded = drop2, onDismissRequest = { drop2 = false }) {
                                types.forEach { ty -> DropdownMenuItem(text = { Text(ty) }, onClick = { testType = ty; drop2 = false }) }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = durationMinutesStr, onValueChange = { durationMinutesStr = it }, label = { Text("Duration mins") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                        OutlinedTextField(value = positiveMarkVal, onValueChange = { positiveMarkVal = it }, label = { Text("Correct +") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                        OutlinedTextField(value = negativeMarkVal, onValueChange = { negativeMarkVal = it }, label = { Text("Wrong -") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                    }

                    // Question linking checklist selector
                    Text(text = "Link matching questions to test:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val mathPool = questions.filter { it.examTag == examType }
                    if (mathPool.isEmpty()) {
                        Text(text = "No questions match exam course tag: $examType", color = Color.Red, fontSize = 11.sp)
                    } else {
                        mathPool.forEach { q ->
                            val selected = selectedQuestionsId.contains(q.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (selected) selectedQuestionsId.remove(q.id) else selectedQuestionsId.add(q.id)
                                    }
                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = selected, onCheckedChange = { if (selected) selectedQuestionsId.remove(q.id) else selectedQuestionsId.add(q.id) })
                                Text(text = "[${q.type}] ${q.questionText}", maxLines = 1, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val duration = durationMinutesStr.toIntOrNull() ?: 30
                            val plus = positiveMarkVal.toIntOrNull() ?: 4
                            val minus = negativeMarkVal.toIntOrNull() ?: 1

                            viewModel.createMockTest(
                                title = testTitle,
                                examType = examType,
                                testType = testType,
                                durationMinutes = duration,
                                positiveMarks = plus,
                                negativeMarks = minus,
                                linkedQuestionIds = selectedQuestionsId.toList()
                            )

                            testTitle = ""
                            selectedQuestionsId.clear()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_test_button"),
                        enabled = testTitle.isNotBlank() && selectedQuestionsId.isNotEmpty()
                    ) {
                        Text("Assemble & Publish Test")
                    }
                }
            }
        }

        item {
            Text(text = "Currently published mock simulators", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }

        items(mockTests) { test ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = test.title, fontWeight = FontWeight.Bold)
                        Text(text = "Exam Course: ${test.examType} • Questions linked: ${test.questionCount}", fontSize = 12.sp)
                    }
                    IconButton(onClick = { viewModel.deleteMockTest(test) }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete mock", tint = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminVideosNotesSection(viewModel: MainViewModel) {
    val chapters by viewModel.chapters.collectAsState()
    val subjects by viewModel.subjects.collectAsState()

    var activeChapBindingId by remember { mutableStateOf<Long?>(null) }
    var displayTabMode by remember { mutableStateOf(0) } // 0 = Video Lecture, 1 = Formula Notes

    // Common fields
    var title by remember { mutableStateOf("") }
    var youIdUrl by remember { mutableStateOf("") }
    var educatorName by remember { mutableStateOf("") }
    var durationSecs by remember { mutableStateOf("1800") }
    var notesContent by remember { mutableStateOf("") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
        item {
            TabRow(selectedTabIndex = displayTabMode) {
                Tab(selected = displayTabMode == 0, onClick = { displayTabMode = 0 }) { Box(modifier = Modifier.padding(12.dp)) { Text("Video Lecture") } }
                Tab(selected = displayTabMode == 1, onClick = { displayTabMode = 1 }) { Box(modifier = Modifier.padding(12.dp)) { Text("Notes & Formulas") } }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = if (displayTabMode == 0) "Link Video Lecture" else "Upload Mind-maps / Formulas", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                    // Select bound chapter dropdown picker
                    var dropCExpanded by remember { mutableStateOf(false) }
                    val activeChap = chapters.find { it.id == activeChapBindingId }
                    Box {
                        OutlinedButton(onClick = { dropCExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(activeChap?.let { "Unit: ${it.name}" } ?: "Select Chapter assignment context")
                        }
                        DropdownMenu(expanded = dropCExpanded, onDismissRequest = { dropCExpanded = false }) {
                            chapters.forEach { chap ->
                                val subName = subjects.find { it.id == chap.subjectId }?.name ?: "S"
                                DropdownMenuItem(
                                    text = { Text("$subName | ${chap.name}") },
                                    onClick = {
                                        activeChapBindingId = chap.id
                                        dropCExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Material Topic Title Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

                    if (displayTabMode == 0) {
                        OutlinedTextField(value = youIdUrl, onValueChange = { youIdUrl = it }, label = { Text("Youtube Video ID (e.g. dQw4w9WgXcQ)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        OutlinedTextField(value = educatorName, onValueChange = { educatorName = it }, label = { Text("Educator Trainer Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        OutlinedTextField(value = durationSecs, onValueChange = { durationSecs = it }, label = { Text("Duration seconds") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        OutlinedTextField(value = notesContent, onValueChange = { notesContent = it }, label = { Text("Daily Practice Problem Assignments Homework text") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

                        Button(
                            onClick = {
                                val chId = activeChapBindingId ?: 0L
                                val secs = durationSecs.toIntOrNull() ?: 1800
                                viewModel.createLecture(chId, title, youIdUrl, educatorName, secs, "https://mock.pdf", notesContent)
                                title = ""
                                youIdUrl = ""
                                educatorName = ""
                                notesContent = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("admin_save_video_button"),
                            enabled = activeChapBindingId != null && title.isNotBlank() && youIdUrl.isNotBlank()
                        ) {
                            Text("Append Lecture Video")
                        }
                    } else {
                        // Formulas management
                        var formulaType by remember { mutableStateOf("Formula Sheet") }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = formulaType == "Formula Sheet", onClick = { formulaType = "Formula Sheet" }, label = { Text("Formula Sheet") })
                            FilterChip(selected = formulaType == "Short Notes", onClick = { formulaType = "Short Notes" }, label = { Text("Short Notes") })
                            FilterChip(selected = formulaType == "Revision Notes", onClick = { formulaType = "Revision Notes" }, label = { Text("Revision Notes") })
                        }
                        OutlinedTextField(value = notesContent, onValueChange = { notesContent = it }, label = { Text("Syllabus Notes / formulas texts (Real inline readable preview)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

                        Button(
                            onClick = {
                                val chId = activeChapBindingId ?: 0L
                                viewModel.createNote(chId, title, formulaType, "https://mock.pdf", notesContent)
                                title = ""
                                notesContent = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("admin_save_note_button"),
                            enabled = activeChapBindingId != null && title.isNotBlank() && notesContent.isNotBlank()
                        ) {
                            Text("Publish Study Sheet Notes")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminBannersAlertsSection(viewModel: MainViewModel) {
    val banners by viewModel.banners.collectAsState()

    var bannerTitle by remember { mutableStateOf("") }
    var bannerDesc by remember { mutableStateOf("") }
    var badgeText by remember { mutableStateOf("New Alert") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Modify Homepage UI Banner Announcement", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                    OutlinedTextField(value = bannerTitle, onValueChange = { bannerTitle = it }, label = { Text("Banner Highlight Headline Title") }, modifier = Modifier.fillMaxWidth().testTag("admin_banner_title"), shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = bannerDesc, onValueChange = { bannerDesc = it }, label = { Text("Sub-details description text body") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = badgeText, onValueChange = { badgeText = it }, label = { Text("Highlight Badge category tag text") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

                    Button(
                        onClick = {
                            viewModel.createBanner(bannerTitle, bannerDesc, badgeText, "courses")
                            bannerTitle = ""
                            bannerDesc = ""
                            badgeText = "New Alert"
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_banner_button"),
                        enabled = bannerTitle.isNotBlank() && bannerDesc.isNotBlank()
                    ) {
                        Text("Update Homepage Slider Banners Dynamic")
                    }
                }
            }
        }

        item {
            Text(text = "Dynamic Banner Slider database", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }

        items(banners) { ban ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = ban.title, fontWeight = FontWeight.Bold)
                        Text(text = ban.description, fontSize = 12.sp, color = Color.Gray)
                    }
                    IconButton(onClick = { viewModel.deleteBanner(ban) }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                    }
                }
            }
        }
    }
}
