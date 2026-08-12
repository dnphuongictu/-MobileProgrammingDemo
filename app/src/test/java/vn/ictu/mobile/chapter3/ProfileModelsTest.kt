package vn.ictu.mobile.chapter3

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileModelsTest {
    @Test
    fun validInput_returnsNormalizedProfile() {
        val result = validateProfile("  Đoàn Ngọc Phương  ", "dtc225101234")

        assertTrue(result is ProfileValidationResult.Valid)
        val profile = (result as ProfileValidationResult.Valid).profile
        assertEquals("Đoàn Ngọc Phương", profile.fullName)
        assertEquals("DTC225101234", profile.normalizedId)
    }

    @Test
    fun missingAndInvalidInput_returnsDistinctStates() {
        assertEquals(ProfileValidationResult.MissingName, validateProfile(" ", "DTC225101234"))
        assertEquals(ProfileValidationResult.MissingStudentId, validateProfile("Phương", null))
        assertTrue(validateProfile("Phương", "DTC123") is ProfileValidationResult.InvalidStudentId)
    }

    @Test
    fun displayLines_filtersSortsAndMapsProfiles() {
        val profiles = listOf(
            StudentProfile("Bình", "DTC225101235"),
            StudentProfile("An", "dtc225101234"),
            StudentProfile("Lan", "ABC225101236")
        )

        val actual = profiles.displayLines("dtc")

        assertEquals(
            listOf("DTC225101234 - An", "DTC225101235 - Bình"),
            actual
        )
    }

    @Test
    fun updateCreditCount_returnsNewListAndKeepsOriginal() {
        val original = listOf(StudentProfile("An", "DTC225101234", creditCount = 3))

        val updated = updateCreditCount(original, "dtc225101234", 12)

        assertNotSame(original, updated)
        assertEquals(3, original.single().creditCount)
        assertEquals(12, updated.single().creditCount)
    }
}
