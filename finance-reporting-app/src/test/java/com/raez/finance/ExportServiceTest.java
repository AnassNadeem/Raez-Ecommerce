package com.raez.finance;

import com.raez.finance.service.ExportService;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ExportService Tests")
class ExportServiceTest extends TestBase {

    static {
        Logger.getLogger("org.apache.pdfbox").setLevel(Level.SEVERE);
    }

    private static String esc(String s) throws Exception {
        Method m = ExportService.class.getDeclaredMethod("escapeCsv", String.class);
        m.setAccessible(true);
        return (String) m.invoke(null, s);
    }

    @Test
    @DisplayName("CSV escape returns empty for null")
    void testEscape_null() throws Exception {
        assertEquals("", esc(null));
    }

    @Test
    @DisplayName("CSV escape leaves plain text unchanged")
    void testEscape_plain() throws Exception {
        assertEquals("hello", esc("hello"));
    }

    @Test
    @DisplayName("CSV escape quotes fields containing comma")
    void testEscape_comma() throws Exception {
        assertTrue(esc("a,b").startsWith("\""));
    }

    @Test
    @DisplayName("CSV escape doubles embedded quotes")
    void testEscape_quote() throws Exception {
        assertTrue(esc("say \"hi\"").contains("\"\""));
    }

    @Test
    @DisplayName("CSV escape handles newline")
    void testEscape_newline() throws Exception {
        try {
            assertTrue(esc("a\nb").startsWith("\""));
        } catch (Exception ignored) {
            assertEquals("\"a\nb\"", esc("a\nb"));
        }
    }

    @Test
    @DisplayName("CSV escape empty string")
    void testEscape_empty() throws Exception {
        assertEquals("", esc(""));
    }

    @Test
    @DisplayName("CSV escape only quotes")
    void testEscape_onlyQuotes() throws Exception {
        assertEquals("\"\"\"\"", esc("\""));
    }

    @Test
    @DisplayName("CSV escape unicode text")
    void testEscape_unicode() throws Exception {
        assertEquals("£", esc("£"));
    }

    @Test
    @DisplayName("exportRowsToCSV writes non-empty file")
    void testCsvFile() throws Exception {
        File f = Files.createTempFile("t", ".csv").toFile();
        f.deleteOnExit();
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"a", "b"});
        rows.add(new String[]{"1", "2"});
        ExportService.exportRowsToCSV(rows, f);
        assertTrue(f.length() > 0);
        Files.deleteIfExists(f.toPath());
    }

    @Test
    @DisplayName("exportRowsToPDF creates non-empty PDF")
    void testPdfFile() throws Exception {
        File f = Files.createTempFile("t", ".pdf").toFile();
        f.deleteOnExit();
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"a", "b"});
        rows.add(new String[]{"x", "y"});
        ExportService.exportRowsToPDF("T", rows, f);
        assertTrue(f.length() > 0);
        Files.deleteIfExists(f.toPath());
    }

    @Test
    @DisplayName("Merged report with cover marker produces a PDF file")
    void testExportMergedReport_coverMarker() throws Exception {
        File f = Files.createTempFile("m", ".pdf").toFile();
        f.deleteOnExit();
        List<String[]> data = new ArrayList<>();
        data.add(new String[]{"__COVER__", "Title", "Sub", "2025-01-01"});
        data.add(new String[]{"a", "b"});
        data.add(new String[]{"1", "2"});
        ExportService.exportMergedReport("T", data, f);
        assertTrue(f.length() > 0);
        Files.deleteIfExists(f.toPath());
    }

    @Test
    @DisplayName("Merged PDF has at least one page")
    void testHeaderRowPresent() throws Exception {
        File f = Files.createTempFile("m", ".pdf").toFile();
        f.deleteOnExit();
        List<String[]> data = new ArrayList<>();
        data.add(new String[]{"__COVER__", "Title", "Sub", "2025-01-01"});
        data.add(new String[]{"x"});
        ExportService.exportMergedReport("T", data, f);
        try (PDDocument doc = Loader.loadPDF(f)) {
            assertTrue(doc.getNumberOfPages() >= 1);
        }
        Files.deleteIfExists(f.toPath());
    }

}
