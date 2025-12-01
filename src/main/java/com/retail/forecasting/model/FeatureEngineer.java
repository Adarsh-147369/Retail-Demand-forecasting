package com.retail.forecasting.model;

import smile.data.DataFrame;
import smile.data.type.DataTypes;
import smile.data.type.StructField;
import smile.data.type.StructType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for feature extraction and transformation.
 * Handles date feature extraction, DataFrame conversion, and feature vector preparation.
 */
public class FeatureEngineer {
    
    // Categorical column names
    private static final String COL_PROMOTIONS = "Promotions";
    private static final String COL_SEASONALITY = "Seasonality Factors";
    private static final String COL_EXTERNAL = "External Factors";
    private static final String COL_TREND = "Demand Trend";
    private static final String COL_SEGMENTS = "Customer Segments";
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private FeatureEngineer() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    /**
     * Extracts date features (day, month, year) from a RetailRecord's date field.
     * Updates the record's day, month, and year fields in place.
     * 
     * @param record the RetailRecord to extract date features from
     * @throws IllegalArgumentException if record or date is null
     */
    public static void extractDateFeatures(RetailRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("Record cannot be null");
        }
        
        LocalDate date = record.getDate();
        if (date == null) {
            throw new IllegalArgumentException("Record date cannot be null");
        }
        
        record.setDay(date.getDayOfMonth());
        record.setMonth(date.getMonthValue());
        record.setYear(date.getYear());
    }
    
    /**
     * Converts a list of RetailRecords to a Smile DataFrame for model training.
     * Applies label encoding to categorical columns and ensures proper feature order.
     * 
     * Feature order: Product_ID, Store_ID, Price, Promotions, Seasonality, External, 
     *                Trend, Segments, Day, Month, Year, Sales_Quantity (target)
     * 
     * @param records the list of RetailRecords to convert
     * @param encoders the LabelEncoderManager for encoding categorical variables
     * @return a Smile DataFrame with encoded features and target variable
     * @throws IllegalArgumentException if records or encoders is null or records is empty
     */
    public static DataFrame convertToDataFrame(List<RetailRecord> records, LabelEncoderManager encoders) {
        if (records == null || records.isEmpty()) {
            throw new IllegalArgumentException("Records list cannot be null or empty");
        }
        
        if (encoders == null) {
            throw new IllegalArgumentException("LabelEncoderManager cannot be null");
        }
        
        int numRecords = records.size();
        
        // Define schema with all features plus target variable
        StructType schema = DataTypes.struct(
            new StructField("Product_ID", DataTypes.IntegerType),
            new StructField("Store_ID", DataTypes.IntegerType),
            new StructField("Price", DataTypes.DoubleType),
            new StructField("Promotions", DataTypes.IntegerType),
            new StructField("Seasonality_Factors", DataTypes.IntegerType),
            new StructField("External_Factors", DataTypes.IntegerType),
            new StructField("Demand_Trend", DataTypes.IntegerType),
            new StructField("Customer_Segments", DataTypes.IntegerType),
            new StructField("Day", DataTypes.IntegerType),
            new StructField("Month", DataTypes.IntegerType),
            new StructField("Year", DataTypes.IntegerType),
            new StructField("Sales_Quantity", DataTypes.IntegerType)
        );
        
        // Prepare data arrays
        List<Object[]> rows = new ArrayList<>();
        
        for (RetailRecord record : records) {
            // Extract date features if not already done
            if (record.getDay() == 0 && record.getMonth() == 0 && record.getYear() == 0) {
                extractDateFeatures(record);
            }
            
            // Encode categorical variables
            int promotionsEncoded = encoders.encode(COL_PROMOTIONS, record.getPromotions());
            int seasonalityEncoded = encoders.encode(COL_SEASONALITY, record.getSeasonalityFactors());
            int externalEncoded = encoders.encode(COL_EXTERNAL, record.getExternalFactors());
            int trendEncoded = encoders.encode(COL_TREND, record.getDemandTrend());
            int segmentsEncoded = encoders.encode(COL_SEGMENTS, record.getCustomerSegments());
            
            // Create row with proper feature order
            Object[] row = new Object[] {
                record.getProductId(),
                record.getStoreId(),
                record.getPrice(),
                promotionsEncoded,
                seasonalityEncoded,
                externalEncoded,
                trendEncoded,
                segmentsEncoded,
                record.getDay(),
                record.getMonth(),
                record.getYear(),
                record.getSalesQuantity()  // Target variable
            };
            
            rows.add(row);
        }
        
        // Convert to DataFrame using Tuple-based approach
        List<smile.data.Tuple> tuples = new ArrayList<>();
        for (Object[] row : rows) {
            tuples.add(smile.data.Tuple.of(row, schema));
        }
        return DataFrame.of(tuples);
    }
    
    /**
     * Extracts a feature vector from a single RetailRecord for prediction.
     * Applies label encoding to categorical columns.
     * 
     * Feature order: Product_ID, Store_ID, Price, Promotions, Seasonality, External, 
     *                Trend, Segments, Day, Month, Year
     * 
     * @param record the RetailRecord to extract features from
     * @param encoders the LabelEncoderManager for encoding categorical variables
     * @return a double array containing the encoded feature vector
     * @throws IllegalArgumentException if record or encoders is null
     */
    public static double[] extractFeatureVector(RetailRecord record, LabelEncoderManager encoders) {
        if (record == null) {
            throw new IllegalArgumentException("Record cannot be null");
        }
        
        if (encoders == null) {
            throw new IllegalArgumentException("LabelEncoderManager cannot be null");
        }
        
        // Extract date features if not already done
        if (record.getDay() == 0 && record.getMonth() == 0 && record.getYear() == 0) {
            extractDateFeatures(record);
        }
        
        // Encode categorical variables
        int promotionsEncoded = encoders.encode(COL_PROMOTIONS, record.getPromotions());
        int seasonalityEncoded = encoders.encode(COL_SEASONALITY, record.getSeasonalityFactors());
        int externalEncoded = encoders.encode(COL_EXTERNAL, record.getExternalFactors());
        int trendEncoded = encoders.encode(COL_TREND, record.getDemandTrend());
        int segmentsEncoded = encoders.encode(COL_SEGMENTS, record.getCustomerSegments());
        
        // Create feature vector with proper order (11 features total)
        return new double[] {
            record.getProductId(),
            record.getStoreId(),
            record.getPrice(),
            promotionsEncoded,
            seasonalityEncoded,
            externalEncoded,
            trendEncoded,
            segmentsEncoded,
            record.getDay(),
            record.getMonth(),
            record.getYear()
        };
    }
}
