package com.mira.android.feature.knowledge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
@OptIn(ExperimentalMaterial3Api::class) @Composable fun KnowledgeDrawer(onBack:()->Unit,onAddPdf:()->Unit,onAddNote:()->Unit,onAddEntry:()->Unit={},onDocuments:()->Unit,onNotes:()->Unit,onBackup:()->Unit){Scaffold(topBar={TopAppBar(title={Text("องค์ความรู้")},navigationIcon={TextButton(onClick=onBack){Text("‹ กลับ")}})}){pad->Column(Modifier.fillMaxSize().padding(pad).padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){MenuButton("＋  เพิ่มไฟล์ PDF",onAddPdf);MenuButton("✎  เพิ่มโน้ต",onAddNote);MenuButton("⌘  เพิ่มข้อมูลด้วยตนเอง",onAddEntry);MenuButton("▤  ไฟล์ PDF ที่เพิ่มไว้",onDocuments);MenuButton("▣  โน้ตที่บันทึกไว้",onNotes);MenuButton("↕  สำรองและกู้คืน",onBackup)}}}
@Composable private fun MenuButton(text:String,onClick:()->Unit){OutlinedButton(onClick,Modifier.fillMaxWidth().height(58.dp).semantics{contentDescription=text}){Text(text,Modifier.fillMaxWidth())}}
