package com.mira.android.data.local.entity
import androidx.room.*
@Entity(tableName = "notes")
data class NoteEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val title: String, val body: String, val pinned: Boolean = false, val createdAt: Long = System.currentTimeMillis(), val updatedAt: Long, val sourceType: String = "NOTE", val category:String="", val tags:String="", val status:String="", val scheduledAt:Long?=null)
