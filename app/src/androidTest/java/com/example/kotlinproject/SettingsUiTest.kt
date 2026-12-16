package com.example.kotlinproject

import android.Manifest
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.rule.GrantPermissionRule
import org.junit.Rule
import org.junit.Test

class SettingsUiTest {

    @get:Rule(order = 0)
    val permission: GrantPermissionRule = GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomBar_opensSettingsScreen() {
        composeRule.onNodeWithText("Settings").performClick()
        composeRule.onNodeWithText("Rest-day reminder").assertIsDisplayed()
        composeRule.onNodeWithText("Photo clean-up").assertIsDisplayed()
    }

    @Test
    fun reminderSwitch_enablesAndDisablesTestButton() {
        composeRule.onNodeWithText("Settings").performClick()
        val switch = composeRule.onNode(isToggleable())

        // Start from OFF, whatever state you left it in
        if (switch.fetchSemanticsNode().config.getOrNull(SemanticsProperties.ToggleableState) == ToggleableState.On) {
            switch.performClick()
        }
        switch.assertIsOff()
        composeRule.onNodeWithText("Send test notification now").assertIsNotEnabled()

        switch.performClick()
        switch.assertIsOn()
        composeRule.onNodeWithText("Send test notification now").assertIsEnabled()

        switch.performClick()
        switch.assertIsOff()
    }
}