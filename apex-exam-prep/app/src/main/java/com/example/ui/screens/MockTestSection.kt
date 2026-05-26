package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MockTestEntity
import com.example.data.QuestionEntity
import com.example.data.TestAttemptEntity
import com.example.viewmodel.MainViewModel

@Composable
fun MockTestsMainScreen(viewModel: MainViewModel) {
    val selectedExam by viewModel.selectedExam.collectAsState()
    val allMockTests by viewModel.mockTests.collectAsState()
    val testAttempts by viewModel.testAttempts.collectAsState()

    // Filter tests belonging to this Exam tag
    val examTests = allMockTests.filter { it.examType.equals(selectedExam, ignoreCase = true) }

    var filterType by remember { mutableStateOf("All") } // "All", "Full Syllabus", "Chapter-wise", "Topic Quiz"

    val filteredTests = if (filterType == "All") {
        examTests
    } else {
        examTests.filter { it.testType.equals(filterType, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Core Header
        item {
            Column {
                Text(
                    text = "$selectedExam Practice Exams",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Compete in live scheduled tests or practice with chapter quizzes featuring strict timers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        // Live test module simulation alert box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Stream, contentDescription = "Live", tint = Color.Red)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "LIVE Scheduled Test: NDA & JEE Physics Grand Simulator", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(text = "Register now. Starts tomorrow at 10 AM. Real-time ranking is applied.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = { /* Simulated register */ },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Register", fontSize = 11.sp)
                    }
                }
            }
        }

        // Filter Tabs Row
        item {
            val tabs = listOf("All", "Full Syllabus", "Chapter-wise", "Topic Quiz")
            ScrollableTabRow(
                selectedTabIndex = tabs.indexOf(filterType).coerceAtLeast(0),
                edgePadding = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEach { tab ->
                    Tab(
                        selected = filterType == tab,
                        onClick = { filterType = tab }
                    ) {
                        Box(modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)) {
                            Text(tab)
                        }
                    }
                }
            }
        }

        if (filteredTests.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FactCheck,
                            contentDescription = "Empty mock tests",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No tests found for filter: $filterType",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        } else {
            items(filteredTests) { test ->
                val hasAttempted = testAttempts.any { it.testId == test.id }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = test.testType.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            if (hasAttempted) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF00A294), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Attempted", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = test.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(text = "🕒 ${test.durationMinutes} Minutes", fontSize = 12.sp, color = Color.Gray)
                            Text(text = "🎯 Marks: +${test.positiveMarks} / -${test.negativeMarks}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.startTest(test) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_test_button_${test.id}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (hasAttempted) "Retake Quiz" else "Start Test")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveQuizTakerScreen(viewModel: MainViewModel) {
    val activeQuiz by viewModel.activeQuiz.collectAsState()
    val questions by viewModel.activeQuizQuestions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedAnswers by viewModel.selectedAnswers.collectAsState()
    val secondsRemaining by viewModel.secondsRemaining.collectAsState()
    val isCompleted by viewModel.isQuizCompleted.collectAsState()
    val recentResult by viewModel.recentTestResult.collectAsState()

    if (activeQuiz == null) return

    val currentQuestion = questions.getOrNull(currentIndex)

    if (isCompleted && recentResult != null) {
        TestCompletionResultCard(result = recentResult!!, questions = questions, selectedAnswers = selectedAnswers, onFinish = { viewModel.clearActiveQuiz() })
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Timer & Submit Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = activeQuiz!!.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = "Q: ${currentIndex + 1}/${questions.size}", fontSize = 12.sp, color = Color.Gray)
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    val minutes = secondsRemaining / 60
                    val seconds = secondsRemaining % 60
                    Text(
                        text = String.format("🕒 %02d:%02d", minutes, seconds),
                        modifier = Modifier.padding(8.dp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            Divider()

            // Main Question Box
            if (currentQuestion != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        item {
                            Text(
                                text = "Question ${currentIndex + 1}:",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentQuestion.questionText,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Options if MCQ, input slot if Numerical/Integer
                        if (currentQuestion.type == "MCQ") {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val options = listOf(
                                        "A" to currentQuestion.optionA,
                                        "B" to currentQuestion.optionB,
                                        "C" to currentQuestion.optionC,
                                        "D" to currentQuestion.optionD
                                    )
                                    options.forEach { (optionKey, optionVal) ->
                                        val isSelected = selectedAnswers[currentQuestion.id] == optionKey
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { viewModel.selectOption(currentQuestion.id, optionKey) },
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                            ),
                                            border = androidx.compose.foundation.BorderStroke(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = isSelected,
                                                    onClick = { viewModel.selectOption(currentQuestion.id, optionKey) }
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(text = "($optionKey) $optionVal")
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Numerical value or Integer standard text field input box
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(text = "Enter numerical answer:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    OutlinedTextField(
                                        value = selectedAnswers[currentQuestion.id] ?: "",
                                        onValueChange = { viewModel.selectOption(currentQuestion.id, it) },
                                        placeholder = { Text("Type number...") },
                                        modifier = Modifier.fillMaxWidth().testTag("numerical_field_input"),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom controls & Palette Drawer toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { viewModel.prevQuestion() },
                    enabled = currentIndex > 0
                ) {
                    Text("Previous")
                }

                // Question Palette Grid selector popup
                var showPaletteDialog by remember { mutableStateOf(false) }
                IconButton(onClick = { showPaletteDialog = true }) {
                    Icon(imageVector = Icons.Default.GridOn, contentDescription = "Question Navigation Palette", tint = MaterialTheme.colorScheme.primary)
                }

                if (showPaletteDialog) {
                    AlertDialog(
                        onDismissRequest = { showPaletteDialog = false },
                        title = { Text("Question Navigator Palette") },
                        text = {
                            Box(modifier = Modifier.size(240.dp)) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(4),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    itemsIndexed(questions) { idx, q ->
                                        val isAnswered = selectedAnswers.containsKey(q.id)
                                        val isCurrent = idx == currentIndex
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isCurrent) MaterialTheme.colorScheme.primary
                                                    else if (isAnswered) Color(0xFF00A294)
                                                    else Color.LightGray
                                                )
                                                .clickable {
                                                    viewModel.jumpToQuestion(idx)
                                                    showPaletteDialog = false
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${idx + 1}",
                                                color = if (isCurrent || isAnswered) Color.White else Color.Black,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showPaletteDialog = false }) { Text("Dismiss") }
                        }
                    )
                }

                if (currentIndex == questions.size - 1) {
                    Button(
                        onClick = { viewModel.submitActiveQuiz() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A294)),
                        modifier = Modifier.testTag("submit_test_button")
                    ) {
                        Text("Finish Submit")
                    }
                } else {
                    Button(onClick = { viewModel.nextQuestion() }) {
                        Text("Next")
                    }
                }
            }
        }
    }
}

@Composable
fun TestCompletionResultCard(
    result: TestAttemptEntity,
    questions: List<QuestionEntity>,
    selectedAnswers: Map<Long, String>,
    onFinish: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.tertiary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Mock Result Score Card", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    Text(text = result.testTitle, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "${result.score} / ${result.maxScore}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "✅ Correct", fontSize = 12.sp)
                            Text(text = "${result.correctCount}", fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "❌ Incorrect", fontSize = 12.sp)
                            Text(text = "${result.incorrectCount}", fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "⚪ Skipped", fontSize = 12.sp)
                            Text(text = "${result.skippedCount}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Section: Subject Review & Explanations
        item {
            Text(text = "Syllabus Review & Expert Explanations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        itemsIndexed(questions) { index, q ->
            val userAns = selectedAnswers[q.id]?.uppercase()
            val correctAns = q.correctAnswer.uppercase()
            val isCorrect = userAns == correctAns

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCorrect) Color(0xFFE6F4EA) else if (userAns.isNullOrEmpty()) MaterialTheme.colorScheme.surface else Color(0xFFFCE8E6)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Q${index+1}: ${q.questionText}", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Your Answer: ${userAns ?: "SKIPPED"}",
                        color = if (isCorrect) Color(0xFF137333) else if (userAns.isNullOrEmpty()) Color.Gray else Color(0xFFC5221F),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(text = "Correct Answer: $correctAns", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = "Review & Steps:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = q.explanation, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onFinish,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exit_result_card_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Back to Exams Suite")
            }
        }
    }
}


