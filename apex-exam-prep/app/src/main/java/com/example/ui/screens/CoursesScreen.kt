package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChapterEntity
import com.example.data.LectureEntity
import com.example.data.NoteEntity
import com.example.data.SubjectEntity
import com.example.viewmodel.MainViewModel

@Composable
fun CoursesScreen(viewModel: MainViewModel) {
    val selectedExam by viewModel.selectedExam.collectAsState()
    val subjectsList by viewModel.subjects.collectAsState()
    val selectedSubject by viewModel.selectedSubject.collectAsState()
    val selectedChapter by viewModel.selectedChapter.collectAsState()

    // Filter subjects by selected course
    val filteredSubjects = subjectsList.filter { it.courseTag.equals(selectedExam, ignoreCase = true) }

    AnimatedContent(
        targetState = Triple(selectedSubject, selectedChapter, filteredSubjects),
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        }
    ) { (subject, chapter, subjects) ->
        when {
            chapter != null -> {
                ChapterDetailWorkspace(
                    chapter = chapter,
                    viewModel = viewModel,
                    onBack = { viewModel.selectChapter(null) }
                )
            }
            subject != null -> {
                SubjectChaptersList(
                    subject = subject,
                    viewModel = viewModel,
                    onBack = { viewModel.selectSubject(null) }
                )
            }
            else -> {
                SubjectSelectionGrid(
                    examName = selectedExam,
                    subjects = subjects,
                    onSubjectSelected = { viewModel.selectSubject(it) }
                )
            }
        }
    }
}

