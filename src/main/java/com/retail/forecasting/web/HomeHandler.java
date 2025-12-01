package com.retail.forecasting.web;

import com.retail.forecasting.service.ModelService;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * Handler for rendering the main page of the forecasting application.
 * Displays the home page with current model status.
 */
public class HomeHandler implements Handler {
    
    private final ModelService modelService;
    
    /**
     * Constructor with dependency on ModelService.
     * 
     * @param modelService the ModelService instance for checking model status
     */
    public HomeHandler(ModelService modelService) {
        this.modelService = modelService;
    }
    
    /**
     * Handles GET requests to the home page.
     * Creates a model map with modelLoaded status and title, then renders the index.html template.
     * 
     * @param ctx the Javalin context
     */
    @Override
    public void handle(@NotNull Context ctx) {
        // Create model map with data for the template
        Map<String, Object> model = new HashMap<>();
        model.put("modelLoaded", modelService.isModelLoaded());
        model.put("title", "NextGen Retail Demand Forecasting Website");
        
        // Render the index.html Thymeleaf template with model data
        ctx.render("index.html", model);
    }
}
