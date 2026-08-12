package vn.ictu.mobile.chapter5

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import vn.ictu.mobile.ui.theme.MobileProgrammingDemoTheme

class Chapter5StateScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun missingName_thenEnterName_enablesSaveButton() {
        showStateScreen(initialName = "")
        composeRule.onNodeWithText("Lưu hồ sơ").assertIsNotEnabled()

        composeRule.onNodeWithTag("chapter5FullNameInput")
            .performTextInput("Nguyen An")

        composeRule.onNodeWithText("Lưu hồ sơ").assertIsEnabled()
    }

    @Test
    fun selectModeAndUpdates_thenSave_updatesStatusAndSummary() {
        showStateScreen()
        composeRule.onNodeWithText("Trực tuyến").performClick()
        composeRule.onNodeWithTag("receiveUpdatesCheckbox").performClick()

        composeRule.onNodeWithText("Lưu hồ sơ")
            .performScrollTo()
            .performClick()

        composeRule
            .onNodeWithText(
                "Đã lưu lần 1: DTC225101234 - Đoàn Ngọc Phương. " +
                    "Hình thức: Trực tuyến, có nhận thông báo."
            )
            .performScrollTo()
            .assertIsDisplayed()
        composeRule
            .onNodeWithText("mode=Trực tuyến; updates=on; saves=1")
            .performScrollTo()
            .assertIsDisplayed()
    }

    private fun showStateScreen(initialName: String = "Đoàn Ngọc Phương") {
        composeRule.setContent {
            MobileProgrammingDemoTheme {
                ProfileStateScreen(
                    initialName = initialName,
                    initialStudentId = "DTC225101234"
                )
            }
        }
    }
}
