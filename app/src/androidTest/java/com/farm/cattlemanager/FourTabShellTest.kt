package com.farm.cattlemanager

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class FourTabShellTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun renders_exactly_four_required_tabs() {
        listOf("TODAY", "HERD", "CALENDAR", "FEED").forEach { destination ->
            composeRule.onAllNodes(hasTestTag("nav_$destination")).assertCountEquals(1)
        }
        composeRule.onAllNodesWithText("Settings").assertCountEquals(0)
    }

    @Test
    fun selecting_herd_updates_screen_and_selected_tab() {
        composeRule.onNode(hasTestTag("nav_HERD")).performClick()

        composeRule.onNodeWithText("Herd screen").assertIsDisplayed()
        composeRule.onNode(hasTestTag("nav_HERD")).assertIsSelected()
    }
}
