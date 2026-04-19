package Ecommerce1.Ecommerce1.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ValidationUtil.
 */
class ValidationUtilTest {

    // ── safe() ──
    @Test void safe_null()           { assertEquals("", ValidationUtil.safe(null)); }
    @Test void safe_trims()          { assertEquals("hello", ValidationUtil.safe("  hello  ")); }
    @Test void safe_noChange()       { assertEquals("hello", ValidationUtil.safe("hello")); }
    @Test void safe_emptyString()    { assertEquals("", ValidationUtil.safe("")); }

    // ── parseNonNegative() ──
    @Test void parseNonNeg_valid()   { assertEquals(10,  ValidationUtil.parseNonNegative("10")); }
    @Test void parseNonNeg_zero()    { assertEquals(0,   ValidationUtil.parseNonNegative("0")); }
    @Test void parseNonNeg_neg()     { assertEquals(-1,  ValidationUtil.parseNonNegative("-5")); }
    @Test void parseNonNeg_text()    { assertEquals(-1,  ValidationUtil.parseNonNegative("abc")); }
    @Test void parseNonNeg_empty()   { assertEquals(-1,  ValidationUtil.parseNonNegative("")); }
    @Test void parseNonNeg_spaces()  { assertEquals(5,   ValidationUtil.parseNonNegative(" 5 ")); }

    // ── parsePositive() ──
    @Test void parsePos_valid()      { assertEquals(5,  ValidationUtil.parsePositive("5")); }
    @Test void parsePos_zero()       { assertEquals(-1, ValidationUtil.parsePositive("0")); }
    @Test void parsePos_negative()   { assertEquals(-1, ValidationUtil.parsePositive("-1")); }
    @Test void parsePos_text()       { assertEquals(-1, ValidationUtil.parsePositive("xyz")); }

    // ── isValidStaffEmail() ──
    @Test void staffEmail_valid()    { assertTrue(ValidationUtil.isValidStaffEmail("john@raez.org.uk")); }
    @Test void staffEmail_gmail()    { assertFalse(ValidationUtil.isValidStaffEmail("john@gmail.com")); }
    @Test void staffEmail_null()     { assertFalse(ValidationUtil.isValidStaffEmail(null)); }
    @Test void staffEmail_case()     { assertTrue(ValidationUtil.isValidStaffEmail("JOHN@RAEZ.ORG.UK")); }
    @Test void staffEmail_empty()    { assertFalse(ValidationUtil.isValidStaffEmail("")); }

    // ── validateUserEmail() ──
    @Test void userEmail_gmail()     { assertTrue(ValidationUtil.validateUserEmail("user@gmail.com").isSuccess()); }
    @Test void userEmail_outlook()   { assertTrue(ValidationUtil.validateUserEmail("user@outlook.com").isSuccess()); }
    @Test void userEmail_hotmail()   { assertTrue(ValidationUtil.validateUserEmail("user@hotmail.com").isSuccess()); }
    @Test void userEmail_yahoo()     { assertTrue(ValidationUtil.validateUserEmail("user@yahoo.com").isSuccess()); }
    @Test void userEmail_icloud()    { assertTrue(ValidationUtil.validateUserEmail("user@icloud.com").isSuccess()); }

    @Test void userEmail_badDomain() {
        var r = ValidationUtil.validateUserEmail("user@randomdomain.com");
        assertFalse(r.isSuccess());
        assertTrue(r.getMessage().contains("Gmail"));
    }

    @Test void userEmail_dotStart() {
        var r = ValidationUtil.validateUserEmail(".user@gmail.com");
        assertFalse(r.isSuccess());
        assertTrue(r.getMessage().contains("period"));
    }

    @Test void userEmail_dotEnd() {
        var r = ValidationUtil.validateUserEmail("user.@gmail.com");
        assertFalse(r.isSuccess());
        assertTrue(r.getMessage().contains("period"));
    }

    @Test void userEmail_specialChars() {
        var r = ValidationUtil.validateUserEmail("us!er@gmail.com");
        assertFalse(r.isSuccess());
        assertTrue(r.getMessage().contains("letters"));
    }

    @Test void userEmail_noAt() {
        assertFalse(ValidationUtil.validateUserEmail("notanemail").isSuccess());
    }

    @Test void userEmail_null() {
        assertFalse(ValidationUtil.validateUserEmail(null).isSuccess());
    }
}