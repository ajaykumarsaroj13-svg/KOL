package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val courseTag: String, // "JEE Main", "JEE Advanced", "NDA", "IISER", "Class 11", "Class 12"
    val iconName: String, // "physics", "chemistry", "math", "gat", "general"
    val iconColorHex: String
)

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val name: String,
    val orderIndex: Int
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: Long,
    val type: String, // "MCQ", "Numerical", "Integer"
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String, // "A", "B", "C", "D", or numerical value
    val explanation: String,
    val difficulty: String, // "Easy", "Medium", "Hard"
    val tags: String, // Comma-separated tags
    val imagePath: String? = null,
    val isPyq: Boolean = false,
    val pyqYear: Int? = null,
    val examTag: String? = null // Optional extra exam-specific tag
)

@Entity(tableName = "mock_tests")
data class MockTestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val examType: String, // "JEE Main", "JEE Advanced", "NDA", "IISER", "Class 11", "Class 12"
    val testType: String, // "Full Syllabus", "Chapter-wise", "Topic Quiz"
    val durationMinutes: Int,
    val positiveMarks: Int,
    val negativeMarks: Int,
    val isPublished: Boolean = true,
    val scheduledTime: Long = 0L, // 0 for any-time test, or timestamp
    val questionCount: Int = 0
)

@Entity(tableName = "mock_test_questions", primaryKeys = ["testId", "questionId"])
data class MockTestQuestionCross(
    val testId: Long,
    val questionId: Long
)

@Entity(tableName = "lectures")
data class LectureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: Long,
    val title: String,
    val youtubeVideoId: String, // "dQw4w9WgXcQ" etc
    val teacherName: String,
    val durationSeconds: Int,
    val pdfUrl: String? = null,
    val dppNotes: String? = null // Daily Practice Problem text/content
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: Long,
    val title: String,
    val type: String, // "Short Notes", "Formula Sheet", "Revision Notes"
    val fileUrl: String, // Placeholder URL
    val previewContent: String? = null // Quick text preview for studying within the app
)

@Entity(tableName = "test_attempts")
data class TestAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val testId: Long,
    val testTitle: String,
    val examType: String,
    val score: Int,
    val maxScore: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val skippedCount: Int,
    val timeSpentSeconds: Int,
    val timestamp: Long
)

@Entity(tableName = "doubts")
data class DoubtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val queryText: String,
    val replyText: String?,
    val imagePath: String? = null,
    val isAnswered: Boolean,
    val timestamp: Long
)

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val imageUrl: String?, // Or color hex
    val title: String,
    val description: String,
    val badgeText: String?,
    val actionRoute: String,
    val isActive: Boolean = true
)

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String = "default_user",
    val name: String,
    val email: String,
    val targetExam: String, // "JEE Main", "JEE Advanced", "NDA", etc
    val subscriptionPlan: String, // "Free", "Pro", "Premium"
    val studyStreak: Int = 1,
    val points: Int = 100
)
