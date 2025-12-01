package com.retail.forecasting.model;

import java.io.Serializable;

/**
 * Represents a single day's demand prediction.
 * Used for JSON serialization in API responses.
 */
public class PredictionResult implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String date;  // ISO format (yyyy-MM-dd) for JSON serialization
    private int predictedDemand;
    
    // Default constructor
    public PredictionResult() {
    }
    
    // Full constructor
    public PredictionResult(String date, int predictedDemand) {
        this.date = date;
        this.predictedDemand = predictedDemand;
    }
    
    // Getters and Setters
    public String getDate() {
        return date;
    }
    
    public void setDate(String date) {
        this.date = date;
    }
    
    public int getPredictedDemand() {
        return predictedDemand;
    }
    
    public void setPredictedDemand(int predictedDemand) {
        this.predictedDemand = predictedDemand;
    }
    
    @Override
    public String toString() {
        return "PredictionResult{" +
                "date='" + date + '\'' +
                ", predictedDemand=" + predictedDemand +
                '}';
    }
}
