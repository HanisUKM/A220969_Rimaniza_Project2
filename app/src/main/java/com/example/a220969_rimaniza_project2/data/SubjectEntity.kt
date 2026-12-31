package com.example.a220969_rimaniza_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    val code: String,
    val name: String,
    @PrimaryKey(autoGenerate = true) val id: Int = 0
)
