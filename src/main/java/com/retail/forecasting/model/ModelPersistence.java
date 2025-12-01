package com.retail.forecasting.model;

import smile.regression.GradientTreeBoost;

import java.io.*;

/**
 * Utility class for persisting and loading machine learning models and encoders.
 * Handles serialization and deserialization of GradientTreeBoost models and LabelEncoderManager instances.
 */
public class ModelPersistence {
    
    // Default file paths for model artifacts
    private static final String DEFAULT_MODEL_PATH = "./model.ser";
    private static final String DEFAULT_ENCODERS_PATH = "./encoders.ser";
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private ModelPersistence() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    /**
     * Saves a trained GradientTreeBoost model to disk using Java serialization.
     * Uses the default model path "./model.ser".
     * 
     * @param model the trained GradientTreeBoost model to save
     * @throws IOException if an I/O error occurs during serialization
     * @throws IllegalArgumentException if model is null
     */
    public static void saveModel(GradientTreeBoost model) throws IOException {
        saveModel(model, DEFAULT_MODEL_PATH);
    }
    
    /**
     * Saves a trained GradientTreeBoost model to disk using Java serialization.
     * 
     * @param model the trained GradientTreeBoost model to save
     * @param path the file path where the model should be saved
     * @throws IOException if an I/O error occurs during serialization
     * @throws IllegalArgumentException if model is null or path is invalid
     */
    public static void saveModel(GradientTreeBoost model, String path) throws IOException {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }
        
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(model);
        }
    }
    
    /**
     * Loads a GradientTreeBoost model from disk using Java deserialization.
     * Uses the default model path "./model.ser".
     * 
     * @return the deserialized GradientTreeBoost model
     * @throws IOException if an I/O error occurs during deserialization
     * @throws ClassNotFoundException if the GradientTreeBoost class cannot be found
     */
    public static GradientTreeBoost loadModel() throws IOException, ClassNotFoundException {
        return loadModel(DEFAULT_MODEL_PATH);
    }
    
    /**
     * Loads a GradientTreeBoost model from disk using Java deserialization.
     * 
     * @param path the file path from which to load the model
     * @return the deserialized GradientTreeBoost model
     * @throws IOException if an I/O error occurs during deserialization
     * @throws ClassNotFoundException if the GradientTreeBoost class cannot be found
     * @throws IllegalArgumentException if path is invalid
     */
    public static GradientTreeBoost loadModel(String path) throws IOException, ClassNotFoundException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            return (GradientTreeBoost) ois.readObject();
        }
    }
    
    /**
     * Saves a LabelEncoderManager to disk using Java serialization.
     * Uses the default encoders path "./encoders.ser".
     * 
     * @param encoders the LabelEncoderManager to save
     * @throws IOException if an I/O error occurs during serialization
     * @throws IllegalArgumentException if encoders is null
     */
    public static void saveEncoders(LabelEncoderManager encoders) throws IOException {
        saveEncoders(encoders, DEFAULT_ENCODERS_PATH);
    }
    
    /**
     * Saves a LabelEncoderManager to disk using Java serialization.
     * 
     * @param encoders the LabelEncoderManager to save
     * @param path the file path where the encoders should be saved
     * @throws IOException if an I/O error occurs during serialization
     * @throws IllegalArgumentException if encoders is null or path is invalid
     */
    public static void saveEncoders(LabelEncoderManager encoders, String path) throws IOException {
        if (encoders == null) {
            throw new IllegalArgumentException("Encoders cannot be null");
        }
        
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(encoders);
        }
    }
    
    /**
     * Loads a LabelEncoderManager from disk using Java deserialization.
     * Uses the default encoders path "./encoders.ser".
     * 
     * @return the deserialized LabelEncoderManager
     * @throws IOException if an I/O error occurs during deserialization
     * @throws ClassNotFoundException if the LabelEncoderManager class cannot be found
     */
    public static LabelEncoderManager loadEncoders() throws IOException, ClassNotFoundException {
        return loadEncoders(DEFAULT_ENCODERS_PATH);
    }
    
    /**
     * Loads a LabelEncoderManager from disk using Java deserialization.
     * 
     * @param path the file path from which to load the encoders
     * @return the deserialized LabelEncoderManager
     * @throws IOException if an I/O error occurs during deserialization
     * @throws ClassNotFoundException if the LabelEncoderManager class cannot be found
     * @throws IllegalArgumentException if path is invalid
     */
    public static LabelEncoderManager loadEncoders(String path) throws IOException, ClassNotFoundException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            return (LabelEncoderManager) ois.readObject();
        }
    }
    
    /**
     * Checks if a model file exists at the default path.
     * 
     * @return true if the model file exists, false otherwise
     */
    public static boolean modelExists() {
        return modelExists(DEFAULT_MODEL_PATH);
    }
    
    /**
     * Checks if a model file exists at the specified path.
     * 
     * @param path the file path to check
     * @return true if the model file exists, false otherwise
     */
    public static boolean modelExists(String path) {
        if (path == null || path.trim().isEmpty()) {
            return false;
        }
        File file = new File(path);
        return file.exists() && file.isFile();
    }
    
    /**
     * Checks if an encoders file exists at the default path.
     * 
     * @return true if the encoders file exists, false otherwise
     */
    public static boolean encodersExist() {
        return encodersExist(DEFAULT_ENCODERS_PATH);
    }
    
    /**
     * Checks if an encoders file exists at the specified path.
     * 
     * @param path the file path to check
     * @return true if the encoders file exists, false otherwise
     */
    public static boolean encodersExist(String path) {
        if (path == null || path.trim().isEmpty()) {
            return false;
        }
        File file = new File(path);
        return file.exists() && file.isFile();
    }
    
    /**
     * Gets the default model file path.
     * 
     * @return the default model path
     */
    public static String getDefaultModelPath() {
        return DEFAULT_MODEL_PATH;
    }
    
    /**
     * Gets the default encoders file path.
     * 
     * @return the default encoders path
     */
    public static String getDefaultEncodersPath() {
        return DEFAULT_ENCODERS_PATH;
    }
}
