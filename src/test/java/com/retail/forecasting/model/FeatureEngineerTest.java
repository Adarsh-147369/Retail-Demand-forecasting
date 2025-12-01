package com.retail.forecasting.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smile.data.DataFrame;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for FeatureEngineer class.
 * Tests date feature extraction and DataFrame conversion.
 */
class FeatureEngineerTest {
    
    private LabelEncoderManager encoders;
    
    @BeforeEach
    void setUp() {
        encoders = new LabelEncoderManager();
        
        // Fit encoders on sample categorical data
        encoders.fit("Promotions", Arrays.asList("High", "Low", "Medium"));
        encoders.fit("Seasonality Factors", Arrays.asList("Winter", "Summer", "Spring"));
        encoders.fit("External Factors", Arrays.asList("Good", "Bad", "Neutral"));
        encoders.fit("Demand Trend", Arrays.asList("Increasing", "Decreasing", "Stable"));
        encoders.fit("Customer Segments", Arrays.asList("Premium", "Regular", "Budget"));
    }
    
    @Test
    void testExtractDateFeatures() {
        RetailRecord record = new RetailRecord();
        record.setDate(LocalDate.of(2024, 3, 15));
        
        FeatureEngineer.extractDateFeatures(record);
        
        assertEquals(15, record.getDay());
        assertEquals(3, record.getMonth());
        assertEquals(2024, record.getYear());
    }
    
    @Test
    void testExtractDateFeaturesWithNullRecord() {
        assertThrows(IllegalArgumentException.class, () -> {
            FeatureEngineer.extractDateFeatures(null);
        });
    }
    
    @Test
    void testExtractDateFeaturesWithNullDate() {
        RetailRecord record = new RetailRecord();
        record.setDate(null);
        
        assertThrows(IllegalArgumentException.class, () -> {
            FeatureEngineer.extractDateFeatures(record);
        });
    }
    
    @Test
    void testExtractDateFeaturesEdgeCases() {
        // Test first day of year
        RetailRecord record1 = new RetailRecord();
        record1.setDate(LocalDate.of(2024, 1, 1));
        FeatureEngineer.extractDateFeatures(record1);
        assertEquals(1, record1.getDay());
        assertEquals(1, record1.getMonth());
        assertEquals(2024, record1.getYear());
        
        // Test last day of year
        RetailRecord record2 = new RetailRecord();
        record2.setDate(LocalDate.of(2024, 12, 31));
        FeatureEngineer.extractDateFeatures(record2);
        assertEquals(31, record2.getDay());
        assertEquals(12, record2.getMonth());
        assertEquals(2024, record2.getYear());
    }
    
    @Test
    void testConvertToDataFrame() {
        List<RetailRecord> records = createSampleRecords();
        
        DataFrame df = FeatureEngineer.convertToDataFrame(records, encoders);
        
        assertNotNull(df);
        assertEquals(2, df.nrow());
        assertEquals(12, df.ncol()); // 11 features + 1 target
    }
    
    @Test
    void testConvertToDataFrameWithNullRecords() {
        assertThrows(IllegalArgumentException.class, () -> {
            FeatureEngineer.convertToDataFrame(null, encoders);
        });
    }
    
    @Test
    void testConvertToDataFrameWithEmptyRecords() {
        assertThrows(IllegalArgumentException.class, () -> {
            FeatureEngineer.convertToDataFrame(Arrays.asList(), encoders);
        });
    }
    
    @Test
    void testConvertToDataFrameWithNullEncoders() {
        List<RetailRecord> records = createSampleRecords();
        
        assertThrows(IllegalArgumentException.class, () -> {
            FeatureEngineer.convertToDataFrame(records, null);
        });
    }
    
    @Test
    void testExtractFeatureVector() {
        RetailRecord record = createSampleRecord();
        
        double[] features = FeatureEngineer.extractFeatureVector(record, encoders);
        
        assertNotNull(features);
        assertEquals(11, features.length); // 11 features (no target)
        
        // Verify feature values
        assertEquals(101, features[0]); // Product_ID
        assertEquals(1, features[1]); // Store_ID
        assertEquals(29.99, features[2], 0.001); // Price
        // features[3-7] are encoded categorical values
        assertEquals(15, features[8]); // Day
        assertEquals(3, features[9]); // Month
        assertEquals(2024, features[10]); // Year
    }
    
    @Test
    void testExtractFeatureVectorWithNullRecord() {
        assertThrows(IllegalArgumentException.class, () -> {
            FeatureEngineer.extractFeatureVector(null, encoders);
        });
    }
    
    @Test
    void testExtractFeatureVectorWithNullEncoders() {
        RetailRecord record = createSampleRecord();
        
        assertThrows(IllegalArgumentException.class, () -> {
            FeatureEngineer.extractFeatureVector(record, null);
        });
    }
    
    @Test
    void testExtractFeatureVectorAutoExtractsDateFeatures() {
        RetailRecord record = createSampleRecord();
        // Ensure date features are not set
        record.setDay(0);
        record.setMonth(0);
        record.setYear(0);
        
        double[] features = FeatureEngineer.extractFeatureVector(record, encoders);
        
        // Date features should be automatically extracted
        assertEquals(15, features[8]); // Day
        assertEquals(3, features[9]); // Month
        assertEquals(2024, features[10]); // Year
    }
    
    @Test
    void testConvertToDataFrameAutoExtractsDateFeatures() {
        List<RetailRecord> records = createSampleRecords();
        // Ensure date features are not set
        for (RetailRecord record : records) {
            record.setDay(0);
            record.setMonth(0);
            record.setYear(0);
        }
        
        DataFrame df = FeatureEngineer.convertToDataFrame(records, encoders);
        
        assertNotNull(df);
        assertEquals(2, df.nrow());
    }
    
    // Helper methods
    
    private RetailRecord createSampleRecord() {
        RetailRecord record = new RetailRecord();
        record.setProductId(101);
        record.setDate(LocalDate.of(2024, 3, 15));
        record.setStoreId(1);
        record.setSalesQuantity(50);
        record.setPrice(29.99);
        record.setPromotions("High");
        record.setSeasonalityFactors("Winter");
        record.setExternalFactors("Good");
        record.setDemandTrend("Increasing");
        record.setCustomerSegments("Premium");
        return record;
    }
    
    private List<RetailRecord> createSampleRecords() {
        RetailRecord record1 = new RetailRecord();
        record1.setProductId(101);
        record1.setDate(LocalDate.of(2024, 3, 15));
        record1.setStoreId(1);
        record1.setSalesQuantity(50);
        record1.setPrice(29.99);
        record1.setPromotions("High");
        record1.setSeasonalityFactors("Winter");
        record1.setExternalFactors("Good");
        record1.setDemandTrend("Increasing");
        record1.setCustomerSegments("Premium");
        
        RetailRecord record2 = new RetailRecord();
        record2.setProductId(102);
        record2.setDate(LocalDate.of(2024, 3, 16));
        record2.setStoreId(2);
        record2.setSalesQuantity(75);
        record2.setPrice(39.99);
        record2.setPromotions("Low");
        record2.setSeasonalityFactors("Summer");
        record2.setExternalFactors("Bad");
        record2.setDemandTrend("Stable");
        record2.setCustomerSegments("Regular");
        
        return Arrays.asList(record1, record2);
    }
}
