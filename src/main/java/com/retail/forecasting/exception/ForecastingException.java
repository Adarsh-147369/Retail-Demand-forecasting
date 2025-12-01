package com.retail.forecasting.exception;

/**
 * Base exception for all forecasting system errors.
 * Extends RuntimeException to allow unchecked exception handling.
 */
public class ForecastingException extends RuntimeException {
    
    public ForecastingException(String message) {
        super(message);
    }
    
    public ForecastingException(String message, Throwable cause) {
        super(message, cause);
    }
}
