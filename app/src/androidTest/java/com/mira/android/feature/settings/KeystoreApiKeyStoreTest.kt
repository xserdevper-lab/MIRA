package com.mira.android.feature.settings
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
class KeystoreApiKeyStoreTest{@Test fun encrypts_reads_and_clears()=runTest{val store=KeystoreApiKeyStore(ApplicationProvider.getApplicationContext());store.save("test-secret".toCharArray());assertArrayEquals("test-secret".toCharArray(),store.read());store.clear();assertNull(store.read())}}
