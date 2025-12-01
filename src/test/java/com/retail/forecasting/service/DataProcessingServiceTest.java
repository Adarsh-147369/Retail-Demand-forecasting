package com.retail.forecasting.service;

import com.retail.forecasting.exception.ValidationException;
import com.retail.forecasting.model.RetailRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DataProcessingService class.
 * Tests CSV parsing, validation, and error handling.
 */
class DataProcessingServiceTest {
    
    private DataProcessingService service;
    
    @BeforeEach
    void setUp() {
        service = new DataProcessingService();
    }
    
    @Test
    void testParseValidCSV() {
        String csvData = """
            Product_ID,Date,Store_ID,Sales Quantity,Price,Promotions,Seasonality Factors,External Factors,Demand Trend,Customer Segments
            101,15-03-2024,1,50,29.99,High,Winter,Good,Increasing,Premium
            102,16-03-2024,2,75,39.99,Low,Summer,Bad,Stable,Regular
            """;
        
        InputStream inputStream = new ByteArrayInputStream(csvData.getBytes(StandardCharsets.UTF_8));
        
        List<RetailRecord> records = service.parseCSV(inputStream);
        
        assertNotNull(records);
        assertEquals(2, records.size());
        
        RetailRecord record1 = records.get(0);
        assertEquals(101, record1.getProductId());
        assertEquals(LocalDate.of(2024, 3, 15), record1.getDate());
        assertEquals(1, record1.getStoreId());
        assertEquals(50, record1.getSalesQuantity());
        assertEquals(29.99, record1.getPrice(), 0.001);
        assertEquals("High", record1.getPromotions());
        assertEquals("Winter", record1.getSeasonalityFactors());
    }
    
