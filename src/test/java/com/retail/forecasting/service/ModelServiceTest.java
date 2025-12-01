package com.retail.forecasting.service;

import com.retail.forecasting.model.RetailRecord;
import com.retail.forecasting.model.TrainingResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ModelService class.
 * Tests model training workflow with sample data.
 */
class ModelServiceTest {
    
    private ModelService modelService;
    
    @BeforeEach
    void setUp() {
        modelService = new ModelService();
    }
    
    @Test
    void testTrainModelWithValidData() {
        List<RetailRecord> records = createTrainingDataset(50);
        
        TrainingResult result = modelService.trainModel(records);
        
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals(50, result.getRecordsProcessed());
        assertTrue(result.getTrainingTimeMs() > 0);
        assertNotNull(result.getMessage());
    }
    
    @Test
    void testTrainModelWithNullRecords() {
        TrainingResult result = modelService.trainModel(null);
        
        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("No records"));
    }
    
    @Test
    void testTrainModelWithEmptyRecords() {
        TrainingResult result = modelService.trainModel(new ArrayList<>());
        
        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("No records"));
    }
    
    @Test
    void testModelLoadedAfterTraining() {
        List<RetailRecord> records = createTrainingDataset(50);
        
        assertFalse(modelService.isModelLoaded());
        
        TrainingResult result = modelService.trainModel(records);
        
        assertTrue(result.isSuccess());
        assertTrue(modelService.isModelLoaded());
        assertNotNull(modelService.getModel());
        assertNotNull(modelService.getEncoders());
    }
    
    @Test
    void testIsModelLoadedInitiallyFalse() {
        assertFalse(modelService.isModelLoaded());
    }
    
    @Test
    void testGetModelBeforeTraining() {
        assertNull(modelService.getModel());
    }
    
    @Test
    void testGetEncodersBeforeTraining() {
        assertNull(modelService.getEncoders());
    }
    
    @Test
    void testTrainModelWithMinimalDataset() {
        // Test with minimum viable dataset (20 records for 80/20 split)
        List<RetailRecord> records = createTrainingDataset(20);
        
        TrainingResult result = modelService.trainModel(records);
        
        assertNotNull(result);
        assertTrue(result.isSuccess());
    }
    
    @Test
    void testTrainModelWithLargeDataset() {
        // Test with larger dataset
        List<RetailRecord> records = createTrainingDataset(200);
        
        TrainingResult result = modelService.trainModel(records);
        
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals(200, result.getRecordsProcessed());
    }
    
    @Test
    void testEncodersAreFittedAfterTraining() {
        List<RetailRecord> records = createTrainingDataset(50);
        
        modelService.trainModel(records);
        
        assertNotNull(modelService.getEncoders());
        assertTrue(modelService.getEncoders().isFitted("Promotions"));
        assertTrue(modelService.getEncoders().isFitted("Seasonality Factors"));
        assertTrue(modelService.getEncoders().isFitted("External Factors"));
        assertTrue(modelService.getEncoders().isFitted("Demand Trend"));
        assertTrue(modelService.getEncoders().isFitted("Customer Segments"));
    }
    
    // Helper methods
    
    private List<RetailRecord> createTrainingDataset(int size) {
        List<RetailRecord> records = new ArrayList<>();
        
        String[] promotions = {"High", "Low", "Medium"};
        String[] seasonality = {"Winter", "Summer", "Spring", "Fall"};
        String[] external = {"Good", "Bad", "Neutral"};
        String[] trend = {"Increasing", "Decreasing", "Stable"};
        String[] segments = {"Premium", "Regular", "Budget"};
        
        for (int i = 0; i < size; i++) {
            RetailRecord record = new RetailRecord();
            record.setProductId(100 + (i % 10));
            record.setDate(LocalDate.of(2024, 1, 1).plusDays(i));
            record.setStoreId(1 + (i % 5));
            record.setSalesQuantity(50 + (i % 100));
            record.setPrice(20.0 + (i % 50));
            record.setPromotions(promotions[i % promotions.length]);
            record.setSeasonalityFactors(seasonality[i % seasonality.length]);
            record.setExternalFactors(external[i % external.length]);
            record.setDemandTrend(trend[i % trend.length]);
            record.setCustomerSegments(segments[i % segments.length]);
            
            records.add(record);
        }
        
        return records;
    }
}
