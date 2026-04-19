package com.raez.finance;

import com.raez.finance.service.GlobalSettingsService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GlobalSettingsService Tests")
class GlobalSettingsServiceTest {

    private Path tempFile;

    @BeforeEach
    void setup() throws Exception {
        tempFile = Files.createTempFile("raez-settings", ".properties");
        tempFile.toFile().deleteOnExit();
        Files.writeString(tempFile,
                "defaultVatPercent=20\ncompanyName=RAEZ ltd\ncompanyAddress=\ndefaultCurrencySymbol=£\n"
                        + "financialYearStartMonth=1\nsmtpEnabled=false\nsmtpHost=\nsmtpPort=587\nsmtpUser=\n"
                        + "smtpPassword=\nsmtpFrom=\nsmtpUseTls=true\n");
        System.setProperty("raez.settings.file", tempFile.toAbsolutePath().toString());
        GlobalSettingsService.getInstance().reload();
    }

    @AfterEach
    void tearDown() throws Exception {
        System.clearProperty("raez.settings.file");
        GlobalSettingsService.getInstance().reload();
        Files.deleteIfExists(tempFile);
    }

    @Test
    @DisplayName("getInstance returns singleton")
    void testGetInstance_returnsSameInstance() {
        assertSame(GlobalSettingsService.getInstance(), GlobalSettingsService.getInstance());
    }

    @Test
    @DisplayName("Default VAT percent is positive")
    void testDefaultVatPercent_positive() {
        assertTrue(GlobalSettingsService.getInstance().getDefaultVatPercent() > 0);
    }

    @Test
    @DisplayName("Save and load round-trip company name")
    void testSaveAndLoad_companyName() {
        GlobalSettingsService gs = GlobalSettingsService.getInstance();
        gs.setCompanyName("TestCo Ltd");
        gs.save();
        gs.reload();
        assertEquals("TestCo Ltd", gs.getCompanyName());
    }

    @Test
    @DisplayName("Save and load VAT percent")
    void testSaveAndLoad_vatPercent() {
        GlobalSettingsService gs = GlobalSettingsService.getInstance();
        gs.setDefaultVatPercent(19.5);
        gs.save();
        gs.reload();
        assertEquals(19.5, gs.getDefaultVatPercent(), 0.001);
    }

    @Test
    @DisplayName("SMTP enabled defaults to false on fresh file")
    void testSmtpEnabled_defaultFalse() {
        GlobalSettingsService gs = GlobalSettingsService.getInstance();
        gs.reload();
        assertFalse(gs.isSmtpEnabled());
    }
}
