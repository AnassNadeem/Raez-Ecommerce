package com.raez.finance;

import com.raez.finance.service.GlobalSettingsService;
import com.raez.finance.util.CurrencyUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CurrencyUtil Tests")
class CurrencyUtilTest {

    @Test
    @DisplayName("Zero formats as currency with symbol and two decimals")
    void testZero() {
        assertEquals(GlobalSettingsService.getInstance().getCurrencySymbol() + "0.00", CurrencyUtil.formatCurrency(0));
    }

    @Test
    @DisplayName("One thousand shows thousands separator")
    void testThousand() {
        assertTrue(CurrencyUtil.formatCurrency(1000).contains("1,000.00"));
    }

    @Test
    @DisplayName("Decimal amount preserves cents")
    void test123456() {
        assertTrue(CurrencyUtil.formatCurrency(1234.56).contains("1,234.56"));
    }

    @Test
    @DisplayName("Negative amounts are formatted without throwing")
    void testNegative() {
        String s = CurrencyUtil.formatCurrency(-50);
        assertTrue(s.contains("50"));
    }

    @Test
    @DisplayName("Large values do not throw")
    void testLarge() {
        assertDoesNotThrow(() -> CurrencyUtil.formatCurrency(99_999_999.99));
    }

    @Test
    @DisplayName("Rounding follows default formatting for half-up cases")
    void testRounding() {
        String s = CurrencyUtil.formatCurrency(1.005);
        assertTrue(s.endsWith(".00") || s.endsWith(".01"));
    }
}
