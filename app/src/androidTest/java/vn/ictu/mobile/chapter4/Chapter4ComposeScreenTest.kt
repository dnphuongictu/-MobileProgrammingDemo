package vn.ictu.mobile.chapter4

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import vn.ictu.mobile.ui.theme.MobileProgrammingDemoTheme

class Chapter4ComposeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun validProfile_clickSave_showsSavedMessage() {
        showProfileScreen()
        composeRule.onNodeWithTag("fullNameInput").performTextInput("Nguyen An")
        composeRule.onNodeWithTag("studentIdInput").performTextInput("DTC225101234")

        composeRule.onNodeWithText("Lưu hồ sơ").performClick()

        composeRule
            .onNodeWithText("Đã lưu hồ sơ: DTC225101234 - Nguyen An")
            .assertIsDisplayed()
    }

    @Test
    fun missingStudentId_clickSave_showsMissingMessage() {
        showProfileScreen(initialName = "Nguyen An")

        composeRule.onNodeWithText("Lưu hồ sơ").performClick()

        composeRule
            .onNodeWithText("Cần nhập mã sinh viên")
            .assertIsDisplayed()
    }

    private fun showProfileScreen(initialName: String = "") {
        composeRule.setContent {
            MobileProgrammingDemoTheme {
                StudentProfileComposeScreen(
                    initialName = initialName,
                    initialStudentId = "",
                    autoSave = false
                )
            }
        }
    }
}
