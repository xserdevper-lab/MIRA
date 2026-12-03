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
import androidx.compose.runtime.collectAsState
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
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.mira.android.AppContainer
import com.mira.android.core.design.MiraTheme
import com.mira.android.feature.notes.NoteEditorRoute
import com.mira.android.feature.notes.NoteListRoute
import com.mira.android.feature.chat.ChatScreen
import com.mira.android.feature.chat.ChatViewModel
import com.mira.android.feature.knowledge.KnowledgeDrawer
import com.mira.android.feature.knowledge.KnowledgeViewModel
import com.mira.android.feature.knowledge.DocumentListScreen
import com.mira.android.feature.knowledge.KnowledgeEntryEditorScreen
import com.mira.android.domain.model.KnowledgeEntry
import com.mira.android.feature.pdf.PdfImportRoute
import com.mira.android.feature.settings.SettingsScreen
import com.mira.android.feature.settings.SettingsViewModel
import com.mira.android.feature.backup.BackupRestoreRoute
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
                ChatShell(container, onNotes = { navController.navigate(MiraDestination.Knowledge.route) }, onSettings = { navController.navigate(MiraDestination.Settings.route) })
            }
            composable(MiraDestination.Knowledge.route) { KnowledgeDrawer({navController.popBackStack()},{navController.navigate(MiraDestination.PdfImport.route)},{navController.navigate(MiraDestination.NoteEditor.createRoute(0))},{navController.navigate(MiraDestination.KnowledgeEntry.route)},{navController.navigate(MiraDestination.Documents.route)},{navController.navigate(MiraDestination.Notes.route)},{navController.navigate(MiraDestination.Backup.route)}) }
            composable(MiraDestination.KnowledgeEntry.route) { val scope=rememberCoroutineScope();KnowledgeEntryEditorScreen{state->scope.launch{val normalized=listOf(state.code,state.meaning,state.program,state.table,state.location,state.notes).joinToString(" ").lowercase();container.knowledgeRepository.upsertEntry(KnowledgeEntry(title=state.code.ifBlank{state.meaning.take(48)},body=listOf(state.meaning,state.program,state.table,state.location,state.notes).filter{it.isNotBlank()}.joinToString("\n"),normalizedText=normalized,updatedAt=System.currentTimeMillis(),category=state.category,code=state.code,meaning=state.meaning,program=state.program,tableName=state.table,location=state.location,notes=state.notes));navController.popBackStack()}} }
            composable(MiraDestination.PdfImport.route) { PdfImportRoute(container) { navController.popBackStack() } }
            composable(MiraDestination.Documents.route) { val vm=remember{KnowledgeViewModel(container.knowledgeRepository)};val state by vm.state.collectAsState();DocumentListScreen(state.documents,{navController.popBackStack()},vm::delete) }
            composable(MiraDestination.Backup.route) { BackupRestoreRoute(container) { navController.popBackStack() } }
            composable(MiraDestination.Settings.route) { val vm=remember{SettingsViewModel(container.settingsRepository)};val state by vm.state.collectAsState();SettingsScreen(state,{navController.popBackStack()},vm::setAiEnabled,vm::saveKey) }
            composable(MiraDestination.Notes.route) {
                NoteListRoute(container, { navController.popBackStack() }, { navController.navigate(MiraDestination.NoteEditor.createRoute(0)) }, { navController.navigate(MiraDestination.NoteEditor.createRoute(it)) })
            }
            composable(MiraDestination.NoteEditor.route, arguments=listOf(navArgument("noteId"){type=NavType.LongType})) { entry -> NoteEditorRoute(container,entry.arguments?.getLong("noteId")?:0L){navController.popBackStack()} }
        }
    }
}

@Composable
private fun ChatShell(container: AppContainer, onNotes: () -> Unit, onSettings: () -> Unit) {
    val viewModel = remember { ChatViewModel(container.chatOrchestrator, container.chatHistoryRepository) }
    val state by viewModel.state.collectAsState()
    ChatScreen(state, viewModel::send, onNotes, onSettings, viewModel::confirmNote, viewModel::cancelNote)
}

