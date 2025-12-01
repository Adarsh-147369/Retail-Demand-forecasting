package com.retail.forecasting.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a single row of retail sales data.
 * Contains both raw data fields and derived date features.
 */
public class RetailRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Raw data fields
    private int productId;
    private LocalDate date;
    private int storeId;
    private int salesQuantity;
    private double price;
    private String promotions;
    private String seasonalityFactors;
    private String externalFactors;
    private String demandTrend;
    private String customerSegments;
    
    // Derived date features (populated by FeatureEngineer)
    private int day;
    private int month;
    private int year;
    
    // Default constructor
    public RetailRecord() {
    }
    
    // Full constructor
    public RetailRecord(int productId, LocalDate date, int storeId, int salesQuantity, 
                       double price, String promotions, String seasonalityFactors, 
                       String externalFactors, String demandTrend, String customerSegments) {
        this.productId = productId;
        this.date = date;
        this.storeId = storeId;
        this.salesQuantity = salesQuantity;
        this.price = price;
        this.promotions = promotions;
        this.seasonalityFactors = seasonalityFactors;
        this.externalFactors = externalFactors;
        this.demandTrend = demandTrend;
        this.customerSegments = customerSegments;
    }
    
    // Getters and Setters
    public int getProductId() {
        return productId;
    }
    
    public void setProductId(int productId) {
        this.productId = productId;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public int getStoreId() {
        return storeId;
    }
    
    public void setStoreId(int storeId) {
        this.storeId = storeId;
    }
    
    public int getSalesQuantity() {
        return salesQuantity;
    }
    
    public void setSalesQuantity(int salesQuantity) {
        this.salesQuantity = salesQuantity;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
    }
    
    public String getPromotions() {
        return promotions;
    }
    
    public void setPromotions(String promotions) {
        this.promotions = promotions;
    }
    
    public String getSeasonalityFactors() {
        return seasonalityFactors;
    }
    
    public void setSeasonalityFactors(String seasonalityFactors) {
        this.seasonalityFactors = seasonalityFactors;
    }
    
    public String getExternalFactors() {
        return externalFactors;
    }
    
    public void setExternalFactors(String externalFactors) {
        this.externalFactors = externalFactors;
    }
    
    public String getDemandTrend() {
        return demandTrend;
    }
    
    public void setDemandTrend(String demandTrend) {
        this.demandTrend = demandTrend;
    }
    
    public String getCustomerSegments() {
        return customerSegments;
    }
    
    public void setCustomerSegments(String customerSegments) {
        this.customerSegments = customerSegments;
    }
    
    public int getDay() {
        return day;
    }
    
    public void setDay(int day) {
        this.day = day;
    }
    
    public int getMonth() {
        return month;
    }
    
    public void setMonth(int month) {
        this.month = month;
    }
    
    public int getYear() {
        return year;
    }
    
    public void setYear(int year) {
        this.year = year;
    }
    
    @Override
    public String toString() {
        return "RetailRecord{" +
                "productId=" + productId +
                ", date=" + date +
                ", storeId=" + storeId +
                ", salesQuantity=" + salesQuantity +
                ", price=" + price +
                ", promotions='" + promotions + '\'' +
                ", seasonalityFactors='" + seasonalityFactors + '\'' +
                ", externalFactors='" + externalFactors + '\'' +
                ", demandTrend='" + demandTrend + '\'' +
                ", customerSegments='" + customerSegments + '\'' +
                ", day=" + day +
                ", month=" + month +
                ", year=" + year +
                '}';
    }
}
