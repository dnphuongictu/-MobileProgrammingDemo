package vn.ictu.mobile

import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.clearText
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Chapter2ProfileFormTest {
    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun validProfile_clickSave_showsSavedMessage() {
        onView(withId(R.id.fullNameInput))
            .perform(clearText(), typeText("Nguyen An"))
        onView(withId(R.id.studentIdInput))
            .perform(clearText(), typeText("DTC225101234"))
        closeSoftKeyboard()

        onView(withId(R.id.saveButton)).perform(click())

        onView(withId(R.id.statusText)).check(
            matches(withText("Đã lưu hồ sơ: DTC225101234 - Nguyen An"))
        )
    }

    @Test
    fun missingStudentId_clickSave_showsMissingMessage() {
        onView(withId(R.id.studentIdInput)).perform(clearText())
        closeSoftKeyboard()

        onView(withId(R.id.saveButton)).perform(click())

        onView(withId(R.id.statusText)).check(
            matches(withText("Cần nhập đủ họ tên và mã sinh viên."))
        )
    }
}
