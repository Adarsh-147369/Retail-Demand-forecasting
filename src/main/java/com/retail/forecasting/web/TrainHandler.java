package com.retail.forecasting.web;

import com.retail.forecasting.model.RetailRecord;
import com.retail.forecasting.model.TrainingResult;
import com.retail.forecasting.service.ModelService;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handler for model training requests.
 * Retrieves uploaded data from session and trains the ML model.
 */
public class TrainHandler implements Handler {
    
    private final ModelService modelService;
    
    /**
     * Constructor with dependency on ModelService.
     * 
     * @param modelService the ModelService instance for model training
     */
    public TrainHandler(ModelService modelService) {
        this.modelService = modelService;
    }
    
    /**
     * Handles POST requests for model training.
     * Retrieves uploaded data from session, trains the model, and returns training result as JSON.
     * 
     * @param ctx the Javalin context
     */
    @Override
    public void handle(@NotNull Context ctx) {
        try {
            // Retrieve uploaded data from session
            List<RetailRecord> records = ctx.sessionAttribute("uploadedData");
            
            if (records == null || records.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "No data available. Please upload a CSV file first.");
                ctx.status(400);
                ctx.json(errorResponse);
                return;
            }
            
            // Call ModelService.trainModel() with the data
            TrainingResult result = modelService.trainModel(records);
            
            // Return TrainingResult as JSON response
            ctx.json(result);
            
        } catch (Exception e) {
            // Handle exceptions and return appropriate error responses
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Training failed: " + e.getMessage());
            ctx.status(500);
            ctx.json(errorResponse);
        }
    }
}
