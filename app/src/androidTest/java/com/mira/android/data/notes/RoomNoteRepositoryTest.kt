package com.mira.android.data.notes

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.mira.android.data.local.MiraDatabase
import com.mira.android.domain.model.NoteDraft
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RoomNoteRepositoryTest {
    @Test fun stores_free_form_text_and_orders_pinned_first() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, MiraDatabase::class.java).build()
        try {
            val repository = RoomNoteRepository(database.noteDao())
            repository.create(NoteDraft("HR แจ้งคอมเสียเวลา 10.20 น."))
            val importantId = repository.create(NoteDraft("วันนี้ตอนบ่ายมีประชุม"))
            repository.setPinned(importantId, true)
            val notes = repository.observeNotes().first()
            assertEquals("วันนี้ตอนบ่ายมีประชุม", notes.first().body)
            assertEquals(true, notes.first().pinned)
        } finally { database.close() }
    }
}
