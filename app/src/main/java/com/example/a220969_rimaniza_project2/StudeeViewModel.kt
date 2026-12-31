package com.example.a220969_rimaniza_project2
import kotlinx.coroutines.tasks.await
import androidx.compose.runtime.*
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a220969_rimaniza_project2.data.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
class StudeeViewModel(application: Application) : AndroidViewModel(application) {
    private val database = StudeeDatabase.getDatabase(application)
    private val repository = StudeeRepository(database)
    var flashcards by mutableStateOf<List<FlashcardEntity>>(emptyList())
        private set
    init { viewModelScope.launch { database.flashcardDao().observe().collect { flashcards = it } } }
    fun saveFlashcard(card: FlashcardEntity) { viewModelScope.launch { if(card.id == 0) database.flashcardDao().insert(card) else database.flashcardDao().update(card) } }
    fun deleteFlashcard(card: FlashcardEntity) { viewModelScope.launch { database.flashcardDao().delete(card) } }

    private var profile by mutableStateOf(ProfileEntity())
    private var settings by mutableStateOf(SettingsEntity())
    var accountName by mutableStateOf(com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.displayName.orEmpty())
        private set
    suspend fun refreshAccountName() {
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser ?: return
        try { user.reload().await() } catch (_: Exception) { }
        accountName = user.displayName.orEmpty()
    }
    suspend fun saveAccountName(name: String) {
        require(name.isNotBlank())
        val user = requireNotNull(com.google.firebase.auth.FirebaseAuth.getInstance().currentUser)
        user.updateProfile(com.google.firebase.auth.UserProfileChangeRequest.Builder().setDisplayName(name).build()).await()
        accountName = name
    }
    val profileName get() = profile.name
    val matricNumber get() = profile.matricNumber
    val programme get() = profile.programme
    val semester get() = settings.semester
    val currentWeek get() = settings.currentWeek
    val totalSemesterWeeks get() = settings.totalSemesterWeeks
    var subjects by mutableStateOf<List<SubjectEntity>>(emptyList())
        private set
    var notes by mutableStateOf<List<StudyNoteEntity>>(emptyList())
        private set
    var classes by mutableStateOf<List<ClassScheduleEntity>>(emptyList())
        private set
    init {
        viewModelScope.launch { repository.subjects.collect { subjects = it } }
        viewModelScope.launch { repository.notes.collect { notes = it } }
        viewModelScope.launch { repository.classes.collect { classes = it } }
        viewModelScope.launch { repository.profile.collect { profile = it ?: ProfileEntity() } }
        viewModelScope.launch { repository.settings.collect { settings = it ?: SettingsEntity(); StudeePreferences.darkMode = settings.darkMode; StudeePreferences.notificationsEnabled = settings.notificationsEnabled } }
    }
    fun updateProfile(name: String, matric: String, course: String) {
        if (name.isNotBlank() && matric.isNotBlank() && course.isNotBlank()) viewModelScope.launch { repository.save(ProfileEntity(name = name.trim(), matricNumber = matric.trim(), programme = course.trim())) }
    }
    private fun saveSettings(value: SettingsEntity) { settings = value; viewModelScope.launch { repository.save(value) } }
    fun updateSemester(semester: Int, week: Int, totalWeeks: Int = totalSemesterWeeks) {
        if (semester in 1..8 && totalWeeks in 12..14 && week in 1..totalWeeks) saveSettings(settings.copy(semester = semester, currentWeek = week, totalSemesterWeeks = totalWeeks))
    }
    fun setDarkMode(value: Boolean) { StudeePreferences.darkMode = value; saveSettings(settings.copy(darkMode = value)) }
    fun setNotifications(value: Boolean) { StudeePreferences.notificationsEnabled = value; saveSettings(settings.copy(notificationsEnabled = value)) }
    // TASK MANAGEMENT
    var tasks by mutableStateOf<List<TaskEntity>>(emptyList())
        private set

    init {
        viewModelScope.launch {
            repository.allTasks.collect { tasks = it }
        }
    }

    fun isCompleted(index: Int): Boolean = tasks.getOrNull(index)?.isCompleted == true
    val completedCount: Int get() = tasks.count { it.isCompleted }

