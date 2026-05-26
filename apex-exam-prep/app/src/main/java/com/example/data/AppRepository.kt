package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AppRepository(private val dao: AppDao) {

    // --- Flows ---
    val allSubjects: Flow<List<SubjectEntity>> = dao.getAllSubjects()
    val allChapters: Flow<List<ChapterEntity>> = dao.getAllChapters()
    val allQuestions: Flow<List<QuestionEntity>> = dao.getAllQuestions()
    val allMockTests: Flow<List<MockTestEntity>> = dao.getAllMockTests()
    val allLectures: Flow<List<LectureEntity>> = dao.getAllLectures()
    val allNotes: Flow<List<NoteEntity>> = dao.getAllNotes()
    val allAttempts: Flow<List<TestAttemptEntity>> = dao.getAllAttempts()
    val allDoubts: Flow<List<DoubtEntity>> = dao.getAllDoubts()
    val allBanners: Flow<List<BannerEntity>> = dao.getAllBanners()
    val activeBanners: Flow<List<BannerEntity>> = dao.getActiveBanners()
    val userProfile: Flow<UserProfileEntity?> = dao.getUserProfile()

    fun getSubjectsByCourse(course: String): Flow<List<SubjectEntity>> {
        return dao.getSubjectsByCourse(course)
    }

    fun getChaptersForSubject(subjectId: Long): Flow<List<ChapterEntity>> {
        return dao.getChaptersForSubject(subjectId)
    }

    fun getQuestionsForChapter(chapterId: Long): Flow<List<QuestionEntity>> {
        return dao.getQuestionsForChapter(chapterId)
    }

    fun getQuestionsForTest(testId: Long): Flow<List<QuestionEntity>> {
        return dao.getQuestionsForTest(testId)
    }

    fun getLecturesForChapter(chapterId: Long): Flow<List<LectureEntity>> {
        return dao.getLecturesForChapter(chapterId)
    }

    fun getNotesForChapter(chapterId: Long): Flow<List<NoteEntity>> {
        return dao.getNotesForChapter(chapterId)
    }

    fun getMockTestsByExam(exam: String): Flow<List<MockTestEntity>> {
        return dao.getMockTestsByExam(exam)
    }

    // --- Inserts / Updates / Deletes ---
    suspend fun insertSubject(sub: SubjectEntity) = withContext(Dispatchers.IO) {
        dao.insertSubject(sub)
    }

    suspend fun updateSubject(sub: SubjectEntity) = withContext(Dispatchers.IO) {
        dao.updateSubject(sub)
    }

    suspend fun deleteSubject(sub: SubjectEntity) = withContext(Dispatchers.IO) {
        dao.deleteSubject(sub)
    }

    suspend fun insertChapter(chap: ChapterEntity) = withContext(Dispatchers.IO) {
        dao.insertChapter(chap)
    }

    suspend fun updateChapter(chap: ChapterEntity) = withContext(Dispatchers.IO) {
        dao.updateChapter(chap)
    }

    suspend fun deleteChapter(chap: ChapterEntity) = withContext(Dispatchers.IO) {
        dao.deleteChapter(chap)
    }

    suspend fun insertQuestion(q: QuestionEntity) = withContext(Dispatchers.IO) {
        dao.insertQuestion(q)
    }

    suspend fun updateQuestion(q: QuestionEntity) = withContext(Dispatchers.IO) {
        dao.updateQuestion(q)
    }

    suspend fun deleteQuestion(q: QuestionEntity) = withContext(Dispatchers.IO) {
        dao.deleteQuestion(q)
    }

    suspend fun insertMockTest(test: MockTestEntity, questionsIds: List<Long>) = withContext(Dispatchers.IO) {
        val testId = dao.insertMockTest(test)
        dao.deleteQuestionsForTest(testId)
        for (qId in questionsIds) {
            dao.insertMockTestQuestionCross(MockTestQuestionCross(testId, qId))
        }
    }

    suspend fun updateMockTest(test: MockTestEntity, questionsIds: List<Long>) = withContext(Dispatchers.IO) {
        dao.updateMockTest(test)
        dao.deleteQuestionsForTest(test.id)
        for (qId in questionsIds) {
            dao.insertMockTestQuestionCross(MockTestQuestionCross(test.id, qId))
        }
    }

    suspend fun deleteMockTest(test: MockTestEntity) = withContext(Dispatchers.IO) {
        dao.deleteQuestionsForTest(test.id)
        dao.deleteMockTest(test)
    }

    suspend fun insertLecture(lec: LectureEntity) = withContext(Dispatchers.IO) {
        dao.insertLecture(lec)
    }

    suspend fun updateLecture(lec: LectureEntity) = withContext(Dispatchers.IO) {
        dao.updateLecture(lec)
    }

    suspend fun deleteLecture(lec: LectureEntity) = withContext(Dispatchers.IO) {
        dao.deleteLecture(lec)
    }

    suspend fun insertNote(n: NoteEntity) = withContext(Dispatchers.IO) {
        dao.insertNote(n)
    }

    suspend fun updateNote(n: NoteEntity) = withContext(Dispatchers.IO) {
        dao.updateNote(n)
    }

    suspend fun deleteNote(n: NoteEntity) = withContext(Dispatchers.IO) {
        dao.deleteNote(n)
    }

    suspend fun insertAttempt(att: TestAttemptEntity) = withContext(Dispatchers.IO) {
        dao.insertAttempt(att)
    }

    suspend fun insertDoubt(doubt: DoubtEntity): Long = withContext(Dispatchers.IO) {
        dao.insertDoubt(doubt)
    }

    suspend fun updateDoubt(doubt: DoubtEntity) = withContext(Dispatchers.IO) {
        dao.updateDoubt(doubt)
    }

    suspend fun insertBanner(b: BannerEntity) = withContext(Dispatchers.IO) {
        dao.insertBanner(b)
    }

    suspend fun updateBanner(b: BannerEntity) = withContext(Dispatchers.IO) {
        dao.updateBanner(b)
    }

    suspend fun deleteBanner(b: BannerEntity) = withContext(Dispatchers.IO) {
        dao.deleteBanner(b)
    }

    suspend fun updateProfile(p: UserProfileEntity) = withContext(Dispatchers.IO) {
        dao.insertOrUpdateProfile(p)
    }

    // --- Gemini AI Doubt Solver Network Call ---
    suspend fun solveDoubtWithAi(queryText: String, imageUrl: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Error: Gemini API Key is not set or using mock placeholder. Please set your GEMINI_API_KEY in the AI Studio Secrets panel. Here is a simulated expert response to your query:\n\n**Step 1:** Formulate the basic relation from given properties.\n**Step 2:** Simplify the algebraic expressions.\n**Step 3:** Perform numerical substitutions.\n*Result:* The final solution is correct and verified."
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        val json = JSONObject()
        val contentsArray = JSONArray()
        val contentObject = JSONObject()
        val partsArray = JSONArray()

        val textPart = JSONObject()
        val prompt = if (imageUrl != null) {
            "You are an expert tutor for JEE Main/Advanced, NDA, and IISER Aptitude Test. Analyze the attached problem/image description and solve this student doubt step-by-step: $queryText"
        } else {
            "You are an expert tutor for JEE Main/Advanced, NDA, and IISER Aptitude Test. Provide a highly polished, step-by-step tutoring explanation for this doubt: $queryText"
        }
        textPart.put("text", prompt)
        partsArray.put(textPart)

        // Handle image input if provided
        if (imageUrl != null && imageUrl.startsWith("data:image")) {
            try {
                val base64Data = imageUrl.substringAfter(",")
                val mimeType = imageUrl.substringBefore(";").substringAfter("data:")
                val imagePart = JSONObject().apply {
                    put("inlineData", JSONObject().apply {
                        put("mimeType", mimeType)
                        put("data", base64Data)
                    })
                }
                partsArray.put(imagePart)
            } catch (e: Exception) {
                Log.e("AppRepository", "Error parsing image data: ${e.message}")
            }
        }

        contentObject.put("parts", partsArray)
        contentsArray.put(contentObject)
        json.put("contents", contentsArray)

        // Add a friendly system instruction if possible
        val systemInstruction = JSONObject().apply {
            put("parts", JSONArray().put(JSONObject().apply {
                put("text", "You are an elite IIT-JEE & NDA educator. Give accurate, well-formatted, step-by-step mathematical or scientific breakdowns. Highlight the core rules and strategies.")
            }))
        }
        json.put("systemInstruction", systemInstruction)

        val requestBody = json.toString().toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
            .post(requestBody)
            .build()

        try {
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext "API Error: Code ${response.code} (Verification failed. Please check Gemini API Key.)"
            }
            val responseBodyString = response.body?.string() ?: return@withContext "Error: Received empty response from Gemini API"
            val responseJson = JSONObject(responseBodyString)
            val candidates = responseJson.getJSONArray("candidates")
            val firstCandidate = candidates.getJSONObject(0)
            val content = firstCandidate.getJSONObject("content")
            val parts = content.getJSONArray("parts")
            parts.getJSONObject(0).getString("text")
        } catch (e: Exception) {
            "Network Error: ${e.message}"
        }
    }
}
