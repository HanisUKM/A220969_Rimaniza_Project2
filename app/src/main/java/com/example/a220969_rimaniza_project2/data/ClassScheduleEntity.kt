package com.example.a220969_rimaniza_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "class_schedule")
data class ClassScheduleEntity(
    val day: String,
    val subjectCode: String,
    val subjectName: String,
    val startTime: String,
    val endTime: String,
    val location: String,
    @PrimaryKey(autoGenerate = true) val id: Int = 0
)