    fun toggleCompleted(index: Int) {
        val task = tasks.getOrNull(index) ?: return
        viewModelScope.launch { repository.toggleCompleted(task.id) }
    }

    fun addTask(name: String, description: String, dueDate: String = "", dueTime: String = "") {
        if (name.isNotBlank()) {
            viewModelScope.launch {
                repository.insert(TaskEntity(name.trim(), description.trim(), dueDate, dueTime))
            }
        }
    }

    fun updateTask(index: Int, name: String, description: String, dueDate: String, dueTime: String) {
        val task = tasks.getOrNull(index) ?: return
        if (name.isNotBlank()) {
            viewModelScope.launch {
                repository.update(task.copy(taskName = name.trim(), taskDescription = description.trim(), dueDate = dueDate, dueTime = dueTime))
            }
        }
    }

    fun deleteTask(index: Int) {
        val task = tasks.getOrNull(index) ?: return
        viewModelScope.launch { repository.delete(task) }
    }

    // SUBJECT TASK PROGRESS
    fun getSubjectTaskCount(subjectName: String): Int {
        return tasks.count {
            it.taskName.trim().equals(subjectName.trim(), ignoreCase = true)
        }
    }

    fun getSubjectCompletedCount(subjectName: String): Int {
        return tasks.indices.count { index ->
            tasks[index].taskName.trim().equals(subjectName.trim(), ignoreCase = true) &&
                    isCompleted(index)
        }
    }

    fun getSubjectProgress(subjectName: String): Float {
        val total = getSubjectTaskCount(subjectName)
        val completed = getSubjectCompletedCount(subjectName)
        return if (total > 0) completed.toFloat() / total else 0f
    }


    fun subjectId(index: Int): Int = subjects.getOrNull(index)?.id ?: -1
    fun subjectForId(id: Int): SubjectEntity? = subjects.find { it.id == id }
    fun notesForSubject(id: Int) = notes.filter { it.subjectId == id }
    fun addNote(subjectId: Int, title: String, content: String, imagePath: String? = null) {
        if (subjectForId(subjectId) != null && title.isNotBlank() && content.isNotBlank()) viewModelScope.launch { repository.insert(StudyNoteEntity(subjectId = subjectId, title = title.trim(), content = content.trim(), imagePath = imagePath)) }
    }
    fun updateNote(id: Int, title: String, content: String) {
        val note = notes.find { it.id == id } ?: return
        if (title.isNotBlank() && content.isNotBlank()) viewModelScope.launch { repository.update(note.copy(title = title.trim(), content = content.trim())) }
    }
    fun deleteNote(id: Int) { val note = notes.find { it.id == id } ?: return; viewModelScope.launch { repository.delete(note) } }
    fun addSubject(code: String, name: String) { if (code.isNotBlank() && name.isNotBlank()) viewModelScope.launch { repository.insert(SubjectEntity(code.trim(), name.trim())) } }
    fun updateSubject(index: Int, code: String, name: String) { val subject = subjects.getOrNull(index) ?: return; if (code.isNotBlank() && name.isNotBlank()) viewModelScope.launch { repository.update(subject.copy(code = code.trim(), name = name.trim())) } }
    fun deleteSubject(index: Int) { val subject = subjects.getOrNull(index) ?: return; viewModelScope.launch { repository.delete(subject) } }
    fun addClass(day: String, code: String, name: String, start: String, end: String, location: String) {
        if (listOf(code,name,start,end,location).all { it.isNotBlank() }) viewModelScope.launch { repository.insert(ClassScheduleEntity(day,code.trim(),name.trim(),start.trim(),end.trim(),location.trim())) }
    }
    fun updateClass(index: Int, day: String, code: String, name: String, start: String, end: String, location: String) {
        val item = classes.getOrNull(index) ?: return
        if (listOf(code,name,start,end,location).all { it.isNotBlank() }) viewModelScope.launch { repository.update(ClassScheduleEntity(day,code.trim(),name.trim(),start.trim(),end.trim(),location.trim(),item.id)) }
    }
    fun deleteClass(index: Int) { val item = classes.getOrNull(index) ?: return; viewModelScope.launch { repository.delete(item) } }
}
