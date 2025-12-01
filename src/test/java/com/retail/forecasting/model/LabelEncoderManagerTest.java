package com.retail.forecasting.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for LabelEncoderManager class.
 * Tests encoding, decoding, serialization, and edge cases.
 */
class LabelEncoderManagerTest {
    
    private LabelEncoderManager encoder;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        encoder = new LabelEncoderManager();
    }
    
    @Test
    void testFitWithValidData() {
        List<String> values = Arrays.asList("High", "Low", "Medium", "High", "Low");
        
        encoder.fit("Promotions", values);
        
        assertTrue(encoder.isFitted("Promotions"));
        assertEquals(3, encoder.getNumCategories("Promotions"));
    }
    
    @Test
    void testFitWithNullColumnName() {
        List<String> values = Arrays.asList("High", "Low");
        
        assertThrows(IllegalArgumentException.class, () -> {
            encoder.fit(null, values);
        });
    }
    
    @Test
    void testFitWithEmptyColumnName() {
        List<String> values = Arrays.asList("High", "Low");
        
        assertThrows(IllegalArgumentException.class, () -> {
            encoder.fit("", values);
        });
    }
    
    @Test
    void testFitWithNullValues() {
        assertThrows(IllegalArgumentException.class, () -> {
            encoder.fit("Promotions", null);
        });
    }
    
    @Test
    void testFitWithEmptyValues() {
        assertThrows(IllegalArgumentException.class, () -> {
            encoder.fit("Promotions", Arrays.asList());
        });
    }
    
    @Test
    void testEncodeKnownValue() {
        List<String> values = Arrays.asList("High", "Low", "Medium");
        encoder.fit("Promotions", values);
        
        int code = encoder.encode("Promotions", "High");
        
        assertTrue(code >= 0 && code < 3);
    }
    
    @Test
    void testEncodeUnknownValue() {
        List<String> values = Arrays.asList("High", "Low", "Medium");
        encoder.fit("Promotions", values);
        
        // Unknown value should be assigned a new code
        int code = encoder.encode("Promotions", "VeryHigh");
        
        assertEquals(3, code);
        assertEquals(4, encoder.getNumCategories("Promotions"));
    }
    
    @Test
    void testEncodeUnfittedColumn() {
        assertThrows(IllegalArgumentException.class, () -> {
            encoder.encode("UnfittedColumn", "Value");
        });
    }
    
    @Test
    void testDecodeKnownValue() {
        List<String> values = Arrays.asList("High", "Low", "Medium");
        encoder.fit("Promotions", values);
        
        int code = encoder.encode("Promotions", "High");
        String decoded = encoder.decode("Promotions", code);
        
        assertEquals("High", decoded);
    }
    
    @Test
    void testDecodeUnknownCode() {
        List<String> values = Arrays.asList("High", "Low");
        encoder.fit("Promotions", values);
        
        assertThrows(IllegalArgumentException.class, () -> {
            encoder.decode("Promotions", 999);
        });
    }
    
    @Test
    void testDecodeUnfittedColumn() {
        assertThrows(IllegalArgumentException.class, () -> {
            encoder.decode("UnfittedColumn", 0);
        });
    }
    
    @Test
    void testEncodingConsistency() {
        List<String> values = Arrays.asList("High", "Low", "Medium");
        encoder.fit("Promotions", values);
        
        int code1 = encoder.encode("Promotions", "High");
        int code2 = encoder.encode("Promotions", "High");
        
        assertEquals(code1, code2);
    }
    
    @Test
    void testSaveAndLoad() throws IOException, ClassNotFoundException {
        List<String> values = Arrays.asList("High", "Low", "Medium");
        encoder.fit("Promotions", values);
        
        File tempFile = tempDir.resolve("test_encoder.ser").toFile();
        encoder.save(tempFile.getAbsolutePath());
        
        LabelEncoderManager loaded = LabelEncoderManager.load(tempFile.getAbsolutePath());
        
        assertTrue(loaded.isFitted("Promotions"));
        assertEquals(3, loaded.getNumCategories("Promotions"));
        
        // Verify encoding works the same
        int originalCode = encoder.encode("Promotions", "High");
        int loadedCode = loaded.encode("Promotions", "High");
        assertEquals(originalCode, loadedCode);
    }
    
    @Test
    void testSaveWithNullPath() {
        assertThrows(IllegalArgumentException.class, () -> {
            encoder.save(null);
        });
    }
    
    @Test
    void testSaveWithEmptyPath() {
        assertThrows(IllegalArgumentException.class, () -> {
            encoder.save("");
        });
    }
    
    @Test
    void testLoadWithNullPath() {
        assertThrows(IllegalArgumentException.class, () -> {
            LabelEncoderManager.load(null);
        });
    }
    
    @Test
    void testLoadWithEmptyPath() {
        assertThrows(IllegalArgumentException.class, () -> {
            LabelEncoderManager.load("");
        });
    }
    
    @Test
    void testGetFittedColumns() {
        encoder.fit("Promotions", Arrays.asList("High", "Low"));
        encoder.fit("Seasonality", Arrays.asList("Winter", "Summer"));
        
        assertEquals(2, encoder.getFittedColumns().size());
        assertTrue(encoder.getFittedColumns().contains("Promotions"));
        assertTrue(encoder.getFittedColumns().contains("Seasonality"));
    }
    
    @Test
    void testMultipleColumns() {
        encoder.fit("Promotions", Arrays.asList("High", "Low", "Medium"));
        encoder.fit("Seasonality", Arrays.asList("Winter", "Summer", "Spring", "Fall"));
        
        assertTrue(encoder.isFitted("Promotions"));
        assertTrue(encoder.isFitted("Seasonality"));
        assertEquals(3, encoder.getNumCategories("Promotions"));
        assertEquals(4, encoder.getNumCategories("Seasonality"));
    }
}
