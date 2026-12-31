package com.example.a220969_rimaniza_project2.data

import androidx.room.*
@Entity(tableName = "study_notes", foreignKeys = [ForeignKey(entity = SubjectEntity::class, parentColumns = ["id"], childColumns = ["subjectId"], onDelete = ForeignKey.CASCADE)], indices = [Index("subjectId")])
data class StudyNoteEntity(@PrimaryKey(autoGenerate = true) val id: Int = 0, val subjectId: Int, val title: String, val content: String, val imagePath: String? = null)
