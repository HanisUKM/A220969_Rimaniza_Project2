package com.example.a220969_rimaniza_project2.data
import kotlinx.coroutines.flow.Flow
class StudeeRepository(db: StudeeDatabase) {
    // TASK MANAGEMENT
    private val tasksDao = db.taskDao()
    val allTasks: Flow<List<TaskEntity>> = tasksDao.getAll()
    suspend fun insert(task: TaskEntity) = tasksDao.insert(task)
    suspend fun update(task: TaskEntity) = tasksDao.update(task)
    suspend fun delete(task: TaskEntity) = tasksDao.delete(task)
    suspend fun toggleCompleted(id: Int) = tasksDao.toggleCompleted(id)

    // STUDY MANAGEMENT
    private val subjectsDao = db.subjectDao()
    val subjects = subjectsDao.observe()
    suspend fun insert(value: SubjectEntity) = subjectsDao.insert(value)
    suspend fun update(value: SubjectEntity) = subjectsDao.update(value)
    suspend fun delete(value: SubjectEntity) = subjectsDao.delete(value)

    // NOTES MANAGEMENT
    private val notesDao = db.noteDao()
    val notes = notesDao.observe()
    suspend fun insert(value: StudyNoteEntity) = notesDao.insert(value)
    suspend fun update(value: StudyNoteEntity) = notesDao.update(value)
    suspend fun delete(value: StudyNoteEntity) = notesDao.delete(value)

    // TIMETABLE MANAGEMENT
    private val classesDao = db.classDao()
    val classes = classesDao.observe()
    suspend fun insert(value: ClassScheduleEntity) = classesDao.insert(value)
    suspend fun update(value: ClassScheduleEntity) = classesDao.update(value)
    suspend fun delete(value: ClassScheduleEntity) = classesDao.delete(value)

    // PROFILE MANAGEMENT
    private val profileDao = db.profileDao()
    val profile = profileDao.observe()
    suspend fun save(value: ProfileEntity) = profileDao.save(value)

    // SETTINGS MANAGEMENT
    private val settingsDao = db.settingsDao()
    val settings = settingsDao.observe()
    suspend fun save(value: SettingsEntity) = settingsDao.save(value)
}
