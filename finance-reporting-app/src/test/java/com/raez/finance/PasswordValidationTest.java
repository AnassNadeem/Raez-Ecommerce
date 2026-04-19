package com.raez.finance;

import com.raez.finance.util.ValidationUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Password validation Tests")
class PasswordValidationTest {

    @Test
    @DisplayName("Password shorter than eight characters is rejected")
    void testBelowMinLength() {
        assertNotNull(ValidationUtils.validateNewPassword("Ab1!"));
    }

    @Test
    @DisplayName("Password without uppercase letter is rejected")
    void testNoUppercase() {
        assertNotNull(ValidationUtils.validateNewPassword("abcdef1!"));
    }

    @Test
    @DisplayName("Password without digit is rejected")
    void testNoDigit() {
        assertNotNull(ValidationUtils.validateNewPassword("Abcdefgh!"));
    }

    @Test
    @DisplayName("Password without symbol is rejected")
    void testNoSymbol() {
        assertNotNull(ValidationUtils.validateNewPassword("Abcdefg1"));
    }

    @Test
    @DisplayName("Strong password meeting all rules is accepted")
    void testAllRulesMet() {
        assertNull(ValidationUtils.validateNewPassword("Abcd1234!"));
    }

    @Test
    @DisplayName("Exactly eight characters can still be valid when all rules pass")
    void testExactlyEightChars() {
        assertNull(ValidationUtils.validateNewPassword("Abcd1!yz"));
    }

    @Test
    @DisplayName("Empty password is rejected")
    void testEmpty() {
        assertNotNull(ValidationUtils.validateNewPassword(""));
    }

    @Test
    @DisplayName("Null password is rejected")
    void testNull() {
        assertNotNull(ValidationUtils.validateNewPassword(null));
    }
}
