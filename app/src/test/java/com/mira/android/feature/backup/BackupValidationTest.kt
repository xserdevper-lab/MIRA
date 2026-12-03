package com.mira.android.feature.backup
import org.junit.Assert.assertThrows
import org.junit.Test
class BackupValidationTest{@Test fun rejects_invalid_role_before_restore(){val p=BackupPayload(chat=listOf(BackupChat(1,"INVALID","text",1)));assertThrows(InvalidBackup::class.java){BackupValidator.validate(p)}}}
