package com.example.a220969_rimaniza_project2.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface StudyNoteDao {
    @Query("SELECT * FROM study_notes ORDER BY id")
    fun observe(): Flow<List<StudyNoteEntity>>
    @Insert suspend fun insert(value: StudyNoteEntity)
    @Update suspend fun update(value: StudyNoteEntity)
    @Delete suspend fun delete(value: StudyNoteEntity)
}
