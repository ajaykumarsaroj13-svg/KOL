package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BannerEntity
import com.example.data.MockTestEntity
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Navigation Destination States
enum class AppScreen {
    SPLASH, ONBOARDING, AUTH, MAIN
}

enum class HomeTab {
    DASHBOARD, COURSES, TESTS, DOUBTS, ADMIN
}

@Composable
fun AppNavigationContainer(viewModel: MainViewModel) {
    var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }
    var currentTab by remember { mutableStateOf(HomeTab.DASHBOARD) }

    when (currentScreen) {
        AppScreen.SPLASH -> SplashScreen(onFinished = { currentScreen = AppScreen.ONBOARDING })
        AppScreen.ONBOARDING -> OnboardingScreen(onFinished = { currentScreen = AppScreen.AUTH })
        AppScreen.AUTH -> AuthenticationScreen(onFinished = { currentScreen = AppScreen.MAIN })
        AppScreen.MAIN -> {
            MainAppShell(
                viewModel = viewModel,
                currentTab = currentTab,
                onTabChanged = { currentTab = it }
            )
        }
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.School,
                contentDescription = "App Logo",
                tint = Color(0xFF00A294),
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "APEX EXAM PREP",
                fontSize = 28.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ecosystem for JEE, NDA & IISER",
                fontSize = 14.sp,
                color = Color.LightGray,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(color = Color(0xFF00A294))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    val items = listOf(
        OnboardingItem(
            Icons.Default.MenuBook,
            "Elite Study Material",
            "Master your concepts for JEE Main, Advanced, NDA, and IISER with structured lessons and dynamic formula sheets."
        ),
        OnboardingItem(
            Icons.Default.Quiz,
            "Real exam simulation with timer and instant result reviews.",
            "Test yourself under timed exam stress. Negative marking and detailed graphical breakdowns of weak topics are included."
        ),
        OnboardingItem(
            Icons.Default.Psychology,
            "Active AI Doubt Solver",
            "Stuck on a Physics or Math numerical? Generate answers instantly with our integrated Gemini AI assistant."
        )
    )

    val pagerState = rememberPagerState(pageCount = { items.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Apex Prep",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(
                    onClick = onFinished,
                    modifier = Modifier.testTag("skip_button")
                ) {
                    Text("Skip", color = MaterialTheme.colorScheme.secondary)
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val item = items[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(120.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in items.indices) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (pagerState.currentPage == i) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                )
                        )
                    }
                }

                Button(
                    onClick = {
                        if (pagerState.currentPage < items.size - 1) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            onFinished()
                        }
                    },
                    modifier = Modifier.testTag("next_onboarding_button")
                ) {
                    Text(if (pagerState.currentPage == items.size - 1) "Get Started" else "Next")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

data class OnboardingItem(val icon: ImageVector, val title: String, val description: String)

@Composable
fun AuthenticationScreen(onFinished: () -> Unit) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var otpMode by remember { mutableStateOf(false) }
    var otpCode by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (otpMode) "Enter Verification Code" else if (isSignUp) "Create Student Account" else "Welcome back, Scholar",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (otpMode) "We sent a 6-digit OTP code to your device" else "Access classes, mock tests, and AI workspace.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            if (errorMsg.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (otpMode) {
                OutlinedTextField(
                    value = otpCode,
                    onValueChange = { otpCode = it },
                    label = { Text("6-Digit OTP Code") },
                    leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("otp_input"),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (otpCode.length == 6) {
                            onFinished()
                        } else {
                            errorMsg = "Please enter a valid 6-digit verification code"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("verify_otp_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Verify & Continue")
                }
            } else {
                if (isSignUp) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("name_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address or Mobile Number") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("email_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("password_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = {
                        if (email.isBlank() || password.length < 4) {
                            errorMsg = "Please fill in email and enter a valid password (min 4 char)"
                        } else {
                            // Simulate sending Mobile OTP
                            if (email.all { it.isDigit() } || email.contains("+")) {
                                otpMode = true
                                errorMsg = ""
                            } else {
                                onFinished()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("auth_submit_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isSignUp) "Sign Up" else "Login")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        // Quick mobile otp simulation switch
                        otpMode = true
                        otpCode = "123456"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("google_login_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Instant OTP Bypass Login", color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            TextButton(
                onClick = { isSignUp = !isSignUp; errorMsg = "" },
                modifier = Modifier.testTag("toggle_signup_button")
            ) {
                Text(
                    text = if (isSignUp) "Already have an account? Sign In" else "Create a free student account",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// Master bottom navigation container shell
@Composable
fun MainAppShell(
    viewModel: MainViewModel,
    currentTab: HomeTab,
    onTabChanged: (HomeTab) -> Unit
) {
    val activeQuizState by viewModel.activeQuiz.collectAsState()

    Scaffold(
        bottomBar = {
            if (activeQuizState == null) {
                NavigationBar(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationBarItem(
                        selected = currentTab == HomeTab.DASHBOARD,
                        onClick = { onTabChanged(HomeTab.DASHBOARD) },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                        label = { Text("Home") },
                        modifier = Modifier.testTag("nav_home_tab")
                    )
                    NavigationBarItem(
                        selected = currentTab == HomeTab.COURSES,
                        onClick = { onTabChanged(HomeTab.COURSES) },
                        icon = { Icon(Icons.Default.MenuBook, contentDescription = "Courses") },
                        label = { Text("Courses") },
                        modifier = Modifier.testTag("nav_courses_tab")
                    )
                    NavigationBarItem(
                        selected = currentTab == HomeTab.TESTS,
                        onClick = { onTabChanged(HomeTab.TESTS) },
                        icon = { Icon(Icons.Default.Quiz, contentDescription = "Tests") },
                        label = { Text("Tests") },
                        modifier = Modifier.testTag("nav_tests_tab")
                    )
                    NavigationBarItem(
                        selected = currentTab == HomeTab.DOUBTS,
                        onClick = { onTabChanged(HomeTab.DOUBTS) },
                        icon = { Icon(Icons.Default.Psychology, contentDescription = "AI solver") },
                        label = { Text("Doubt") },
                        modifier = Modifier.testTag("nav_doubts_tab")
                    )
                    NavigationBarItem(
                        selected = currentTab == HomeTab.ADMIN,
                        onClick = { onTabChanged(HomeTab.ADMIN) },
                        icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin Area") },
                        label = { Text("Admin") },
                        modifier = Modifier.testTag("nav_admin_tab")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (activeQuizState != null) {
                ActiveQuizTakerScreen(viewModel = viewModel)
            } else {
                when (currentTab) {
                    HomeTab.DASHBOARD -> DashboardScreen(viewModel = viewModel, onNavigateToTab = onTabChanged)
                    HomeTab.COURSES -> CoursesScreen(viewModel = viewModel)
                    HomeTab.TESTS -> MockTestsMainScreen(viewModel = viewModel)
                    HomeTab.DOUBTS -> AdvancedSuiteScreen(viewModel = viewModel)
                    HomeTab.ADMIN -> AdminPanelMainScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(viewModel: MainViewModel, onNavigateToTab: (HomeTab) -> Unit) {
    val activeBanners by viewModel.activeBanners.collectAsState()
    val mockTestsList by viewModel.mockTests.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    val streakHistory by viewModel.testAttempts.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val courseTags = listOf("JEE Main", "JEE Advanced", "NDA", "IISER", "Class 11", "Class 12")
    val selectedExamState by viewModel.selectedExam.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. GREETING & STREAK INFO
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hello, ${profile?.name ?: "Scholar"}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Let's score high today!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.LocalFireDepartment, contentDescription = "Streak", tint = Color(0xFFFF9D2B))
                        Text(
                            text = "${profile?.studyStreak ?: 1} Day Streak⚡",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // 2. COURSE FILTER CHIPS
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(courseTags) { tag ->
                    val isSelected = tag == selectedExamState
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectExam(tag) },
                        label = { Text(tag) },
                        leadingIcon = {
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = "Active", modifier = Modifier.size(16.dp))
                            }
                        }
                    )
                }
            }
        }

        // 3. MOTIVATIONAL BANNER / ANNOUNCEMENTS
        if (activeBanners.isNotEmpty()) {
            items(activeBanners) { banner ->
                BannerCard(banner = banner, onAction = { onNavigateToTab(HomeTab.COURSES) })
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Daily Practice Question Challenge!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Solve JEE and NDA question pools daily and unlock elite premium courses.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // 4. SMART GLOBAL SEARCH
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search syllabus, lectures, mock tests, topics...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_search_input"),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Search Results List
        if (searchQuery.isNotEmpty()) {
            item {
                Text(
                    text = "Search Results",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            // Filter dynamic search elements
            val matchedTests = mockTestsList.filter { it.title.contains(searchQuery, ignoreCase = true) }
            if (matchedTests.isEmpty()) {
                item {
                    Text(
                        text = "No direct items found, continue browsing Courses.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            } else {
                items(matchedTests) { test ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.startTest(test)
                            },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = test.title, fontWeight = FontWeight.Bold)
                                Text(text = "${test.examType} • ${test.durationMinutes} Min", fontSize = 12.sp)
                            }
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                        }
                    }
                }
            }
        }

        // 5. CONTINUE LEARNING Quick Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CONTINUE STUDYING",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Master Chapter: Quadratic Equations",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Current Course: $selectedExamState",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                    IconButton(
                        onClick = { onNavigateToTab(HomeTab.COURSES) },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Go", tint = Color.White)
                    }
                }
            }
        }

        // 6. DAILY PRACTICE PREP QUESTIONS ACCENT CARD
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Upcoming Mock Challenge",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                val testList = mockTestsList.filter { it.examType == selectedExamState }
                if (testList.isEmpty()) {
                    Text(
                        text = "No scheduled tests right now. Tap 'Tests' below to create custom ones.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                } else {
                    testList.take(2).forEach { test ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { viewModel.startTest(test) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = test.title, fontWeight = FontWeight.Bold)
                                    Text(text = "${test.testType} • Marks: +${test.positiveMarks}/-${test.negativeMarks}", fontSize = 12.sp)
                                }
                                Button(onClick = { viewModel.startTest(test) }) {
                                    Text("Start")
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
fun BannerCard(banner: BannerEntity, onAction: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onAction() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                banner.badgeText?.let {
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = it, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = banner.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = banner.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}
