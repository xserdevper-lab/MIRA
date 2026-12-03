package com.mira.android.data.local
import android.content.Context
import androidx.room.*
import com.mira.android.data.local.dao.*
import com.mira.android.data.local.entity.*
@Database(entities = [KnowledgeDocumentEntity::class, KnowledgeChunkEntity::class, KnowledgeChunkFtsEntity::class, KnowledgeEntryEntity::class, NoteEntity::class, ChatMessageEntity::class], version = 3, exportSchema = true)
abstract class MiraDatabase : RoomDatabase() {
    abstract fun knowledgeDao(): KnowledgeDao
    abstract fun noteDao(): NoteDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun searchDao(): SearchDao
    companion object { fun create(context: Context): MiraDatabase = Room.databaseBuilder(context.applicationContext, MiraDatabase::class.java, "mira.db").addMigrations(Migrations.From1To2, Migrations.From2To3).build() }
}
