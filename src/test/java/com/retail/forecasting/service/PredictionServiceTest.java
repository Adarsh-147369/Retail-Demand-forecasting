package com.retail.forecasting.service;

import com.retail.forecasting.exception.ValidationException;
import com.retail.forecasting.model.PredictionResult;
import com.retail.forecasting.model.RetailRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PredictionService class.
 * Tests prediction generation with trained model.
 */
class PredictionServiceTest {
    
    private ModelService modelService;
    private PredictionService predictionService;
    
    @BeforeEach
    void setUp() {
        modelService = new ModelService();
        predictionService = new PredictionService(modelService);
    }
    
    @Test
    void testPredictNext7DaysWithTrainedModel() {
        // Train model first
        List<RetailRecord> trainingData = createTrainingDataset(50);
        modelService.trainModel(trainingData);
        
        // Make predictions
        List<PredictionResult> predictions = predictionService.predictNext7Days(101, trainingData);
        
        assertNotNull(predictions);
        assertEquals(7, predictions.size());
        
        // Verify each prediction has a date and demand value
        for (PredictionResult prediction : predictions) {
            assertNotNull(prediction.getDate());
            assertTrue(prediction.getPredictedDemand() >= 0);
        }
    }
    
    @Test
    void testPredictNext7DaysWithoutTrainedModel() {
        List<RetailRecord> records = createTrainingDataset(50);
        
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            predictionService.predictNext7Days(101, records);
        });
        
        assertTrue(exception.getMessage().contains("No trained model"));
    }
    
    @Test
    void testPredictNext7DaysForNonExistentProduct() {
        // Train model first
        List<RetailRecord> trainingData = createTrainingDataset(50);
        modelService.trainModel(trainingData);
        
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            predictionService.predictNext7Days(999, trainingData);
        });
        
        assertTrue(exception.getMessage().contains("No data found"));
    }
    
    @Test
    void testPredictionDatesAreSequential() {
        // Train model first
        List<RetailRecord> trainingData = createTrainingDataset(50);
        modelService.trainModel(trainingData);
        
        List<PredictionResult> predictions = predictionService.predictNext7Days(101, trainingData);
        
        // Verify dates are sequential
        for (int i = 1; i < predictions.size(); i++) {
            LocalDate prevDate = LocalDate.parse(predictions.get(i - 1).getDate());
            LocalDate currDate = LocalDate.parse(predictions.get(i).getDate());
            assertEquals(1, currDate.compareTo(prevDate));
        }
    }
    
    @Test
    void testPredictionStartsFromNextDay() {
        // Train model first
        List<RetailRecord> trainingData = createTrainingDataset(50);
        modelService.trainModel(trainingData);
        
        // Find the latest date for product 101
        LocalDate latestDate = trainingData.stream()
            .filter(r -> r.getProductId() == 101)
            .map(RetailRecord::getDate)
            .max(LocalDate::compareTo)
            .orElse(null);
        
        List<PredictionResult> predictions = predictionService.predictNext7Days(101, trainingData);
        
        LocalDate firstPredictionDate = LocalDate.parse(predictions.get(0).getDate());
        assertEquals(latestDate.plusDays(1), firstPredictionDate);
    }
    
    @Test
    void testPredictionsAreReasonable() {
        // Train model first
        List<RetailRecord> trainingData = createTrainingDataset(100);
        modelService.trainModel(trainingData);
        
        List<PredictionResult> predictions = predictionService.predictNext7Days(101, trainingData);
        
        // Verify predictions are within reasonable range (not negative, not absurdly high)
        for (PredictionResult prediction : predictions) {
            assertTrue(prediction.getPredictedDemand() >= 0);
            assertTrue(prediction.getPredictedDemand() < 10000); // Reasonable upper bound
        }
    }
    
    @Test
    void testMultiplePredictionsForDifferentProducts() {
        // Train model first
        List<RetailRecord> trainingData = createTrainingDataset(100);
        modelService.trainModel(trainingData);
        
        List<PredictionResult> predictions1 = predictionService.predictNext7Days(101, trainingData);
        List<PredictionResult> predictions2 = predictionService.predictNext7Days(102, trainingData);
        
        assertNotNull(predictions1);
        assertNotNull(predictions2);
        assertEquals(7, predictions1.size());
        assertEquals(7, predictions2.size());
    }
    
    @Test
    void testPredictionWithSingleRecordForProduct() {
        // Create dataset with only one record for product 999
        List<RetailRecord> trainingData = createTrainingDataset(50);
        
        RetailRecord singleRecord = new RetailRecord();
        singleRecord.setProductId(999);
        singleRecord.setDate(LocalDate.of(2024, 6, 1));
        singleRecord.setStoreId(1);
        singleRecord.setSalesQuantity(100);
        singleRecord.setPrice(50.0);
        singleRecord.setPromotions("High");
        singleRecord.setSeasonalityFactors("Summer");
        singleRecord.setExternalFactors("Good");
        singleRecord.setDemandTrend("Increasing");
        singleRecord.setCustomerSegments("Premium");
        
        trainingData.add(singleRecord);
        
        modelService.trainModel(trainingData);
        
        List<PredictionResult> predictions = predictionService.predictNext7Days(999, trainingData);
        
        assertNotNull(predictions);
        assertEquals(7, predictions.size());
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
