package com.retail.forecasting.service;

import com.retail.forecasting.exception.ValidationException;
import com.retail.forecasting.model.RetailRecord;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Service for processing CSV data files.
 * Handles parsing, validation, and data retrieval operations.
 */
public class DataProcessingService {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    
    // Required CSV columns
    private static final Set<String> REQUIRED_COLUMNS = Set.of(
        "Product_ID",
        "Date",
        "Store_ID",
        "Sales Quantity",
        "Price",
        "Promotions",
        "Seasonality Factors",
        "External Factors",
        "Demand Trend",
        "Customer Segments"
    );
    
    /**
     * Parses CSV data from an InputStream into a list of RetailRecord objects.
     * 
     * @param inputStream the input stream containing CSV data
     * @return list of parsed RetailRecord objects
     * @throws ValidationException if CSV parsing fails or data is invalid
     */
    public List<RetailRecord> parseCSV(InputStream inputStream) throws ValidationException {
        List<RetailRecord> records = new ArrayList<>();
        
        try {
            CSVFormat csvFormat = CSVFormat.DEFAULT
                .builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreHeaderCase(true)
                .setTrim(true)
                .build();
            
            CSVParser parser = csvFormat.parse(new InputStreamReader(inputStream));
            
            // Validate headers
            validateHeaders(parser.getHeaderMap().keySet());
            
            // Parse each record
            for (CSVRecord csvRecord : parser) {
                try {
                    RetailRecord record = parseRecord(csvRecord);
                    records.add(record);
                } catch (Exception e) {
                    throw new ValidationException(
                        "Error parsing record at line " + csvRecord.getRecordNumber() + ": " + e.getMessage(), 
                        e
                    );
                }
            }
            
            if (records.isEmpty()) {
                throw new ValidationException("CSV file contains no data records");
            }
            
        } catch (IOException e) {
            throw new ValidationException("Failed to read CSV file: " + e.getMessage(), e);
        }
        
        return records;
    }
    
    /**
     * Validates that the CSV contains all required columns.
     * 
     * @param records list of records to validate
     * @throws ValidationException if validation fails
     */
    public void validateCSV(List<RetailRecord> records) throws ValidationException {
        if (records == null || records.isEmpty()) {
            throw new ValidationException("No records to validate");
        }
        
        // Additional validation can be added here
        // For now, basic validation is done during parsing
    }
    
    /**
     * Finds the most recent record for a given product ID.
     * 
     * @param productId the product ID to search for
     * @param records list of all records
     * @return the most recent RetailRecord for the product, or null if not found
     */
    public RetailRecord findLatestRecordForProduct(int productId, List<RetailRecord> records) {
        if (records == null || records.isEmpty()) {
            return null;
        }
        
        return records.stream()
            .filter(record -> record.getProductId() == productId)
            .max(Comparator.comparing(RetailRecord::getDate))
            .orElse(null);
    }
    
    /**
     * Validates that all required columns are present in the CSV headers.
     * 
     * @param headers set of column headers from the CSV
     * @throws ValidationException if required columns are missing
     */
    private void validateHeaders(Set<String> headers) throws ValidationException {
        List<String> missingColumns = new ArrayList<>();
        
        for (String requiredColumn : REQUIRED_COLUMNS) {
            boolean found = headers.stream()
                .anyMatch(header -> header.equalsIgnoreCase(requiredColumn));
            
            if (!found) {
                missingColumns.add(requiredColumn);
            }
        }
        
        if (!missingColumns.isEmpty()) {
            throw new ValidationException(
                "Missing required columns: " + String.join(", ", missingColumns)
            );
        }
    }
    
    /**
     * Parses a single CSV record into a RetailRecord object.
     * 
     * @param csvRecord the CSV record to parse
     * @return parsed RetailRecord object
     * @throws ValidationException if parsing fails
     */
    private RetailRecord parseRecord(CSVRecord csvRecord) throws ValidationException {
        RetailRecord record = new RetailRecord();
        
        try {
            // Parse Product_ID
            record.setProductId(Integer.parseInt(csvRecord.get("Product_ID")));
            
            // Parse Date
            String dateStr = csvRecord.get("Date");
            record.setDate(LocalDate.parse(dateStr, DATE_FORMATTER));
            
            // Parse Store_ID
            record.setStoreId(Integer.parseInt(csvRecord.get("Store_ID")));
            
            // Parse Sales Quantity
            record.setSalesQuantity(Integer.parseInt(csvRecord.get("Sales Quantity")));
            
            // Parse Price
            record.setPrice(Double.parseDouble(csvRecord.get("Price")));
            
            // Parse categorical fields
            record.setPromotions(csvRecord.get("Promotions"));
            record.setSeasonalityFactors(csvRecord.get("Seasonality Factors"));
            record.setExternalFactors(csvRecord.get("External Factors"));
            record.setDemandTrend(csvRecord.get("Demand Trend"));
            record.setCustomerSegments(csvRecord.get("Customer Segments"));
            
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid number format: " + e.getMessage(), e);
        } catch (DateTimeParseException e) {
            throw new ValidationException(
                "Invalid date format. Expected dd-MM-yyyy: " + e.getMessage(), 
                e
            );
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Missing or invalid column: " + e.getMessage(), e);
        }
        
        return record;
    }
}
