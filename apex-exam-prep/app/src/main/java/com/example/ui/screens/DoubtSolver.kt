package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.DoubtEntity
import com.example.data.TestAttemptEntity
import com.example.viewmodel.MainViewModel

@Composable
fun AdvancedSuiteScreen(viewModel: MainViewModel) {
    var selectedSection by remember { mutableStateOf(0) } // 0 = AI Doubt Solver, 1 = Rank Predictor, 2 = Student Profile & Subscriptions, 3 = Study Analytics

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Navigation Hub
        ScrollableTabRow(
            selectedTabIndex = selectedSection,
            edgePadding = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(selected = selectedSection == 0, onClick = { selectedSection = 0 }) {
                Box(modifier = Modifier.padding(12.dp)) { Text("AI Doubt Solver") }
            }
            Tab(selected = selectedSection == 1, onClick = { selectedSection = 1 }) {
                Box(modifier = Modifier.padding(12.dp)) { Text("Rank Predictor") }
            }
            Tab(selected = selectedSection == 2, onClick = { selectedSection = 2 }) {
                Box(modifier = Modifier.padding(12.dp)) { Text("Profile & Plans") }
            }
            Tab(selected = selectedSection == 3, onClick = { selectedSection = 3 }) {
                Box(modifier = Modifier.padding(12.dp)) { Text("Analytics") }
            }
        }

        AnimatedContent(
            targetState = selectedSection,
            modifier = Modifier.weight(1f),
            transitionSpec = { fadeIn() togetherWith fadeOut() }
        ) { section ->
            when (section) {
                0 -> AiDoubtSolverScreen(viewModel)
                1 -> RankPredictorScreen(viewModel)
                2 -> ProfilePlansScreen(viewModel)
                3 -> StudentAnalyticsPanel(viewModel)
            }
        }
    }
}

