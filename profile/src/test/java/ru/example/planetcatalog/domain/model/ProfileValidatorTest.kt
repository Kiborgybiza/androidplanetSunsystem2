package ru.example.planetcatalog.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileValidatorTest {
    @Test
    fun `accepts http and https documents`() {
        assertTrue(ProfileValidator.isValidResumeUrl("https://example.com/resume.pdf"))
        assertTrue(ProfileValidator.isValidResumeUrl("http://example.com/portfolio"))
    }

    @Test
    fun `validates strict twenty four hour class time`() {
        assertTrue(ProfileValidator.isValidClassTime("00:00"))
        assertTrue(ProfileValidator.isValidClassTime("09:30"))
        assertTrue(ProfileValidator.isValidClassTime("23:59"))

        assertFalse(ProfileValidator.isValidClassTime(""))
        assertFalse(ProfileValidator.isValidClassTime("9:30"))
        assertFalse(ProfileValidator.isValidClassTime("24:00"))
        assertFalse(ProfileValidator.isValidClassTime("12:60"))
        assertFalse(ProfileValidator.isValidClassTime("abc"))
    }

    @Test
    fun `rejects empty local and malformed links`() {
        assertFalse(ProfileValidator.isValidResumeUrl(""))
        assertFalse(ProfileValidator.isValidResumeUrl("file:///sdcard/resume.pdf"))
        assertFalse(ProfileValidator.isValidResumeUrl("not a url"))
        assertFalse(ProfileValidator.isValidResumeUrl("https:///resume.pdf"))
    }
}
