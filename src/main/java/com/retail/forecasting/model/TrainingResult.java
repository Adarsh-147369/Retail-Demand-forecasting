package com.retail.forecasting.model;

import java.io.Serializable;

/**
 * Contains information about the training process outcome.
 * Used for JSON serialization in API responses.
 */
public class TrainingResult implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private boolean success;
    private String message;
    private int recordsProcessed;
    private long trainingTimeMs;
    
    // Default constructor
    public TrainingResult() {
    }
    
    // Full constructor
    public TrainingResult(boolean success, String message, int recordsProcessed, long trainingTimeMs) {
        this.success = success;
        this.message = message;
        this.recordsProcessed = recordsProcessed;
        this.trainingTimeMs = trainingTimeMs;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public int getRecordsProcessed() {
        return recordsProcessed;
    }
    
    public void setRecordsProcessed(int recordsProcessed) {
        this.recordsProcessed = recordsProcessed;
    }
    
    public long getTrainingTimeMs() {
        return trainingTimeMs;
    }
    
    public void setTrainingTimeMs(long trainingTimeMs) {
        this.trainingTimeMs = trainingTimeMs;
    }
    
    @Override
    public String toString() {
        return "TrainingResult{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", recordsProcessed=" + recordsProcessed +
                ", trainingTimeMs=" + trainingTimeMs +
                '}';
    }
}
