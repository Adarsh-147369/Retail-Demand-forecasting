package com.retail.forecasting.exception;

/**
 * Exception thrown when a trained model is required but not found.
 * Used when attempting predictions without a loaded model.
 */
public class ModelNotFoundException extends ForecastingException {
    
    public ModelNotFoundException(String message) {
        super(message);
    }
    
    public ModelNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
