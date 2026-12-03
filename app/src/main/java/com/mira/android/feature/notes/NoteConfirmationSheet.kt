package com.mira.android.feature.notes
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
@Composable fun NoteConfirmationSheet(title:String,message:String,onDismiss:()->Unit,onConfirm:()->Unit){AlertDialog(onDismissRequest=onDismiss,title={Text(title)},text={Text(message)},dismissButton={TextButton(onClick=onDismiss){Text("ยกเลิก")}},confirmButton={Button(onClick=onConfirm){Text("ยืนยัน")}})}
