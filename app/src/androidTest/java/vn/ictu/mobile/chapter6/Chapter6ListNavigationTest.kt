package vn.ictu.mobile.chapter6

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import vn.ictu.mobile.ui.theme.MobileProgrammingDemoTheme

class Chapter6ListNavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun selectOnlineFilter_updatesCountAndItems() {
        showChapter6App()
        composeRule.onNodeWithText("Hồ sơ theo dõi (5)").assertIsDisplayed()

        composeRule.onNodeWithTag("filter-Online").performClick()

        composeRule.onNodeWithText("Hồ sơ theo dõi (2)").assertIsDisplayed()
        composeRule.onNodeWithText("Nguyễn Thị Dung").assertIsDisplayed()
        composeRule.onNodeWithText("Trần Minh Đức").assertIsDisplayed()
    }

    @Test
    fun openProfile_thenBack_returnsToList() {
        showChapter6App()

        composeRule.onNodeWithText("Đoàn Ngọc Phương").performClick()

        composeRule
            .onNodeWithText("DTC225101234 - Đoàn Ngọc Phương")
            .assertIsDisplayed()
        composeRule.onNodeWithText("← Quay lại danh sách").performClick()
        composeRule.onNodeWithText("Hồ sơ theo dõi (5)").assertIsDisplayed()
    }

    private fun showChapter6App() {
        composeRule.setContent {
            MobileProgrammingDemoTheme { Chapter6App() }
        }
    }
}
