package com.example.a220969_rimaniza_project2.data

import androidx.room.*
@Entity(tableName = "profile")
data class ProfileEntity(@PrimaryKey val id: Int = 1, val name: String = "", val matricNumber: String = "", val programme: String = "")
