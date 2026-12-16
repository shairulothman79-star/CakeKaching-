package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("CakeKaching!", appName)
  }

  @Test
  fun `pelan simpanan shortcut navigates to simpanan screen`() {
    composeTestRule.onNodeWithTag("skip_login_top_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("onboarding_shortcut_1").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("onboarding_shortcut_1").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 10_000) {
      composeTestRule.onAllNodesWithTag("add_goal_btn").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("add_goal_btn").assertIsDisplayed()
    composeTestRule.onNodeWithText("Jumlah Simpanan Semasa").assertIsDisplayed()
  }

  @Test
  fun `akaun saya button replaces mula sekarang and navigates to akaun screen`() {
    composeTestRule.onNodeWithTag("skip_login_top_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("go_to_account_button").fetchSemanticsNodes().isNotEmpty()
    }
    assertEquals(
      0,
      composeTestRule.onAllNodesWithTag("onboarding_cta_start").fetchSemanticsNodes().size
    )
    composeTestRule.onNodeWithText("Akaun Saya").assertIsDisplayed()
    composeTestRule.onNodeWithTag("go_to_account_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 10_000) {
      composeTestRule.onAllNodesWithTag("gross_salary_input").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithText("Akaun & Auto-Sync").assertIsDisplayed()
  }
}

