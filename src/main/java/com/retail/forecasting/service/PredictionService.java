package com.retail.forecasting.service;

import com.retail.forecasting.exception.ValidationException;
import com.retail.forecasting.model.FeatureEngineer;
import com.retail.forecasting.model.PredictionResult;
import com.retail.forecasting.model.RetailRecord;
import smile.regression.GradientTreeBoost;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for generating demand forecasts.
 * Handles prediction generation for products over a 7-day window.
 */
public class PredictionService {
    
    private static final int PREDICTION_DAYS = 7;
    private static final DateTimeFormatter ISO_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    
    private final ModelService modelService;
    private final DataProcessingService dataProcessingService;
    
    /**
     * Constructor with dependency on ModelService.
     * 
     * @param modelService the ModelService instance for accessing trained model and encoders
     */
    public PredictionService(ModelService modelService) {
        this.modelService = modelService;
        this.dataProcessingService = new DataProcessingService();
    }
    
    /**
     * Predicts demand for the next 7 days for a specific product.
     * Uses the most recent data record for the product as the base for predictions.
     * 
     * @param productId the product ID to generate predictions for
     * @param allRecords the complete list of retail records
     * @return list of PredictionResult objects containing dates and predicted demand values
     * @throws ValidationException if no data exists for the productId or model is not loaded
     */
    public List<PredictionResult> predictNext7Days(int productId, List<RetailRecord> allRecords) 
            throws ValidationException {
        
        // Validate that model is loaded
        if (!modelService.isModelLoaded()) {
            throw new ValidationException("No trained model available. Please train a model first.");
        }
        
        // Find the latest record for the product
        RetailRecord baseRecord = dataProcessingService.findLatestRecordForProduct(productId, allRecords);
        
        // Throw ValidationException if no data exists for the productId
        if (baseRecord == null) {
            throw new ValidationException("No data found for Product ID: " + productId);
        }
        
        // Get model and encoders from ModelService
        GradientTreeBoost model = modelService.getModel();
        
        // Generate predictions for the next 7 days
        List<PredictionResult> predictions = new ArrayList<>();
        
        for (int day = 1; day <= PREDICTION_DAYS; day++) {
            // Create future record by incrementing date
            RetailRecord futureRecord = createFutureRecord(baseRecord, day);
            
            // Prepare features for prediction
            double[] features = prepareFeaturesForPrediction(futureRecord);
            
            // Create a Tuple for prediction
            smile.data.type.StructType schema = createFeatureSchema();
            smile.data.Tuple tuple = smile.data.Tuple.of(convertToObjectArray(features), schema);
            
            // Call model.predict() to generate demand prediction
            double predictedValue = model.predict(tuple);
            
            // Round to nearest integer for demand quantity
            int predictedDemand = (int) Math.round(predictedValue);
            
            // Create PredictionResult with ISO formatted date
            String dateStr = futureRecord.getDate().format(ISO_DATE_FORMATTER);
            PredictionResult result = new PredictionResult(dateStr, predictedDemand);
            
            predictions.add(result);
        }
        
        return predictions;
    }
    
    /**
     * Creates a future record by incrementing the date from the base record.
     * Copies all categorical fields from the base record to the future record.
     * 
     * @param baseRecord the base record to copy from
     * @param daysAhead number of days to increment from the base record's date
     * @return a new RetailRecord with incremented date and copied categorical fields
     */
    private RetailRecord createFutureRecord(RetailRecord baseRecord, int daysAhead) {
        RetailRecord futureRecord = new RetailRecord();
        
        // Increment date
        LocalDate futureDate = baseRecord.getDate().plusDays(daysAhead);
        futureRecord.setDate(futureDate);
        
        // Copy all fields from base record
        futureRecord.setProductId(baseRecord.getProductId());
        futureRecord.setStoreId(baseRecord.getStoreId());
        futureRecord.setPrice(baseRecord.getPrice());
        
        // Copy all categorical fields
        futureRecord.setPromotions(baseRecord.getPromotions());
        futureRecord.setSeasonalityFactors(baseRecord.getSeasonalityFactors());
        futureRecord.setExternalFactors(baseRecord.getExternalFactors());
        futureRecord.setDemandTrend(baseRecord.getDemandTrend());
        futureRecord.setCustomerSegments(baseRecord.getCustomerSegments());
        
        // Note: salesQuantity is not copied as it's the target variable we're predicting
        
        return futureRecord;
    }
    
    /**
     * Prepares features for prediction by converting a RetailRecord to a feature vector.
     * Applies label encoding using encoders from ModelService.
     * 
     * @param record the RetailRecord to convert
     * @return a double array containing the encoded feature vector
     */
    private double[] prepareFeaturesForPrediction(RetailRecord record) {
        // Use FeatureEngineer to extract feature vector with label encoding
        return FeatureEngineer.extractFeatureVector(record, modelService.getEncoders());
    }
    
    /**
     * Creates the feature schema for prediction.
     * Must match the training schema including the target variable.
     * 
     * @return StructType defining the feature schema
     */
    private smile.data.type.StructType createFeatureSchema() {
        return smile.data.type.DataTypes.struct(
            new smile.data.type.StructField("Product_ID", smile.data.type.DataTypes.IntegerType),
            new smile.data.type.StructField("Store_ID", smile.data.type.DataTypes.IntegerType),
            new smile.data.type.StructField("Price", smile.data.type.DataTypes.DoubleType),
            new smile.data.type.StructField("Promotions", smile.data.type.DataTypes.IntegerType),
            new smile.data.type.StructField("Seasonality_Factors", smile.data.type.DataTypes.IntegerType),
            new smile.data.type.StructField("External_Factors", smile.data.type.DataTypes.IntegerType),
            new smile.data.type.StructField("Demand_Trend", smile.data.type.DataTypes.IntegerType),
            new smile.data.type.StructField("Customer_Segments", smile.data.type.DataTypes.IntegerType),
            new smile.data.type.StructField("Day", smile.data.type.DataTypes.IntegerType),
            new smile.data.type.StructField("Month", smile.data.type.DataTypes.IntegerType),
            new smile.data.type.StructField("Year", smile.data.type.DataTypes.IntegerType),
            new smile.data.type.StructField("Sales_Quantity", smile.data.type.DataTypes.IntegerType)
        );
    }
    
    /**
     * Converts a double array to an Object array.
     * Adds a placeholder value for Sales_Quantity to match training schema.
     * 
     * @param features the double array to convert (11 features)
     * @return Object array with 12 elements (11 features + Sales_Quantity placeholder)
     */
    private Object[] convertToObjectArray(double[] features) {
        Object[] result = new Object[features.length + 1]; // +1 for Sales_Quantity
        for (int i = 0; i < features.length; i++) {
            if (i == 2) { // Price is double
                result[i] = features[i];
            } else { // All others are integers
                result[i] = (int) features[i];
            }
        }
        // Add placeholder for Sales_Quantity (will be ignored during prediction)
        result[features.length] = 0;
        return result;
    }
}
