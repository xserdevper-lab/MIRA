package com.mira.android.feature.pdf
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable fun PdfImportScreen(state:PdfImportState,onChoose:()->Unit,onConfirm:()->Unit,onCancel:()->Unit){Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text("เพิ่ม PDF",style=MaterialTheme.typography.headlineMedium);state.draft?.let{Text(it.displayName);Text("พบ ${it.chunks.size} ส่วนข้อความ");it.warnings.forEach{w->Text("คำเตือน: $w")}};state.error?.let{Text(it,color=MaterialTheme.colorScheme.error)};Button(onClick=onChoose){Text("เลือกไฟล์ PDF")};Button(onClick=onConfirm,enabled=state.draft?.chunks?.isNotEmpty()==true){Text("นำเข้า")};TextButton(onClick=onCancel){Text("ยกเลิก")}}}
