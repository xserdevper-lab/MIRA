package com.mira.android.core.navigation

sealed interface MiraDestination {
    val route: String

    data object Chat : MiraDestination {
        override val route: String = "chat"
    }
    data object Notes : MiraDestination { override val route: String = "notes" }
    data object NoteEditor : MiraDestination { override val route: String = "note-editor" }
}

