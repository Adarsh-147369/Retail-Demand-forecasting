package com.retail.forecasting.model;

import java.io.*;
import java.util.*;

/**
 * Manages encoding and decoding of categorical variables for machine learning.
 * Converts string values to integer codes and vice versa.
 * Supports serialization for model persistence.
 */
public class LabelEncoderManager implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Maps: columnName -> (value -> code)
    private Map<String, Map<String, Integer>> encoderMaps;
    
    // Maps: columnName -> (code -> value)
    private Map<String, Map<Integer, String>> decoderMaps;
    
    /**
     * Default constructor initializing empty encoder and decoder maps.
     */
    public LabelEncoderManager() {
        this.encoderMaps = new HashMap<>();
        this.decoderMaps = new HashMap<>();
    }
    
    /**
     * Fits the encoder on a list of categorical values for a specific column.
     * Builds bidirectional mappings between string values and integer codes.
     * 
     * @param columnName the name of the categorical column
     * @param values the list of categorical values to encode
     */
    public void fit(String columnName, List<String> values) {
        if (columnName == null || columnName.trim().isEmpty()) {
            throw new IllegalArgumentException("Column name cannot be null or empty");
        }
        
        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("Values list cannot be null or empty");
        }
        
        // Get unique values and sort them for consistent encoding
        Set<String> uniqueValues = new LinkedHashSet<>(values);
        List<String> sortedValues = new ArrayList<>(uniqueValues);
        Collections.sort(sortedValues);
        
        // Create encoder map (value -> code)
        Map<String, Integer> encoder = new HashMap<>();
        Map<Integer, String> decoder = new HashMap<>();
        
        int code = 0;
        for (String value : sortedValues) {
            if (value != null) {
                encoder.put(value, code);
                decoder.put(code, value);
                code++;
            }
        }
        
        encoderMaps.put(columnName, encoder);
        decoderMaps.put(columnName, decoder);
    }
    
    /**
     * Encodes a string value to its integer code for a specific column.
     * If the value is unknown, assigns a new code.
     * 
     * @param columnName the name of the categorical column
     * @param value the string value to encode
     * @return the integer code for the value
     * @throws IllegalArgumentException if the column has not been fitted
     */
    public int encode(String columnName, String value) {
        if (!encoderMaps.containsKey(columnName)) {
            throw new IllegalArgumentException("Column '" + columnName + "' has not been fitted. Call fit() first.");
        }
        
        Map<String, Integer> encoder = encoderMaps.get(columnName);
        Map<Integer, String> decoder = decoderMaps.get(columnName);
        
        // If value exists, return its code
        if (encoder.containsKey(value)) {
            return encoder.get(value);
        }
        
        // Handle unknown value by assigning a new code
        int newCode = encoder.size();
        encoder.put(value, newCode);
        decoder.put(newCode, value);
        
        return newCode;
    }
    
    /**
     * Decodes an integer code back to its string value for a specific column.
     * 
     * @param columnName the name of the categorical column
     * @param encodedValue the integer code to decode
     * @return the string value for the code
     * @throws IllegalArgumentException if the column has not been fitted or code is unknown
     */
    public String decode(String columnName, int encodedValue) {
        if (!decoderMaps.containsKey(columnName)) {
            throw new IllegalArgumentException("Column '" + columnName + "' has not been fitted. Call fit() first.");
        }
        
        Map<Integer, String> decoder = decoderMaps.get(columnName);
        
        if (!decoder.containsKey(encodedValue)) {
            throw new IllegalArgumentException("Unknown encoded value " + encodedValue + " for column '" + columnName + "'");
        }
        
        return decoder.get(encodedValue);
    }
    
    /**
     * Saves the encoder to disk using Java serialization.
     * 
     * @param path the file path where the encoder should be saved
     * @throws IOException if an I/O error occurs during serialization
     */
    public void save(String path) throws IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(this);
        }
    }
    
    /**
     * Loads an encoder from disk using Java deserialization.
     * 
     * @param path the file path from which to load the encoder
     * @return the deserialized LabelEncoderManager instance
     * @throws IOException if an I/O error occurs during deserialization
     * @throws ClassNotFoundException if the class cannot be found during deserialization
     */
    public static LabelEncoderManager load(String path) throws IOException, ClassNotFoundException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            return (LabelEncoderManager) ois.readObject();
        }
    }
    
    /**
     * Checks if a column has been fitted.
     * 
     * @param columnName the name of the column to check
     * @return true if the column has been fitted, false otherwise
     */
    public boolean isFitted(String columnName) {
        return encoderMaps.containsKey(columnName);
    }
    
    /**
     * Gets the number of unique values for a fitted column.
     * 
     * @param columnName the name of the column
     * @return the number of unique encoded values
     * @throws IllegalArgumentException if the column has not been fitted
     */
    public int getNumCategories(String columnName) {
        if (!encoderMaps.containsKey(columnName)) {
            throw new IllegalArgumentException("Column '" + columnName + "' has not been fitted.");
        }
        return encoderMaps.get(columnName).size();
    }
    
    /**
     * Gets all fitted column names.
     * 
     * @return a set of column names that have been fitted
     */
    public Set<String> getFittedColumns() {
        return new HashSet<>(encoderMaps.keySet());
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("LabelEncoderManager{\n");
        for (String column : encoderMaps.keySet()) {
            sb.append("  ").append(column).append(": ")
              .append(encoderMaps.get(column).size()).append(" categories\n");
        }
        sb.append("}");
        return sb.toString();
    }
}
