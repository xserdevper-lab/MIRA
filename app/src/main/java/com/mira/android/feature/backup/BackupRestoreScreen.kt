package com.mira.android.feature.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mira.android.AppContainer

@Composable
fun BackupRestoreRoute(container: AppContainer, onBack: () -> Unit) {
    val vm = remember { BackupViewModel(container.backupRepository, container.applicationContext.contentResolver) }
    val state by vm.state.collectAsState()
    val create = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { it?.let(vm::export) }
    var chosen by remember { mutableStateOf<android.net.Uri?>(null) }
    var confirmReplace by remember { mutableStateOf(false) }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> chosen = uri; uri?.let(vm::preview) }
    BackupRestoreScreen(state, onBack, { create.launch("MIRA-backup.json") }, { open.launch(arrayOf("application/json", "application/octet-stream")) })
    val uri = chosen
    val preview = state.preview
    if (uri != null && preview != null) {
        AlertDialog(
            onDismissRequest = { chosen = null }, title = { Text("ตรวจไฟล์สำรอง") },
            text = { Text("PDF ${preview.documents} ไฟล์ • ${preview.chunks} ส่วนข้อความ • โน้ต ${preview.notes} • แชต ${preview.messages}\n\nรวมข้อมูลจะเก็บข้อมูลเดิมไว้") },
            dismissButton = { TextButton(onClick = { vm.restore(uri, RestoreMode.MERGE); chosen = null }) { Text("รวมข้อมูล") } },
            confirmButton = { Button(onClick = { confirmReplace = true }) { Text("แทนที่ทั้งหมด") } },
        )
    }
    if (confirmReplace) {
        AlertDialog(
            onDismissRequest = { confirmReplace = false }, title = { Text("ยืนยันแทนที่ทั้งหมด") },
            text = { Text("ข้อมูลเดิมใน MIRA จะถูกลบและแทนด้วยไฟล์สำรอง") },
            dismissButton = { TextButton(onClick = { confirmReplace = false }) { Text("ยกเลิก") } },
            confirmButton = { Button(onClick = { chosen?.let { vm.restore(it, RestoreMode.REPLACE) }; chosen = null; confirmReplace = false }) { Text("ยืนยันลบและกู้คืน") } },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreScreen(state: BackupUiState, onBack: () -> Unit, onExport: () -> Unit, onRestore: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("สำรองและกู้คืน") }, navigationIcon = { TextButton(onClick = onBack) { Text("‹ กลับ") } }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("ไฟล์สำรองประกอบด้วย PDF ที่แปลงเป็นข้อความ โน้ต ข้อมูลที่เพิ่มเอง และประวัติแชต")
            Text("API key จะไม่ถูกใส่ในไฟล์สำรอง", color = MaterialTheme.colorScheme.primary)
            Button(onClick = onExport, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("สร้างไฟล์สำรอง") }
            OutlinedButton(onClick = onRestore, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("เลือกไฟล์เพื่อกู้คืน") }
            if (state.message.isNotBlank()) Text(state.message)
        }
    }
}
