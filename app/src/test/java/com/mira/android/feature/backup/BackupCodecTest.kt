package com.mira.android.feature.backup
import org.junit.Assert.*
import org.junit.Test
class BackupCodecTest{@Test fun round_trip_is_versioned_and_has_no_credentials(){val source=BackupEnvelope(version=1,exportedAt=1,payload=BackupPayload(notes=listOf(BackupNote(1,"ประชุม","บ่าย",false,1,1))),checksum="");val encoded=BackupCodec.encode(source);val decoded=BackupCodec.decode(encoded.byteInputStream());assertEquals(1,decoded.version);assertEquals("ประชุม",decoded.payload.notes.single().title);assertFalse(encoded.contains("api"+"_key",true));assertFalse(encoded.contains("ciphertext",true))}}
