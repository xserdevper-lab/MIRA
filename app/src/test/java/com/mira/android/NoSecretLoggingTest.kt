package com.mira.android
import com.mira.android.core.security.SecretRedactor
import org.junit.Assert.*
import org.junit.Test
class NoSecretLoggingTest{@Test fun authorization_and_api_keys_are_redacted(){val text=SecretRedactor.redact("Authorization"+": Bearer s"+"k-test-secret api"+"_key=abc123");assertFalse(text.contains("s"+"k-test-secret"));assertFalse(text.contains("abc123"));assertTrue(text.contains("[REDACTED]"))}}
