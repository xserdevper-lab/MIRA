package com.mira.android.data.local
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
object Migrations { val From1To2 = object : Migration(1, 2) { override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("ALTER TABLE knowledge_chunks ADD COLUMN sourceType TEXT NOT NULL DEFAULT 'PDF_CHUNK'")
    db.execSQL("ALTER TABLE knowledge_entries ADD COLUMN sourceType TEXT NOT NULL DEFAULT 'KNOWLEDGE_ENTRY'")
    db.execSQL("ALTER TABLE notes ADD COLUMN sourceType TEXT NOT NULL DEFAULT 'NOTE'")
} } }
