package com.example.readvox.data

import com.example.readvox.model.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class InputValidatorTest {

    @Test
    fun validateEmailAcceptsValidAndRejectsInvalid() {
        assertNull(InputValidator.validateEmail("user@example.com"))
        assertNull(InputValidator.validateEmail("  first.last+tag@domain.co.in  "))
        assertNotNull(InputValidator.validateEmail(""))
        assertNotNull(InputValidator.validateEmail("not-an-email"))
        assertNotNull(InputValidator.validateEmail("user@domain"))
    }

    @Test
    fun validatePasswordEnforcesMinimumLength() {
        assertNull(InputValidator.validatePassword("123456"))
        assertNotNull(InputValidator.validatePassword(""))
        assertNotNull(InputValidator.validatePassword("12345"))
    }

    @Test
    fun validateDisplayNameAndScanTitleEnforceBounds() {
        assertNull(InputValidator.validateDisplayName("Adiba"))
        assertNotNull(InputValidator.validateDisplayName("   "))
        assertNotNull(InputValidator.validateDisplayName("a".repeat(81)))

        assertNull(InputValidator.validateScanTitle("Chapter 1 Notes"))
        assertNotNull(InputValidator.validateScanTitle(""))
        assertNotNull(InputValidator.validateScanTitle("t".repeat(201)))
    }

    @Test
    fun preferencesClampedEnforcesValidFirestoreRanges() {
        val clamped = UserPreferences(
            appLanguageTag = "   ",
            speechLanguageTag = "",
            speechSpeed = 9.0f,
            speechPitch = 0.1f,
            fontSizeSp = 40
        ).clamped()

        assertEquals("en", clamped.appLanguageTag)
        assertEquals("en-US", clamped.speechLanguageTag)
        assertEquals(UserPreferences.MAX_SPEED, clamped.speechSpeed, 0.0001f)
        assertEquals(UserPreferences.MIN_PITCH, clamped.speechPitch, 0.0001f)
        assertEquals(UserPreferences.MAX_FONT_SIZE_SP, clamped.fontSizeSp)
    }
}
