package com.mira.android.feature.knowledge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable fun KnowledgeEntryEditorScreen(onSave:(KnowledgeEntryEditorState)->Unit){var s by remember{mutableStateOf(KnowledgeEntryEditorState())};Column(Modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("เพิ่มข้อมูลด้วยตนเอง",style=MaterialTheme.typography.headlineSmall);listOf("หมวดหมู่" to s.category,"รหัส" to s.code,"ความหมาย" to s.meaning,"โปรแกรม/ระบบ" to s.program,"ตาราง" to s.table,"ตำแหน่ง" to s.location,"หมายเหตุ" to s.notes).forEachIndexed{i,(label,value)->OutlinedTextField(value,{v->s=when(i){0->s.copy(category=v);1->s.copy(code=v);2->s.copy(meaning=v);3->s.copy(program=v);4->s.copy(table=v);5->s.copy(location=v);else->s.copy(notes=v)}},Modifier.fillMaxWidth(),label={Text(label)})};Button(onClick={onSave(s)},enabled=s.code.isNotBlank()||s.meaning.isNotBlank()){Text("บันทึก")}}}
