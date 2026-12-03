package com.mira.android.feature.notes

import com.mira.android.domain.model.*
import com.mira.android.domain.repository.NoteRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class NoteListViewModelTest {
    @Test fun confirmation_is_the_only_path_that_persists() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = NoteListViewModel(repository)
        val draft = NoteDraft("วันนี้ตอนบ่ายมีประชุม")
        viewModel.cancelRemember()
        assertEquals(0, repository.created)
        viewModel.confirmRemember(draft)
        assertEquals(1, repository.created)
    }
}

private class FakeNoteRepository : NoteRepository {
    var created = 0
    override fun observeNotes(): Flow<List<Note>> = flowOf(emptyList())
    override suspend fun get(id: Long) = null
    override suspend fun create(draft: NoteDraft): Long { created++; return created.toLong() }
    override suspend fun update(note: Note) = Unit
    override suspend fun delete(id: Long) = Unit
    override suspend fun setPinned(id: Long, pinned: Boolean) = Unit
}
