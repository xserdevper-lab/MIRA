package com.mira.android.core.navigation

sealed interface MiraDestination {
    val route: String

    data object Chat : MiraDestination {
        override val route: String = "chat"
    }
    data object Notes : MiraDestination { override val route: String = "notes" }
    data object NoteEditor : MiraDestination { override val route: String = "note-editor/{noteId}"; fun createRoute(id:Long)="note-editor/$id" }
    data object Knowledge : MiraDestination { override val route: String = "knowledge" }
    data object PdfImport : MiraDestination { override val route: String = "pdf-import" }
    data object Documents : MiraDestination { override val route: String = "documents" }
    data object Backup : MiraDestination { override val route: String = "backup" }
    data object Settings : MiraDestination { override val route: String = "settings" }
    data object KnowledgeEntry : MiraDestination { override val route: String = "knowledge-entry" }
}

