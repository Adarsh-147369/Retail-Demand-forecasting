package com.retail.forecasting.web;

import com.retail.forecasting.exception.ValidationException;
import com.retail.forecasting.model.PredictionResult;
import com.retail.forecasting.model.RetailRecord;
import com.retail.forecasting.service.PredictionService;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handler for prediction requests.
 * Generates 7-day demand forecasts for specific products.
 */
public class PredictHandler implements Handler {
    
    private final PredictionService predictionService;
    
    /**
     * Constructor with dependency on PredictionService.
     * 
     * @param predictionService the PredictionService instance for generating predictions
     */
    public PredictHandler(PredictionService predictionService) {
        this.predictionService = predictionService;
    }
    
    /**
     * Handles POST requests for demand predictions.
     * Extracts productId from form parameters, retrieves data from session,
     * generates predictions, and returns results as JSON.
     * 
     * @param ctx the Javalin context
     */
    @Override
    public void handle(@NotNull Context ctx) {
        try {
            // Extract productId from form parameter
            String productIdParam = ctx.formParam("productId");
            
            if (productIdParam == null || productIdParam.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Product ID is required");
                ctx.status(400);
                ctx.json(errorResponse);
                return;
            }
            
            int productId;
            try {
                productId = Integer.parseInt(productIdParam);
            } catch (NumberFormatException e) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", "Invalid Product ID format. Must be a number.");
                ctx.status(400);
                ctx.json(errorResponse);
                return;
            }
            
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
            
            // Call PredictionService.predictNext7Days() with productId and data
            List<PredictionResult> predictions = predictionService.predictNext7Days(productId, records);
            
            // Return List<PredictionResult> as JSON response
            ctx.json(predictions);
            
        } catch (ValidationException e) {
            // Catch ValidationException for invalid product IDs and return warning message
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            ctx.status(404);
            ctx.json(errorResponse);
            
        } catch (Exception e) {
            // Handle unexpected exceptions
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Prediction failed: " + e.getMessage());
            ctx.status(500);
            ctx.json(errorResponse);
        }
    }
}
