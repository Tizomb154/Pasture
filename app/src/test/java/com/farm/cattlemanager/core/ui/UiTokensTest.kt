package com.farm.cattlemanager.core.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class UiTokensTest {
    @Test
    fun minTouchTarget_matches_field_contract() {
        assertEquals(52.dp, UiTokens.MinTouchTarget)
    }
}
