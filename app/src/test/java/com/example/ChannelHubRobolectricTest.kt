package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ChannelHubRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `orange cash qr displays without phone numbers and shoutout works`() {
        composeTestRule.onNodeWithTag("nav_tab_support").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("support_tier_100_egp").performClick()
        composeTestRule.onNodeWithTag("orange_cash_qr_box").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("orange_cash_qr_image_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("orange_cash_qr_image", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Orange Cash").performScrollTo().assertIsDisplayed()

        // Ensure no placeholder mobile number is displayed anywhere
        composeTestRule.onNodeWithText("0100 123 4567").assertDoesNotExist()
        composeTestRule.onNodeWithTag("copy_wallet_number_button").assertDoesNotExist()

        composeTestRule.onNodeWithTag("supporter_name_input").performScrollTo().performTextInput("KarimGG")
        composeTestRule.onNodeWithTag("supporter_message_input").performScrollTo().performTextInput("Love the 4K PC build!")
        composeTestRule.onNodeWithTag("send_shoutout_button").performScrollTo().performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("1 shoutouts").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("KarimGG").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Love the 4K PC build!").performScrollTo().assertIsDisplayed()
        assertTrue(composeTestRule.onAllNodesWithText("100 EGP").fetchSemanticsNodes().size >= 2)
    }

    @Test
    fun `videos filter switches between youtube and tiktok`() {
        composeTestRule.onNodeWithTag("nav_tab_videos").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("video_filter_tiktok").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("video_card_tt_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("video_card_yt_1").assertDoesNotExist()
    }
}
