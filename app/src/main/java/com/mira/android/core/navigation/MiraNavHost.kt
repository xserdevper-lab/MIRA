package com.mira.android.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mira.android.AppContainer
import com.mira.android.core.design.MiraTheme
import com.mira.android.domain.model.NoteDraft
import com.mira.android.feature.notes.NoteEditorScreen
import com.mira.android.feature.notes.NoteListRoute
import kotlinx.coroutines.launch

@Composable
fun MiraApp(container: AppContainer) {
    MiraTheme {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = MiraDestination.Chat.route,
        ) {
            composable(MiraDestination.Chat.route) {
                ChatShell(container, onNotes = { navController.navigate(MiraDestination.Notes.route) })
            }
            composable(MiraDestination.Notes.route) {
                NoteListRoute(container, { navController.popBackStack() }, { navController.navigate(MiraDestination.NoteEditor.route) }, { navController.navigate(MiraDestination.NoteEditor.route) })
            }
            composable(MiraDestination.NoteEditor.route) {
                val scope = rememberCoroutineScope()
                NoteEditorScreen(onBack = { navController.popBackStack() }, onSave = { title, content ->
                    scope.launch { container.noteRepository.create(NoteDraft(content, title)); navController.popBackStack() }
                })
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ChatShell(container: AppContainer, onNotes: () -> Unit) {
    var message by remember { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = "MIRA", fontWeight = FontWeight.SemiBold) }, navigationIcon = { TextButton(onClick = onNotes) { Text("☰") } })
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Bottom,
        ) {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "ข้อความ" },
                placeholder = { Text("ถาม หรือบอกให้ MIRA จำ...") },
            )
        }
    }
    @Suppress("UNUSED_VARIABLE")
    val appContext = container.applicationContext
}

