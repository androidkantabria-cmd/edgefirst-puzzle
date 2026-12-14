package com.example.puzzle.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CompliancePolicyTest {
    @Test
    fun birthYearValidationAcceptsReasonableRangeAndRejectsInvalidYears() {
        assertFalse(AgeCompliancePolicy.isValidBirthYear(null))
        assertFalse(AgeCompliancePolicy.isValidBirthYear(1919))
        assertFalse(AgeCompliancePolicy.isValidBirthYear(2027))
        assertTrue(AgeCompliancePolicy.isValidBirthYear(1920))
        assertTrue(AgeCompliancePolicy.isValidBirthYear(2026))
        assertTrue(AgeCompliancePolicy.isValidBirthYear(1992))
    }

    @Test
    fun minorOrUnknownFailsClosedBelowSixteen() {
        assertTrue(AgeCompliancePolicy.isMinorOrUnknown(null))
        assertTrue(AgeCompliancePolicy.isMinorOrUnknown(2027))
        assertTrue(AgeCompliancePolicy.isMinorOrUnknown(2020))
        assertTrue(AgeCompliancePolicy.isMinorOrUnknown(2011)) // 15 in 2026
        assertFalse(AgeCompliancePolicy.isMinorOrUnknown(2010)) // 16 in 2026
        assertFalse(AgeCompliancePolicy.isMinorOrUnknown(1990))
    }

    @Test
    fun parentalChallengeGeneratesWrittenQuestionsAndVerifiesProduct() {
        val c0 = AgeCompliancePolicy.generateParentalChallenge(0)
        val c1 = AgeCompliancePolicy.generateParentalChallenge(1)
        assertEquals(c0.left * c0.right, c0.expectedAnswer)
        assertTrue(c0.questionEs.contains("por"))
        assertTrue(c0.questionEn.contains("times"))
        assertFalse(c0.questionEs.any { it.isDigit() })
        assertFalse(c0.questionEn.any { it.isDigit() })
        assertTrue(c1.expectedAnswer > 0)

        assertTrue(AgeCompliancePolicy.verifyParentalAnswer(c0, " ${c0.expectedAnswer} "))
        assertFalse(AgeCompliancePolicy.verifyParentalAnswer(c0, "${c0.expectedAnswer + 1}"))
        assertFalse(AgeCompliancePolicy.verifyParentalAnswer(c0, "abc"))
    }
}
