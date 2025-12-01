package com.retail.forecasting.exception;

/**
 * Exception thrown when data validation fails.
 * Used for invalid CSV data, missing columns, or incorrect data formats.
 */
public class ValidationException extends ForecastingException {
    
    public ValidationException(String message) {
        super(message);
    }
    
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
