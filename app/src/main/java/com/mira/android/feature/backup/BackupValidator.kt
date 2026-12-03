package com.mira.android.feature.backup
object BackupValidator{fun validate(p:BackupPayload){
 if(p.documents.size+p.chunks.size+p.entries.size+p.notes.size+p.chat.size>100_000)throw InvalidBackup("ไฟล์สำรองใหญ่เกินไป")
 fun unique(name:String,ids:List<Long>){if(ids.any{it<=0}||ids.size!=ids.toSet().size)throw InvalidBackup("$name มีรหัสซ้ำหรือไม่ถูกต้อง")}
 unique("documents",p.documents.map{it.id});unique("chunks",p.chunks.map{it.id});unique("entries",p.entries.map{it.id});unique("notes",p.notes.map{it.id});unique("chat",p.chat.map{it.id})
 val documentIds=p.documents.map{it.id}.toSet();if(p.chunks.any{it.documentId !in documentIds})throw InvalidBackup("chunk อ้างอิงเอกสารที่ไม่มี")
 if(p.chat.any{it.role!="USER"&&it.role!="ASSISTANT"})throw InvalidBackup("ชนิดข้อความไม่ถูกต้อง")
 if(p.documents.any{it.displayName.isBlank()||it.fingerprint.isBlank()}||p.chunks.any{it.displayText.length>200_000}||p.notes.any{it.body.length>200_000})throw InvalidBackup("ข้อมูลในไฟล์สำรองไม่ถูกต้อง")
}}
