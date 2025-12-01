package com.retail.forecasting.web;

import com.retail.forecasting.exception.ValidationException;
import com.retail.forecasting.model.RetailRecord;
import com.retail.forecasting.service.DataProcessingService;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.UploadedFile;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handler for CSV file uploads.
 * Processes uploaded CSV files, validates them, and stores data in session.
 */
public class UploadHandler implements Handler {
    
    private final DataProcessingService dataProcessingService;
    
    /**
     * Constructor with dependency on DataProcessingService.
     * 
     * @param dataProcessingService the DataProcessingService instance for CSV processing
     */
    public UploadHandler(DataProcessingService dataProcessingService) {
        this.dataProcessingService = dataProcessingService;
    }
    
    /**
     * Handles POST requests for CSV file uploads.
     * Parses the CSV, extracts preview data, stores full data in session, and returns JSON response.
     * 
     * @param ctx the Javalin context
     */
    @Override
    public void handle(@NotNull Context ctx) {
        try {
            // Extract uploaded file from request
            UploadedFile file = ctx.uploadedFile("file");
            
            if (file == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "No file uploaded");
                ctx.json(errorResponse);
                return;
            }
            
            // Parse CSV file using DataProcessingService
            List<RetailRecord> records = dataProcessingService.parseCSV(file.content());
            
            // Extract first 10 records for preview
            int previewSize = Math.min(10, records.size());
            List<RetailRecord> preview = records.subList(0, previewSize);
            
            // Store full record list in session
            ctx.sessionAttribute("uploadedData", records);
            
            // Return JSON response with success status, preview data, and record count
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("preview", preview);
            response.put("count", records.size());
            
            ctx.json(response);
            
        } catch (ValidationException e) {
            // Catch ValidationException and return error JSON response
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            ctx.status(400);
            ctx.json(errorResponse);
            
        } catch (Exception e) {
            // Handle unexpected exceptions
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to process file: " + e.getMessage());
            ctx.status(500);
            ctx.json(errorResponse);
        }
    }
}