@Composable
fun SubjectSelectionGrid(
    examName: String,
    subjects: List<SubjectEntity>,
    onSubjectSelected: (SubjectEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "$examName Syllabus Library",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Select a subject to access premium chapters, lessons, DPPs and formula guides.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        if (subjects.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "Empty",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No subjects added yet for $examName",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "As Admin, you can add subjects from the 'Admin' tab.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(subjects) { subject ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSubjectSelected(subject) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val colorValue = try {
                                Color(android.graphics.Color.parseColor(subject.iconColorHex))
                            } catch (e: Exception) {
                                MaterialTheme.colorScheme.primary
                            }

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(colorValue.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (subject.iconName.lowercase()) {
                                        "physics" -> Icons.Default.Bolt
                                        "chemistry" -> Icons.Default.Science
                                        "mathematics", "math" -> Icons.Default.Calculate
                                        else -> Icons.Default.MenuBook
                                    },
                                    contentDescription = subject.name,
                                    tint = colorValue,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = subject.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tap to explore chapters",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }

                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectChaptersList(
    subject: SubjectEntity,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val chaptersList by viewModel.chapters.collectAsState()
    val lectures by viewModel.lectures.collectAsState()

    // Filter chapters belonging to this subject
    val filteredChapters = chaptersList.filter { it.subjectId == subject.id }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subject.courseTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Divider()

        if (filteredChapters.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FolderZip,
                        contentDescription = "Empty chapters",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No study chapters added yet for ${subject.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "Use the Admin Panel tab to append interactive chapters.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredChapters) { chapter ->
                    // Calculate quick progress simulation
                    val chapterLectures = lectures.filter { it.chapterId == chapter.id }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectChapter(chapter) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Chapter ${chapter.orderIndex}: ${chapter.name}",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${chapterLectures.size} Available Video Lectures",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            IconButton(onClick = { viewModel.selectChapter(chapter) }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowOutward,
                                    contentDescription = "Open",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChapterDetailWorkspace(
    chapter: ChapterEntity,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val allLectures by viewModel.lectures.collectAsState()
    val allNotes by viewModel.notes.collectAsState()

    val chapterLectures = allLectures.filter { it.chapterId == chapter.id }
    val chapterNotes = allNotes.filter { it.chapterId == chapter.id }

    var selectedSectionTab by remember { mutableStateOf(0) } // 0 = Video Lessons, 1 = Formula & Notes
    var activeLecturePlaying by remember { mutableStateOf<LectureEntity?>(null) }
    var activeFormulaSheetRead by remember { mutableStateOf<NoteEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = {
                if (activeLecturePlaying != null) {
                    activeLecturePlaying = null
                } else if (activeFormulaSheetRead != null) {
                    activeFormulaSheetRead = null
                } else {
                    onBack()
                }
            }) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = chapter.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Unit Progress Center",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Divider()

        if (activeLecturePlaying != null) {
            VideoLectureDisplayModule(
                lecture = activeLecturePlaying!!,
                chapterLectures = chapterLectures,
                onSelectLecture = { activeLecturePlaying = it }
            )
        } else if (activeFormulaSheetRead != null) {
            NoteFormulaReaderModule(
                note = activeFormulaSheetRead!!,
                onClose = { activeFormulaSheetRead = null }
            )
        } else {
            TabRow(selectedTabIndex = selectedSectionTab) {
                Tab(selected = selectedSectionTab == 0, onClick = { selectedSectionTab = 0 }) {
                    Box(modifier = Modifier.padding(12.dp)) { Text("Video Lessons (${chapterLectures.size})") }
                }
                Tab(selected = selectedSectionTab == 1, onClick = { selectedSectionTab = 1 }) {
                    Box(modifier = Modifier.padding(12.dp)) { Text("Formulas & Notes (${chapterNotes.size})") }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            when (selectedSectionTab) {
                0 -> {
                    if (chapterLectures.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No lectures added for this chapter yet.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(chapterLectures) { lecture ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { activeLecturePlaying = lecture },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                                        }
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = lecture.title, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "Educator: ${lecture.teacherName}",
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                        }
                                        Text(text = "${lecture.durationSeconds / 60}m", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (chapterNotes.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No formula sheets or notes created yet.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(chapterNotes) { note ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { activeFormulaSheetRead = note },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = note.title, fontWeight = FontWeight.Bold)
                                            Text(text = note.type, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                        }
                                        Button(onClick = { activeFormulaSheetRead = note }) {
                                            Text("Read")
                                        }
                                    }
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
fun VideoLectureDisplayModule(
    lecture: LectureEntity,
    chapterLectures: List<LectureEntity>,
    onSelectLecture: (LectureEntity) -> Unit
) {
    var isDownloadComplete by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Mock Video Player box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color.Black, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.SmartDisplay,
                    contentDescription = "Video playing",
                    tint = Color.Red,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Streaming Video via Youtube API Mock",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(text = "ID: ${lecture.youtubeVideoId}", color = Color.Gray, fontSize = 11.sp)
            }
        }

        // Educator profile card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.tertiary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.AssignmentInd, contentDescription = null, tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = lecture.teacherName, fontWeight = FontWeight.Bold)
                    Text(text = "Apex Educator Specialist", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Title and notes
        Column {
            Text(text = lecture.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            lecture.dppNotes?.let { dpp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "Daily Practice Problem Assignments (DPP)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = dpp, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Action controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { isDownloadComplete = true },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(imageVector = Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isDownloadComplete) "PDF Downloaded" else "Lecture PDF notes")
            }
        }

        // Related lectures lists
        Divider()
        Text(text = "Next Playlist Video Lectures", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(chapterLectures.filter { it.id != lecture.id }) { related ->
                Card(
                    modifier = Modifier
                        .width(220.dp)
                        .clickable { onSelectLecture(related) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = related.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                        Text(text = related.teacherName, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Duration: ${related.durationSeconds / 60} min", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun NoteFormulaReaderModule(
    note: NoteEntity,
    onClose: () -> Unit
) {
    var downloaded by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = note.type.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = { downloaded = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (downloaded) "Downloaded PDF" else "Download PDF", fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = note.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        // Real-readable content previews
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Quick Desktop Study Sheet Preview", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = note.previewContent ?: "This study sheet formulas block is ready for download. Tap 'Download PDF' above to save the complete High-Resolution chapter mind-map to your device downloads folder.",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 24.sp
                )
            }
        }

        OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
            Text("Close Preview")
        }
    }
}