    @Test
    void testParseCSVWithMissingColumns() {
        String csvData = """
            Product_ID,Date,Store_ID,Sales Quantity,Price
            101,15-03-2024,1,50,29.99
            """;
        
        InputStream inputStream = new ByteArrayInputStream(csvData.getBytes(StandardCharsets.UTF_8));
        
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            service.parseCSV(inputStream);
        });
        
        assertTrue(exception.getMessage().contains("Missing required columns"));
    }
    
    @Test
    void testParseCSVWithInvalidDate() {
        String csvData = """
            Product_ID,Date,Store_ID,Sales Quantity,Price,Promotions,Seasonality Factors,External Factors,Demand Trend,Customer Segments
            101,invalid-date,1,50,29.99,High,Winter,Good,Increasing,Premium
            """;
        
        InputStream inputStream = new ByteArrayInputStream(csvData.getBytes(StandardCharsets.UTF_8));
        
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            service.parseCSV(inputStream);
        });
        
        assertTrue(exception.getMessage().contains("date format"));
    }
    
    @Test
    void testParseCSVWithInvalidNumber() {
        String csvData = """
            Product_ID,Date,Store_ID,Sales Quantity,Price,Promotions,Seasonality Factors,External Factors,Demand Trend,Customer Segments
            invalid,15-03-2024,1,50,29.99,High,Winter,Good,Increasing,Premium
            """;
        
        InputStream inputStream = new ByteArrayInputStream(csvData.getBytes(StandardCharsets.UTF_8));
        
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            service.parseCSV(inputStream);
        });
        
        assertTrue(exception.getMessage().contains("number format") || 
                   exception.getMessage().contains("parsing record"));
    }
    
    @Test
    void testParseEmptyCSV() {
        String csvData = """
            Product_ID,Date,Store_ID,Sales Quantity,Price,Promotions,Seasonality Factors,External Factors,Demand Trend,Customer Segments
            """;
        
        InputStream inputStream = new ByteArrayInputStream(csvData.getBytes(StandardCharsets.UTF_8));
        
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            service.parseCSV(inputStream);
        });
        
        assertTrue(exception.getMessage().contains("no data"));
    }
    
    @Test
    void testParseCSVWithWhitespace() {
        String csvData = """
            Product_ID,Date,Store_ID,Sales Quantity,Price,Promotions,Seasonality Factors,External Factors,Demand Trend,Customer Segments
            101 , 15-03-2024 , 1 , 50 , 29.99 , High , Winter , Good , Increasing , Premium
            """;
        
        InputStream inputStream = new ByteArrayInputStream(csvData.getBytes(StandardCharsets.UTF_8));
        
        List<RetailRecord> records = service.parseCSV(inputStream);
        
        assertNotNull(records);
        assertEquals(1, records.size());
        assertEquals(101, records.get(0).getProductId());
    }
    
    @Test
    void testParseCSVCaseInsensitiveHeaders() {
        String csvData = """
            product_id,date,store_id,sales quantity,price,promotions,seasonality factors,external factors,demand trend,customer segments
            101,15-03-2024,1,50,29.99,High,Winter,Good,Increasing,Premium
            """;
        
        InputStream inputStream = new ByteArrayInputStream(csvData.getBytes(StandardCharsets.UTF_8));
        
        List<RetailRecord> records = service.parseCSV(inputStream);
        
        assertNotNull(records);
        assertEquals(1, records.size());
    }
    
    @Test
    void testFindLatestRecordForProduct() {
        List<RetailRecord> records = createSampleRecords();
        
        RetailRecord latest = service.findLatestRecordForProduct(101, records);
        
        assertNotNull(latest);
        assertEquals(101, latest.getProductId());
        assertEquals(LocalDate.of(2024, 3, 17), latest.getDate());
    }
    
    @Test
    void testFindLatestRecordForNonExistentProduct() {
        List<RetailRecord> records = createSampleRecords();
        
        RetailRecord latest = service.findLatestRecordForProduct(999, records);
        
        assertNull(latest);
    }
    
    @Test
    void testFindLatestRecordWithNullRecords() {
        RetailRecord latest = service.findLatestRecordForProduct(101, null);
        
        assertNull(latest);
    }
    
    @Test
    void testFindLatestRecordWithEmptyRecords() {
        RetailRecord latest = service.findLatestRecordForProduct(101, List.of());
        
        assertNull(latest);
    }
    
    @Test
    void testValidateCSVWithNullRecords() {
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            service.validateCSV(null);
        });
        
        assertTrue(exception.getMessage().contains("No records"));
    }
    
    @Test
    void testValidateCSVWithEmptyRecords() {
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            service.validateCSV(List.of());
        });
        
        assertTrue(exception.getMessage().contains("No records"));
    }
    
    @Test
    void testParseCSVWithMultipleRecords() {
        String csvData = """
            Product_ID,Date,Store_ID,Sales Quantity,Price,Promotions,Seasonality Factors,External Factors,Demand Trend,Customer Segments
            101,15-03-2024,1,50,29.99,High,Winter,Good,Increasing,Premium
            102,16-03-2024,2,75,39.99,Low,Summer,Bad,Stable,Regular
            103,17-03-2024,3,100,49.99,Medium,Spring,Neutral,Decreasing,Budget
            """;
        
        InputStream inputStream = new ByteArrayInputStream(csvData.getBytes(StandardCharsets.UTF_8));
        
        List<RetailRecord> records = service.parseCSV(inputStream);
        
        assertEquals(3, records.size());
    }
    
    // Helper methods
    
    private List<RetailRecord> createSampleRecords() {
        RetailRecord record1 = new RetailRecord();
        record1.setProductId(101);
        record1.setDate(LocalDate.of(2024, 3, 15));
        record1.setStoreId(1);
        
        RetailRecord record2 = new RetailRecord();
        record2.setProductId(101);
        record2.setDate(LocalDate.of(2024, 3, 17));
        record2.setStoreId(1);
        
        RetailRecord record3 = new RetailRecord();
        record3.setProductId(102);
        record3.setDate(LocalDate.of(2024, 3, 16));
        record3.setStoreId(2);
        
        return List.of(record1, record2, record3);
    }
}
