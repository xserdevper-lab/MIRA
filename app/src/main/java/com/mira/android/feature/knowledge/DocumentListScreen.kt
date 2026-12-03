package com.mira.android.feature.knowledge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mira.android.domain.model.KnowledgeDocument
@OptIn(ExperimentalMaterial3Api::class) @Composable fun DocumentListScreen(documents:List<KnowledgeDocument>,onBack:()->Unit,onDelete:(Long)->Unit){var pending by remember{mutableStateOf<KnowledgeDocument?>(null)};Scaffold(topBar={TopAppBar(title={Text("ไฟล์ PDF ที่เพิ่มไว้")},navigationIcon={TextButton(onClick=onBack){Text("‹ กลับ")}})}){pad->if(documents.isEmpty())Box(Modifier.fillMaxSize().padding(pad).padding(24.dp)){Text("ยังไม่มีไฟล์ PDF") } else LazyColumn(Modifier.fillMaxSize().padding(pad),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){items(documents,key={it.id}){d->Card(Modifier.fillMaxWidth()){Row(Modifier.padding(16.dp).fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Column(Modifier.weight(1f)){Text(d.displayName);Text("เก็บข้อความไว้ในเครื่อง",style=MaterialTheme.typography.bodySmall)};TextButton(onClick={pending=d}){Text("ลบ")}}}}}};pending?.let{d->AlertDialog(onDismissRequest={pending=null},title={Text("ลบ ${d.displayName}?")},text={Text("ข้อความที่ค้นหาได้จากไฟล์นี้จะถูกลบด้วย")},dismissButton={TextButton(onClick={pending=null}){Text("ยกเลิก")}},confirmButton={Button(onClick={onDelete(d.id);pending=null}){Text("ลบไฟล์")}})}}
