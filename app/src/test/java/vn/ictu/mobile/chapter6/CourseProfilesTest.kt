package vn.ictu.mobile.chapter6

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Test

class CourseProfilesTest {
    @Test
    fun textbookFixtures_haveExpectedModesAndUniqueIds() {
        assertEquals(5, chapter6Profiles.size)
        assertEquals(2, chapter6Profiles.count { it.mode == StudyFilter.Online })
        assertEquals(2, chapter6Profiles.count { it.mode == StudyFilter.OnCampus })
        assertEquals(1, chapter6Profiles.count { it.mode == StudyFilter.SelfStudy })
        assertNotNull(chapter6Profiles.find { it.id == "DTC225101234" })
        assertEquals(chapter6Profiles.size, chapter6Profiles.map { it.id }.distinct().size)
    }

    @Test
    fun filterProfiles_online_returnsOnlyTwoOnlineProfiles() {
        val actual = filterProfiles(chapter6Profiles, StudyFilter.Online)

        assertEquals(
            listOf("DTC225101111", "DTC225101222"),
            actual.map { it.id }
        )
    }

    @Test
    fun filterProfiles_all_returnsOriginalList() {
        val actual = filterProfiles(chapter6Profiles, StudyFilter.All)

        assertSame(chapter6Profiles, actual)
    }

    @Test
    fun fromValue_acceptsNameLabelAndFallsBackToAll() {
        assertEquals(StudyFilter.Online, StudyFilter.fromValue("Online"))
        assertEquals(StudyFilter.Online, StudyFilter.fromValue("Trực tuyến"))
        assertEquals(StudyFilter.All, StudyFilter.fromValue("unknown"))
    }
}