@Composable
fun AiDoubtSolverScreen(viewModel: MainViewModel) {
    val doubtsHistory by viewModel.doubts.collectAsState()
    val isSolving by viewModel.aiSolvingInProgress.collectAsState()
    var textQuery by remember { mutableStateOf("") }
    var selectedImageBytes by remember { mutableStateOf<String?>(null) } // Simulator placeholder
    var showImageOptions by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column {
            Text(text = "AI Doubt Solver Workspace", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = "Upload a question photo or type high-level equations. Gemini AI tutor will build a step-by-step verified response immediately.", fontSize = 12.sp, color = Color.Gray)
        }

        // Active solver card entry
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = textQuery,
                    onValueChange = { textQuery = it },
                    placeholder = { Text("Ask your scientific/mathematical query (e.g. Solve limit x->0 (sin x/x)...)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .testTag("ai_doubt_input_box"),
                    shape = RoundedCornerShape(12.dp)
                )

                // Virtual Camera / Image attachment bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.clickable { showImageOptions = true },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.AddAPhoto, contentDescription = "Add question photo", tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (selectedImageBytes != null) "📸 EquationAttached.jpg" else "Attach Question Image (Mock)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedImageBytes != null) Color(0xFF00A294) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (selectedImageBytes != null) {
                        IconButton(onClick = { selectedImageBytes = null }) {
                            Icon(imageVector = Icons.Default.Cancel, contentDescription = "Remove")
                        }
                    }
                }

                if (showImageOptions) {
                    AlertDialog(
                        onDismissRequest = { showImageOptions = false },
                        title = { Text("Select Mock Test Question Image") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Choose an algebraic equation problem to simulate a realistic device snapshot upload:")
                                Button(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        selectedImageBytes = "data:image/jpeg;base64,/9j/4AAQSkZJRgA..."
                                        showImageOptions = false
                                    }
                                ) {
                                    Text("JEE Physics: Gauss electrostatic cylinder field")
                                }
                                Button(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        selectedImageBytes = "data:image/jpeg;base64,/9j/4AAQSkZJRgB..."
                                        showImageOptions = false
                                    }
                                ) {
                                    Text("JEE Mathematics: Quadratic symmetric equation graph")
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showImageOptions = false }) { Text("Cancel") }
                        }
                    )
                }

                Button(
                    onClick = {
                        if (textQuery.isNotBlank() || selectedImageBytes != null) {
                            viewModel.submitNewDoubt(textQuery, selectedImageBytes)
                            textQuery = ""
                            selectedImageBytes = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_doubt_submit_button"),
                    enabled = !isSolving,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isSolving) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tutor is thinking...")
                    } else {
                        Icon(imageVector = Icons.Default.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Solve Doubt with Gemini")
                    }
                }
            }
        }

        // Doubt histories
        Text(text = "Solved History", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
        if (doubtsHistory.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Your solved history will be shown here.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(doubtsHistory) { db ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Query", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                if (db.imagePath != null) {
                                    Box(
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Image Uploaded", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text(text = db.queryText, style = MaterialTheme.typography.bodyMedium)
                            Divider()
                            Text(text = "Tutor AI Solution Breakdown", fontWeight = FontWeight.Bold, color = Color(0xFF00A294), fontSize = 12.sp)
                            Text(
                                text = db.replyText ?: "Tutor is computing the formula answer...",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RankPredictorScreen(viewModel: MainViewModel) {
    val selectedExam by viewModel.selectedExam.collectAsState()
    var marksInput by remember { mutableStateOf("") }
    var predictedPercentile by remember { mutableStateOf<Double?>(null) }
    var predictedAIR by remember { mutableStateOf<Int?>(null) }
    var recommendedColleges by remember { mutableStateOf<List<String>>(emptyList()) }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Text(text = "$selectedExam Rank & percentile Predictor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = "Input your mock scores to calculate projected percentiles and find top matching college targets.", fontSize = 12.sp, color = Color.Gray)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Target Exam selected: $selectedExam", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = marksInput,
                    onValueChange = { marksInput = it },
                    label = { Text(if (selectedExam == "NDA") "Expected General + Math Marks (Max 900)" else "Expected JEE Aggregate Marks (Max 300)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("predictor_score_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = {
                        val score = marksInput.trim().toIntOrNull() ?: 0
                        if (selectedExam == "NDA") {
                            predictedPercentile = ((score.toDouble() / 900.0) * 100.0).coerceAtMost(100.0)
                            predictedAIR = (10000 - (score * 10)).coerceAtLeast(1)
                            recommendedColleges = listOf(
                                "National Defence Academy (NDA) Khadakwasla",
                                "Indian Naval Academy (INA) Ezhimala",
                                "Air Force Academy (AFA) Dundigal"
                            )
                        } else {
                            // JEE Main
                            val mockPercentile = (85.0 + (score.toDouble() / 300.0) * 15.0).coerceAtMost(100.0)
                            predictedPercentile = mockPercentile
                            val rank = (1000000 - (mockPercentile / 100.0) * 1000000).toInt().coerceAtLeast(1)
                            predictedAIR = rank
                            recommendedColleges = if (score > 200) {
                                listOf("IIT Bombay CS", "IIT Delhi EE", "IIT Kharagpur ME", "NIT Trichy ECE")
                            } else if (score > 120) {
                                listOf("NIT Warangal CSE", "VNIT Nagpur ETC", "IIIT Allahabad IT", "DTU Delhi SE")
                            } else {
                                listOf("Thapar University CSE", "BITS Pilani EEE", "VIT Vellore IT")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("predict_rank_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Predict My Ranking Results")
                }
            }
        }

        if (predictedPercentile != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "ESTIMATED PERCENTILE RANGE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(text = String.format("%.2f - %.2f Percentile", predictedPercentile!! - 1.5, predictedPercentile!!), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Projected All India Rank (AIR): ~${predictedAIR}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Text(text = "Target College Probabilities", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(140.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(recommendedColleges) { col ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(text = col, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE6F4EA), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("High Probability", fontSize = 10.sp, color = Color(0xFF137333), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfilePlansScreen(viewModel: MainViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val plans = listOf(
        SubscriptionPlanItem("Free", "$0/mon", "Access to standard formulas, 5 free mock attempts and public classes."),
        SubscriptionPlanItem("Pro", "$19/mon", "Unlocks all subject libraries, step-by-step custom test generators, and mock reviews."),
        SubscriptionPlanItem("Premium", "$39/mon", "Unlimited premium material, detailed AIR Rank index analytics and 24/7 solved AI workspace.")
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Face, contentDescription = null, modifier = Modifier.size(44.dp), tint = Color.White)
                    }
                    Column {
                        Text(text = profile?.name ?: "Scholar student", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(text = "Active Plan: ${profile?.subscriptionPlan ?: "Free"}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        Text(text = profile?.email ?: "student@apex.com", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }

        item {
            Text(text = "Modify Subscription Tiers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(plans) { plan ->
            val isActive = profile?.subscriptionPlan == plan.name
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.updateSubscriptionPlan(plan.name) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) MaterialTheme.colorScheme.primary else Color.LightGray
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = plan.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(text = plan.price, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = plan.desc, fontSize = 12.sp)
                    }
                    RadioButton(
                        selected = isActive,
                        onClick = { viewModel.updateSubscriptionPlan(plan.name) }
                    )
                }
            }
        }
    }
}

data class SubscriptionPlanItem(val name: String, val price: String, val desc: String)

@Composable
fun StudentAnalyticsPanel(viewModel: MainViewModel) {
    val attempts by viewModel.testAttempts.collectAsState()

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Column {
                Text(text = "Study Streaks & Practice Analytics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = "Monitor your mock metrics, study time calculations and syllabus coverage rates.", fontSize = 12.sp, color = Color.Gray)
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Quiz Attempts", fontSize = 11.sp, color = Color.Gray)
                        Text(text = "${attempts.size}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineMedium)
                    }
                }
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Score Accuracy", fontSize = 11.sp, color = Color.Gray)
                        val avgAccuracy = if (attempts.isNotEmpty()) {
                            attempts.map { (it.correctCount.toDouble() / it.maxScore.coerceAtLeast(1) * 100.0) }.average()
                        } else 80.0
                        Text(text = String.format("%.1f%%", avgAccuracy), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineMedium, color = Color(0xFF00A294))
                    }
                }
            }
        }

        item {
            Text(text = "Historical Practice Sheets Logs", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
        }

        if (attempts.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                    Text("No tests taken yet. Start with a quiz from 'Tests' tab.", color = Color.Gray)
                }
            }
        } else {
            items(attempts) { att ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = att.testTitle, fontWeight = FontWeight.Bold)
                            Text(text = "Score: ${att.score}/${att.maxScore} • Spent: ${att.timeSpentSeconds} seconds", fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(text = att.examType, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
            }
        }
    }
}


