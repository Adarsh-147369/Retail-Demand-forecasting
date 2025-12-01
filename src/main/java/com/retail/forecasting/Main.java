package com.retail.forecasting;

import com.retail.forecasting.exception.ModelNotFoundException;
import com.retail.forecasting.exception.ValidationException;
import com.retail.forecasting.service.DataProcessingService;
import com.retail.forecasting.service.ModelService;
import com.retail.forecasting.service.PredictionService;
import com.retail.forecasting.web.HomeHandler;
import com.retail.forecasting.web.PredictHandler;
import com.retail.forecasting.web.TrainHandler;
import com.retail.forecasting.web.UploadHandler;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.FileRenderer;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.HashMap;
import java.util.Map;

/**
 * Main entry point for the Retail Demand Forecasting System.
 * Configures Javalin web server, initializes services, and registers routes.
 */
public class Main {
    
    private static final int PORT = 8080;
    
    public static void main(String[] args) {
        System.out.println("Retail Demand Forecasting System - Starting...");
        
        // Instantiate all service classes
        DataProcessingService dataProcessingService = new DataProcessingService();
        ModelService modelService = new ModelService();
        PredictionService predictionService = new PredictionService(modelService);
        
        // Call ModelService.loadModelIfExists() on startup to load existing model
        boolean modelLoaded = modelService.loadModelIfExists();
        if (modelLoaded) {
            System.out.println("Existing model loaded successfully");
        } else {
            System.out.println("No existing model found. Please upload data and train a model.");
        }
        
        // Configure Thymeleaf template engine
        TemplateEngine templateEngine = createTemplateEngine();
        
        // Configure Javalin
        Javalin app = Javalin.create(config -> {
            // Configure static files directory ("/public")
            config.staticFiles.add(staticFiles -> {
                staticFiles.hostedPath = "/";
                staticFiles.directory = "/public";
                staticFiles.location = Location.CLASSPATH;
            });
            
            // Configure Thymeleaf renderer
            config.fileRenderer(new ThymeleafFileRenderer(templateEngine));
            
            // Enable request logging for debugging
            config.plugins.enableDevLogging();
        });
        
        // Register routes
        // GET "/" → HomeHandler
        app.get("/", new HomeHandler(modelService));
        
        // POST "/upload" → UploadHandler
        app.post("/upload", new UploadHandler(dataProcessingService));
        
        // POST "/train" → TrainHandler
        app.post("/train", new TrainHandler(modelService));
        
        // POST "/predict" → PredictHandler
        app.post("/predict", new PredictHandler(predictionService));
        
        // Configure exception handlers
        configureExceptionHandlers(app);
        
        // Start Javalin server on port 8080
        app.start(PORT);
        
        System.out.println("Server started successfully on http://localhost:" + PORT);
        System.out.println("Open your browser and navigate to http://localhost:" + PORT);
    }
    
    /**
     * Creates and configures the Thymeleaf template engine.
     * Sets up the template resolver to load templates from the classpath.
     * 
     * @return configured TemplateEngine instance
     */
    private static TemplateEngine createTemplateEngine() {
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("/templates/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode("HTML");
        templateResolver.setCharacterEncoding("UTF-8");
        templateResolver.setCacheable(false); // Disable caching for development
        
        TemplateEngine templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(templateResolver);
        
        return templateEngine;
    }
    
    /**
     * Custom Thymeleaf file renderer for Javalin.
     */
    private static class ThymeleafFileRenderer implements FileRenderer {
        private final TemplateEngine templateEngine;
        
        public ThymeleafFileRenderer(TemplateEngine templateEngine) {
            this.templateEngine = templateEngine;
        }
        
        @Override
        public String render(String filePath, Map<String, ? extends Object> model, io.javalin.http.Context ctx) {
            Context context = new Context();
            context.setVariables((Map<String, Object>) model);
            return templateEngine.process(filePath.replace(".html", ""), context);
        }
    }
    
    /**
     * Configures exception handlers for the application.
     * Maps exceptions to appropriate HTTP status codes and JSON error responses.
     * 
     * @param app the Javalin application instance
     */
    private static void configureExceptionHandlers(Javalin app) {
        // Handle ValidationException - 400 Bad Request
        app.exception(ValidationException.class, (e, ctx) -> {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            ctx.status(400);
            ctx.json(errorResponse);
        });
        
        // Handle ModelNotFoundException - 404 Not Found
        app.exception(ModelNotFoundException.class, (e, ctx) -> {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "No trained model found. Please train a model first.");
            ctx.status(404);
            ctx.json(errorResponse);
        });
        
        // Handle generic exceptions - 500 Internal Server Error
        app.exception(Exception.class, (e, ctx) -> {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "An unexpected error occurred: " + e.getMessage());
            ctx.status(500);
            ctx.json(errorResponse);
            
            // Log the exception for debugging
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        });
    }
}
