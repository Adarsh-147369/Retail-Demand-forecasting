package com.retail.forecasting.exception;

/**
 * Exception thrown when CSV processing or data manipulation fails.
 * Used for file parsing errors, I/O issues, or data transformation problems.
 */
public class DataProcessingException extends ForecastingException {
    
    public DataProcessingException(String message) {
        super(message);
    }
    
    public DataProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
