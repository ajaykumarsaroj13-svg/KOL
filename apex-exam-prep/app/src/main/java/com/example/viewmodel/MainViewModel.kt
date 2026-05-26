package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database.appDao())
    }

    // --- Database Source Flows ---
    val subjects: StateFlow<List<SubjectEntity>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chapters: StateFlow<List<ChapterEntity>> = repository.allChapters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val questions: StateFlow<List<QuestionEntity>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mockTests: StateFlow<List<MockTestEntity>> = repository.allMockTests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lectures: StateFlow<List<LectureEntity>> = repository.allLectures
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val testAttempts: StateFlow<List<TestAttemptEntity>> = repository.allAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val doubts: StateFlow<List<DoubtEntity>> = repository.allDoubts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val banners: StateFlow<List<BannerEntity>> = repository.allBanners
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeBanners: StateFlow<List<BannerEntity>> = repository.activeBanners
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)


    // --- Student UI navigation state selection ---
    private val _selectedExam = MutableStateFlow("JEE Main")
    val selectedExam: StateFlow<String> = _selectedExam.asStateFlow()

    private val _selectedSubject = MutableStateFlow<SubjectEntity?>(null)
    val selectedSubject: StateFlow<SubjectEntity?> = _selectedSubject.asStateFlow()

    private val _selectedChapter = MutableStateFlow<ChapterEntity?>(null)
    val selectedChapter: StateFlow<ChapterEntity?> = _selectedChapter.asStateFlow()

    fun selectExam(exam: String) {
        _selectedExam.value = exam
        _selectedSubject.value = null
        _selectedChapter.value = null
    }

    fun selectSubject(subject: SubjectEntity?) {
        _selectedSubject.value = subject
        _selectedChapter.value = null
    }

    fun selectChapter(chapter: ChapterEntity?) {
        _selectedChapter.value = chapter
    }


    // --- Student Test Taker Engine State ---
    private val _activeQuiz = MutableStateFlow<MockTestEntity?>(null)
    val activeQuiz: StateFlow<MockTestEntity?> = _activeQuiz.asStateFlow()

    private val _activeQuizQuestions = MutableStateFlow<List<QuestionEntity>>(emptyList())
    val activeQuizQuestions: StateFlow<List<QuestionEntity>> = _activeQuizQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    // Map of QuestionID -> Choice ("A", "B", "C", "D" or numerical value string)
    private val _selectedAnswers = MutableStateFlow<Map<Long, String>>(emptyMap())
    val selectedAnswers: StateFlow<Map<Long, String>> = _selectedAnswers.asStateFlow()

    private val _secondsRemaining = MutableStateFlow(0)
    val secondsRemaining: StateFlow<Int> = _secondsRemaining.asStateFlow()

    private val _isQuizCompleted = MutableStateFlow(false)
    val isQuizCompleted: StateFlow<Boolean> = _isQuizCompleted.asStateFlow()

    private val _recentTestResult = MutableStateFlow<TestAttemptEntity?>(null)
    val recentTestResult: StateFlow<TestAttemptEntity?> = _recentTestResult.asStateFlow()

    // Timer thread handler simulator
    private var timerJob: kotlinx.coroutines.Job? = null

    fun startTest(test: MockTestEntity) {
        viewModelScope.launch {
            _activeQuiz.value = test
            _selectedAnswers.value = emptyMap()
            _currentQuestionIndex.value = 0
            _isQuizCompleted.value = false
            _recentTestResult.value = null

            // Load questions for test once
            val questionsList = repository.getQuestionsForTest(test.id).first()
            _activeQuizQuestions.value = questionsList
            _secondsRemaining.value = test.durationMinutes * 60

            // Fallback: If test has no linked questions, load some from active exam
            if (questionsList.isEmpty()) {
                val fallback = questions.value.filter { it.examTag == test.examType }.take(3)
                _activeQuizQuestions.value = fallback
            }

            startTimer()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_secondsRemaining.value > 0 && !_isQuizCompleted.value) {
                kotlinx.coroutines.delay(1000)
                _secondsRemaining.value -= 1
            }
            if (_secondsRemaining.value == 0 && !_isQuizCompleted.value) {
                submitActiveQuiz()
            }
        }
    }

    fun selectOption(questionId: Long, answerValue: String) {
        val currentMap = _selectedAnswers.value.toMutableMap()
        currentMap[questionId] = answerValue
        _selectedAnswers.value = currentMap
    }

    fun nextQuestion() {
        if (_currentQuestionIndex.value < _activeQuizQuestions.value.size - 1) {
            _currentQuestionIndex.value += 1
        }
    }

    fun prevQuestion() {
        if (_currentQuestionIndex.value > 0) {
            _currentQuestionIndex.value -= 1
        }
    }

    fun jumpToQuestion(index: Int) {
        if (index in 0 until _activeQuizQuestions.value.size) {
            _currentQuestionIndex.value = index
        }
    }

    fun submitActiveQuiz() {
        timerJob?.cancel()
        val test = _activeQuiz.value ?: return
        val questions = _activeQuizQuestions.value

        var score = 0
        var correctCount = 0
        var incorrectCount = 0
        var skippedCount = 0

        for (q in questions) {
            val userAns = _selectedAnswers.value[q.id]?.trim()?.uppercase()
            val correctAns = q.correctAnswer.trim().uppercase()

            if (userAns.isNullOrEmpty()) {
                skippedCount++
            } else if (userAns == correctAns) {
                correctCount++
                score += test.positiveMarks
            } else {
                incorrectCount++
                score -= test.negativeMarks
            }
        }

        val maxScore = questions.size * test.positiveMarks
        val timeSpent = (test.durationMinutes * 60) - _secondsRemaining.value

        val attempt = TestAttemptEntity(
            testId = test.id,
            testTitle = test.title,
            examType = test.examType,
            score = score,
            maxScore = maxScore,
            correctCount = correctCount,
            incorrectCount = incorrectCount,
            skippedCount = skippedCount,
            timeSpentSeconds = timeSpent,
            timestamp = System.currentTimeMillis()
        )

        viewModelScope.launch {
            repository.insertAttempt(attempt)
            _recentTestResult.value = attempt
            _isQuizCompleted.value = true

            // Award study points to Student Profile
            userProfile.value?.let { profile ->
                val gainedPoints = correctCount * 10
                val streakIncrement = if (testAttempts.value.take(1).isEmpty()) 1 else 0
                repository.updateProfile(
                    profile.copy(
                        points = profile.points + gainedPoints,
                        studyStreak = profile.studyStreak + streakIncrement
                    )
                )
            }
        }
    }

    fun clearActiveQuiz() {
        _activeQuiz.value = null
        _activeQuizQuestions.value = emptyList()
        _isQuizCompleted.value = false
        _recentTestResult.value = null
    }


    // --- AI Doubt Solver State ---
    private val _aiSolvingInProgress = MutableStateFlow(false)
    val aiSolvingInProgress: StateFlow<Boolean> = _aiSolvingInProgress.asStateFlow()

    private val _latestDoubtResult = MutableStateFlow<String?>(null)
    val latestDoubtResult: StateFlow<String?> = _latestDoubtResult.asStateFlow()

    fun submitNewDoubt(queryText: String, base64Image: String?) {
        if (queryText.isBlank() && base64Image.isNullOrEmpty()) return
        
        viewModelScope.launch {
            _aiSolvingInProgress.value = true
            _latestDoubtResult.value = null

            // Insert placeholder doubt in local DB with Status: "In Progress..."
            val initialDoubt = DoubtEntity(
                queryText = queryText,
                replyText = null,
                imagePath = base64Image,
                isAnswered = false,
                timestamp = System.currentTimeMillis()
            )
            val doubtId = repository.insertDoubt(initialDoubt)

            try {
                // Fetch solution from Gemini REST controller
                val aiReply = repository.solveDoubtWithAi(queryText, base64Image)

                // Update Database doubt record
                repository.updateDoubt(
                    DoubtEntity(
                        id = doubtId,
                        queryText = queryText,
                        replyText = aiReply,
                        imagePath = base64Image,
                        isAnswered = true,
                        timestamp = System.currentTimeMillis()
                    )
                )

                _latestDoubtResult.value = aiReply
            } catch (e: Exception) {
                val errorMsg = "Tutor Response Offline: ${e.localizedMessage}"
                repository.updateDoubt(
                    DoubtEntity(
                        id = doubtId,
                        queryText = queryText,
                        replyText = errorMsg,
                        imagePath = base64Image,
                        isAnswered = true,
                        timestamp = System.currentTimeMillis()
                    )
                )
                _latestDoubtResult.value = errorMsg
            } finally {
                _aiSolvingInProgress.value = false
            }
        }
    }


    // --- ADMIN MODULE CONTROLLER ACTION SERVICES ---

    fun createSubject(name: String, courseTag: String) {
        viewModelScope.launch {
            val color = when (name.lowercase()) {
                "physics" -> "#2196F3"
                "chemistry" -> "#E91E63"
                "mathematics", "math" -> "#4CAF50"
                else -> "#FF9800"
            }
            repository.insertSubject(
                SubjectEntity(
                    name = name,
                    courseTag = courseTag,
                    iconName = name.lowercase(),
                    iconColorHex = color
                )
            )
        }
    }

    fun updateSubject(subject: SubjectEntity) {
        viewModelScope.launch { repository.updateSubject(subject) }
    }

    fun deleteSubject(subject: SubjectEntity) {
        viewModelScope.launch { repository.deleteSubject(subject) }
    }

    fun createChapter(subjectId: Long, name: String, orderIndex: Int) {
        viewModelScope.launch {
            repository.insertChapter(
                ChapterEntity(subjectId = subjectId, name = name, orderIndex = orderIndex)
            )
        }
    }

    fun updateChapter(chapter: ChapterEntity) {
        viewModelScope.launch { repository.updateChapter(chapter) }
    }

    fun deleteChapter(chapter: ChapterEntity) {
        viewModelScope.launch { repository.deleteChapter(chapter) }
    }

    fun createQuestion(
        chapterId: Long,
        type: String,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctAnswer: String,
        explanation: String,
        difficulty: String,
        tags: String,
        isPyq: Boolean,
        pyqYear: Int?,
        examTag: String
    ) {
        viewModelScope.launch {
            repository.insertQuestion(
                QuestionEntity(
                    chapterId = chapterId,
                    type = type,
                    questionText = questionText,
                    optionA = optionA,
                    optionB = optionB,
                    optionC = optionC,
                    optionD = optionD,
                    correctAnswer = correctAnswer,
                    explanation = explanation,
                    difficulty = difficulty,
                    tags = tags,
                    isPyq = isPyq,
                    pyqYear = pyqYear,
                    examTag = examTag
                )
            )
        }
    }

    fun updateQuestion(question: QuestionEntity) {
        viewModelScope.launch { repository.updateQuestion(question) }
    }

    fun deleteQuestion(question: QuestionEntity) {
        viewModelScope.launch { repository.deleteQuestion(question) }
    }

    fun createMockTest(
        title: String,
        examType: String,
        testType: String,
        durationMinutes: Int,
        positiveMarks: Int,
        negativeMarks: Int,
        linkedQuestionIds: List<Long>
    ) {
        viewModelScope.launch {
            val test = MockTestEntity(
                title = title,
                examType = examType,
                testType = testType,
                durationMinutes = durationMinutes,
                positiveMarks = positiveMarks,
                negativeMarks = negativeMarks,
                questionCount = linkedQuestionIds.size,
                isPublished = true
            )
            repository.insertMockTest(test, linkedQuestionIds)
        }
    }

    fun deleteMockTest(test: MockTestEntity) {
        viewModelScope.launch { repository.deleteMockTest(test) }
    }

    fun createLecture(
        chapterId: Long,
        title: String,
        youtubeVideoId: String,
        teacherName: String,
        durationSeconds: Int,
        pdfUrl: String?,
        dppNotes: String?
    ) {
        viewModelScope.launch {
            repository.insertLecture(
                LectureEntity(
                    chapterId = chapterId,
                    title = title,
                    youtubeVideoId = youtubeVideoId,
                    teacherName = teacherName,
                    durationSeconds = durationSeconds,
                    pdfUrl = pdfUrl,
                    dppNotes = dppNotes
                )
            )
        }
    }

    fun deleteLecture(lec: LectureEntity) {
        viewModelScope.launch { repository.deleteLecture(lec) }
    }

    fun createNote(
        chapterId: Long,
        title: String,
        type: String,
        fileUrl: String,
        previewContent: String?
    ) {
        viewModelScope.launch {
            repository.insertNote(
                NoteEntity(
                    chapterId = chapterId,
                    title = title,
                    type = type,
                    fileUrl = fileUrl,
                    previewContent = previewContent
                )
            )
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch { repository.deleteNote(note) }
    }

    fun createBanner(title: String, description: String, badgeText: String?, actionRoute: String) {
        viewModelScope.launch {
            repository.insertBanner(
                BannerEntity(
                    imageUrl = null,
                    title = title,
                    description = description,
                    badgeText = badgeText,
                    actionRoute = actionRoute,
                    isActive = true
                )
            )
        }
    }

    fun deleteBanner(banner: BannerEntity) {
        viewModelScope.launch { repository.deleteBanner(banner) }
    }

    fun updateSubscriptionPlan(newPlan: String) {
        viewModelScope.launch {
            userProfile.value?.let { profile ->
                repository.updateProfile(profile.copy(subscriptionPlan = newPlan))
            }
        }
    }
}
