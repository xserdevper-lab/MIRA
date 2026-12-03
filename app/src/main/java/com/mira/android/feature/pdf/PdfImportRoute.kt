package com.mira.android.feature.pdf

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.mira.android.AppContainer
import com.mira.android.domain.model.*
import kotlinx.coroutines.launch

@Composable
fun PdfImportRoute(container: AppContainer, onDone: () -> Unit) {
    val coordinator = remember { PdfImportCoordinator(container.applicationContext.contentResolver, PdfBoxTextExtractor()) }
    val vm = remember { PdfImportViewModel(coordinator) }
    val state by vm.state.collectAsState()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { it?.let(vm::prepare) }
    val scope = rememberCoroutineScope()
    var duplicate by remember { mutableStateOf(false) }
    fun commit(policy: DuplicatePolicy) {
        state.draft?.let { draft -> scope.launch {
            val domain = com.mira.android.domain.model.PdfImportDraft(draft.displayName, draft.fingerprint, draft.chunks.map { KnowledgeChunk(ordinal=it.ordinal, heading=it.heading, displayText=it.displayText, normalizedText=it.normalizedText, pageNumber=it.pageNumber) }, draft.importedAt)
            container.knowledgeRepository.commitImport(domain, policy); onDone()
        } }
    }
    PdfImportScreen(state, { launcher.launch(arrayOf("application/pdf")) }, {
        state.draft?.let { draft -> scope.launch {
            duplicate = container.knowledgeRepository.findDocumentByFingerprint(draft.fingerprint) != null
            if (!duplicate) commit(DuplicatePolicy.CANCEL)
        } }
    }, onDone)
    if (duplicate) AlertDialog(
        onDismissRequest = { duplicate = false }, title = { Text("พบ PDF นี้แล้ว") },
        text = { Text("เลือกว่าจะยกเลิก แทนที่ไฟล์เดิม หรือเก็บทั้งสองไฟล์") },
        dismissButton = { TextButton(onClick = { duplicate = false }) { Text("ยกเลิก") } },
        confirmButton = { Row { TextButton(onClick = { duplicate = false; commit(DuplicatePolicy.KEEP_BOTH) }) { Text("เก็บทั้งสอง") }; Button(onClick = { duplicate = false; commit(DuplicatePolicy.REPLACE_EXISTING) }) { Text("แทนที่") } } },
    )
}
