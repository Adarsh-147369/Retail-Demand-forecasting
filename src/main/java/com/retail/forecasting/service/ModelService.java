package com.retail.forecasting.service;

import com.retail.forecasting.model.*;
import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.regression.GradientTreeBoost;
import smile.validation.metric.RMSE;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing machine learning model training, persistence, and loading.
 * Handles the complete lifecycle of the GradientTreeBoost model and label encoders.
 */
public class ModelService {
    
    // Categorical column names
    private static final String COL_PROMOTIONS = "Promotions";
    private static final String COL_SEASONALITY = "Seasonality Factors";
    private static final String COL_EXTERNAL = "External Factors";
    private static final String COL_TREND = "Demand Trend";
    private static final String COL_SEGMENTS = "Customer Segments";
    
    // Model training parameters
    private static final int NUM_TREES = 100;
    private static final int MAX_DEPTH = 6;
    private static final int MAX_NODES = 100;
    private static final int NODE_SIZE = 5;
    private static final double SUBSAMPLE = 0.7;
    private static final double LEARNING_RATE = 0.1;
    
    // Train/test split ratio
    private static final double TRAIN_RATIO = 0.8;
    
    // Model artifacts
    private GradientTreeBoost model;
    private LabelEncoderManager encoders;
    private boolean modelLoaded;
    
    /**
     * Default constructor initializing the service with no loaded model.
     */
    public ModelService() {
        this.model = null;
        this.encoders = null;
        this.modelLoaded = false;
    }
    
    /**
     * Trains a GradientTreeBoost model on the provided retail records.
     * Performs feature engineering, label encoding, data splitting, and model training.
     * Saves the trained model and encoders to disk upon successful training.
     * 
     * @param records the list of RetailRecords to train on
     * @return a TrainingResult containing success status, message, and metrics
     */
    public TrainingResult trainModel(List<RetailRecord> records) {
        if (records == null || records.isEmpty()) {
            return new TrainingResult(false, "No records provided for training", 0, 0);
        }
        
        long startTime = System.currentTimeMillis();
        
        try {
            // Step 1: Extract date features for all records
            for (RetailRecord record : records) {
                FeatureEngineer.extractDateFeatures(record);
            }
            
            // Step 2: Fit label encoders on categorical columns
            encoders = new LabelEncoderManager();
            fitEncoders(records);
            
            // Step 3: Convert records to DataFrame
            DataFrame df = FeatureEngineer.convertToDataFrame(records, encoders);
            
            // Step 4: Split data 80/20 for training and testing
            int totalRecords = df.nrow();
            int trainSize = (int) (totalRecords * TRAIN_RATIO);
            
            // Create train and test DataFrames
            DataFrame trainDf = df.slice(0, trainSize);
            DataFrame testDf = df.slice(trainSize, totalRecords);
            
            // Step 5: Define formula (target variable is Sales_Quantity)
            Formula formula = Formula.lhs("Sales_Quantity");
            
            // Step 6: Train GradientTreeBoost model
            java.util.Properties props = new java.util.Properties();
            props.setProperty("smile.gbt.trees", String.valueOf(NUM_TREES));
            props.setProperty("smile.gbt.max.depth", String.valueOf(MAX_DEPTH));
            props.setProperty("smile.gbt.max.nodes", String.valueOf(MAX_NODES));
            props.setProperty("smile.gbt.node.size", String.valueOf(NODE_SIZE));
            props.setProperty("smile.gbt.shrinkage", String.valueOf(LEARNING_RATE));
            props.setProperty("smile.gbt.sample.rate", String.valueOf(SUBSAMPLE));
            
            model = GradientTreeBoost.fit(formula, trainDf, props);
            
            // Step 7: Calculate training time
            long endTime = System.currentTimeMillis();
            long trainingTime = endTime - startTime;
            
            // Step 8: Save model and encoders to disk
            ModelPersistence.saveModel(model);
            ModelPersistence.saveEncoders(encoders);
            
            // Mark model as loaded
            modelLoaded = true;
            
            // Step 9: Return success result
            String message = String.format(
                "Model trained successfully on %d records (train: %d, test: %d) in %d ms",
                totalRecords, trainSize, totalRecords - trainSize, trainingTime
            );
            
            return new TrainingResult(true, message, totalRecords, trainingTime);
            
        } catch (IOException e) {
            return new TrainingResult(
                false, 
                "Failed to save model: " + e.getMessage(), 
                records.size(), 
                System.currentTimeMillis() - startTime
            );
        } catch (Exception e) {
            return new TrainingResult(
                false, 
                "Training failed: " + e.getMessage(), 
                records.size(), 
                System.currentTimeMillis() - startTime
            );
        }
    }
    
    /**
     * Fits label encoders on all categorical columns in the dataset.
     * Extracts unique values for each categorical column and builds encoding mappings.
     * 
     * @param records the list of RetailRecords to fit encoders on
     */
    private void fitEncoders(List<RetailRecord> records) {
        // Extract unique values for each categorical column
        List<String> promotions = records.stream()
            .map(RetailRecord::getPromotions)
            .distinct()
            .collect(Collectors.toList());
        
        List<String> seasonality = records.stream()
            .map(RetailRecord::getSeasonalityFactors)
            .distinct()
            .collect(Collectors.toList());
        
        List<String> external = records.stream()
            .map(RetailRecord::getExternalFactors)
            .distinct()
            .collect(Collectors.toList());
        
        List<String> trend = records.stream()
            .map(RetailRecord::getDemandTrend)
            .distinct()
            .collect(Collectors.toList());
        
        List<String> segments = records.stream()
            .map(RetailRecord::getCustomerSegments)
            .distinct()
            .collect(Collectors.toList());
        
        // Fit encoders for each categorical column
        encoders.fit(COL_PROMOTIONS, promotions);
        encoders.fit(COL_SEASONALITY, seasonality);
        encoders.fit(COL_EXTERNAL, external);
        encoders.fit(COL_TREND, trend);
        encoders.fit(COL_SEGMENTS, segments);
    }
    
    /**
     * Attempts to load existing model and encoder files from disk on startup.
     * Checks for the presence of model.ser and encoders.ser files.
     * 
     * @return true if model and encoders were successfully loaded, false otherwise
     */
    public boolean loadModelIfExists() {
        // Check if both model and encoder files exist
        if (!ModelPersistence.modelExists() || !ModelPersistence.encodersExist()) {
            modelLoaded = false;
            return false;
        }
        
        try {
            // Load model and encoders from disk
            model = ModelPersistence.loadModel();
            encoders = ModelPersistence.loadEncoders();
            modelLoaded = true;
            
            System.out.println("Model and encoders loaded successfully from disk");
            return true;
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Failed to load model: " + e.getMessage());
            model = null;
            encoders = null;
            modelLoaded = false;
            return false;
        }
    }
    
    /**
     * Checks if a trained model is currently loaded and available for predictions.
     * 
     * @return true if model is loaded, false otherwise
     */
    public boolean isModelLoaded() {
        return modelLoaded && model != null && encoders != null;
    }
    
    /**
     * Gets the currently loaded GradientTreeBoost model.
     * 
     * @return the loaded model, or null if no model is loaded
     */
    public GradientTreeBoost getModel() {
        return model;
    }
    
    /**
     * Gets the currently loaded LabelEncoderManager.
     * 
     * @return the loaded encoders, or null if no encoders are loaded
     */
    public LabelEncoderManager getEncoders() {
        return encoders;
    }
}
