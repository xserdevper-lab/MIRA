package com.mira.android.data.local
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
object Migrations { val From1To2 = object : Migration(1, 2) { override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("ALTER TABLE knowledge_chunks ADD COLUMN sourceType TEXT NOT NULL DEFAULT 'PDF_CHUNK'")
    db.execSQL("ALTER TABLE knowledge_entries ADD COLUMN sourceType TEXT NOT NULL DEFAULT 'KNOWLEDGE_ENTRY'")
    db.execSQL("ALTER TABLE notes ADD COLUMN sourceType TEXT NOT NULL DEFAULT 'NOTE'")
} }; val From2To3 = object : Migration(2,3) { override fun migrate(db:SupportSQLiteDatabase) {
    db.execSQL("ALTER TABLE notes ADD COLUMN category TEXT NOT NULL DEFAULT ''");db.execSQL("ALTER TABLE notes ADD COLUMN tags TEXT NOT NULL DEFAULT ''");db.execSQL("ALTER TABLE notes ADD COLUMN status TEXT NOT NULL DEFAULT ''");db.execSQL("ALTER TABLE notes ADD COLUMN scheduledAt INTEGER")
    db.execSQL("ALTER TABLE knowledge_entries ADD COLUMN category TEXT NOT NULL DEFAULT ''");db.execSQL("ALTER TABLE knowledge_entries ADD COLUMN code TEXT NOT NULL DEFAULT ''");db.execSQL("ALTER TABLE knowledge_entries ADD COLUMN meaning TEXT NOT NULL DEFAULT ''");db.execSQL("ALTER TABLE knowledge_entries ADD COLUMN program TEXT NOT NULL DEFAULT ''");db.execSQL("ALTER TABLE knowledge_entries ADD COLUMN tableName TEXT NOT NULL DEFAULT ''");db.execSQL("ALTER TABLE knowledge_entries ADD COLUMN location TEXT NOT NULL DEFAULT ''");db.execSQL("ALTER TABLE knowledge_entries ADD COLUMN notes TEXT NOT NULL DEFAULT ''");db.execSQL("ALTER TABLE knowledge_entries ADD COLUMN provenance TEXT NOT NULL DEFAULT 'MANUAL'");db.execSQL("ALTER TABLE knowledge_entries ADD COLUMN userEdited INTEGER NOT NULL DEFAULT 1")
} } }
