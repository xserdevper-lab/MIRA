package com.mira.android.core.design

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class MiraTokensTest {
    @Test
    fun accent_is_ff0034() {
        assertEquals(Color(0xFFFF0034), MiraTokens.Accent)
    }
}

