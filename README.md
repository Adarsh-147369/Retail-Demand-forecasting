# Retail Demand Forecasting System

A lightweight Java-based web application for retail demand forecasting using machine learning. This system uses the Smile ML library for gradient boosting regression to predict product demand over the next 7 days.

## Features

- **CSV Data Upload**: Upload historical retail sales data in CSV format
- **Model Training**: Train gradient boosting regression models on uploaded data
- **Demand Forecasting**: Generate 7-day demand predictions for specific products
- **Interactive Visualization**: View predictions with Chart.js line charts
- **Model Persistence**: Automatically save and load trained models
- **Lightweight Architecture**: Built with Javalin (no Spring Boot overhead)

## Technology Stack

- **Java**: 17 or higher
- **Web Framework**: Javalin 5.x (lightweight, embedded Jetty server)
- **ML Library**: Smile 3.x (Statistical Machine Intelligence and Learning Engine)
- **Template Engine**: Thymeleaf
- **Data Processing**: Apache Commons CSV
- **JSON**: Jackson (with JSR310 for Java 8 date/time support)
- **Charting**: Chart.js (client-side)
- **Build Tool**: Maven

## Project Structure

```
retail-forecasting/
├── src/
│   ├── main/
│   │   ├── java/com/retail/forecasting/
│   │   │   ├── Main.java                          # Application entry point
│   │   │   ├── web/                               # HTTP handlers
│   │   │   │   ├── HomeHandler.java
│   │   │   │   ├── UploadHandler.java
│   │   │   │   ├── TrainHandler.java
│   │   │   │   └── PredictHandler.java
│   │   │   ├── service/                           # Business logic
│   │   │   │   ├── DataProcessingService.java
│   │   │   │   ├── ModelService.java
│   │   │   │   └── PredictionService.java
│   │   │   ├── model/                             # Data models & ML utilities
│   │   │   │   ├── FeatureEngineer.java
│   │   │   │   ├── LabelEncoderManager.java
│   │   │   │   ├── ModelPersistence.java
│   │   │   │   ├── RetailRecord.java
│   │   │   │   ├── PredictionResult.java
│   │   │   │   └── TrainingResult.java
│   │   │   └── exception/                         # Custom exceptions
│   │   │       ├── ForecastingException.java
│   │   │       ├── ValidationException.java
│   │   │       ├── ModelNotFoundException.java
│   │   │       └── DataProcessingException.java
│   │   └── resources/
│   │       ├── templates/
│   │       │   └── index.html                     # Main UI template
│   │       └── public/
│   │           ├── script.js                      # Client-side JavaScript
│   │           └── css/
│   │               └── styles.css                 # Styling
│   └── test/
│       └── java/com/retail/forecasting/           # Unit tests
├── retail_data.csv                                # Sample data
├── pom.xml                                        # Maven configuration
└── README.md
```

## Prerequisites

- **Java Development Kit (JDK)**: Version 17 or higher
- **Maven**: Version 3.6 or higher
- **JAVA_HOME**: Environment variable must be set

### Setting JAVA_HOME (Windows)

**Temporary (current session only):**
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
```

**Permanent:**
```powershell
[System.Environment]::SetEnvironmentVariable('JAVA_HOME', 'C:\Program Files\Java\jdk-17', 'Machine')
```

## Installation & Setup

### 1. Clone or Download the Project

```bash
git clone <repository-url>
cd retail-forecasting
```

### 2. Build the Project
```bash

$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"

```
```bash

mvn clean package
```

This creates an executable JAR file at:
```
target/retail-forecasting-1.0.0-jar-with-dependencies.jar
```

### 3. Run the Application

```bash
java -jar target/retail-forecasting-1.0.0-jar-with-dependencies.jar
```

The application will start on **http://localhost:8080**

## Usage

### 1. Upload Data

1. Open your browser and navigate to http://localhost:8080
2. Click "Choose File" and select a CSV file with the following columns:
   - `Product_ID`: Integer product identifier
   - `Date`: Date in format `dd-MM-yyyy` (e.g., "03-01-2024")
   - `Store_ID`: Integer store identifier
   - `Sales Quantity`: Integer sales quantity (target variable)
   - `Price`: Decimal price
   - `Promotions`: Categorical (e.g., "Yes", "No")
   - `Seasonality Factors`: Categorical (e.g., "Holiday", "Festival", "None")
   - `External Factors`: Categorical (e.g., "Weather", "Economic Indicator", "Competitor Pricing")
   - `Demand Trend`: Categorical (e.g., "Increasing", "Stable", "Decreasing")
   - `Customer Segments`: Categorical (e.g., "Premium", "Regular", "Budget")

3. Click "Upload CSV" to preview the first 10 rows

### 2. Train Model

1. After uploading data, click "Train Model"
2. The system will:
   - Extract date features (day, month, year)
   - Encode categorical variables
   - Split data 80/20 for training/testing
   - Train a gradient boosting model (100 trees, max depth 6)
   - Save the model and encoders to disk

3. Training completion message will display with metrics

### 3. Generate Predictions

1. Enter a Product ID in the input field
2. Click "Predict Next 7 Days Demand"
3. View results in:
   - **Table**: Shows date and predicted demand for each day
   - **Chart**: Interactive line chart visualization

### 4. Model Persistence

- Trained models are automatically saved to:
  - `model.ser` - Serialized Smile ML model
  - `encoders.ser` - Serialized label encoders
- On application restart, the model loads automatically if files exist

## Sample Data

The project includes `retail_data.csv` with sample retail sales data. Use this to test the application.

## API Endpoints

| Method | Endpoint   | Description                          |
|--------|-----------|--------------------------------------|
| GET    | `/`       | Main page (HTML)                     |
| POST   | `/upload` | Upload CSV file                      |
| POST   | `/train`  | Train model on uploaded data         |
| POST   | `/predict`| Generate predictions for a product   |

## Model Configuration

The gradient boosting model uses these parameters (matching Python XGBoost):

- **Number of Trees**: 100
- **Max Depth**: 6
- **Learning Rate**: 0.1
- **Subsample**: 0.7
- **Max Nodes**: 100
- **Node Size**: 5

## Testing

Run unit tests:

```bash
mvn test
```

Run tests with coverage:

```bash
mvn test jacoco:report
```

## Development

### Running in Development Mode

```bash
mvn compile exec:java -Dexec.mainClass="com.retail.forecasting.Main"
```

### Hot Reload

For development with hot reload, consider using:
- JRebel
- Spring Boot DevTools (if migrating to Spring Boot)
- Manual restart after changes

## Troubleshooting

### Issue: "JAVA_HOME not defined correctly"

**Solution**: Set JAVA_HOME environment variable (see Prerequisites section)

### Issue: "Port 8080 already in use"

**Solution**: Stop other applications using port 8080 or change the port in `Main.java`:

```java
Javalin app = Javalin.create(config -> {
    // ... config
}).start(8081); // Change port here
```

### Issue: "Could not delete multipart tmp files"

**Solution**: This is a warning from Jetty and doesn't affect functionality. Files are cleaned up eventually.

### Issue: Model predictions seem inaccurate

**Solution**: 
- Ensure training data has sufficient records (recommended: 1000+)
- Check data quality (no missing values, correct date format)
- Verify categorical values are consistent
- Consider retraining with more data

## Performance Considerations

- **Startup Time**: ~2 seconds (vs 5-10s for Spring Boot)
- **JAR Size**: ~15MB (vs 50MB+ for Spring Boot)
- **Memory**: Recommended 512MB heap for typical datasets
- **CSV Size**: Supports up to 100,000 rows efficiently

## Comparison with Spring Boot Version

| Feature | This (Javalin) | Spring Boot |
|---------|---------------|-------------|
| Startup Time | ~2 seconds | 5-10 seconds |
| JAR Size | ~15MB | 50MB+ |
| Dependencies | Minimal | Many |
| Configuration | Simple | Complex |
| Learning Curve | Low | Medium-High |
| Dependency Injection | Manual | Automatic |



## Support

For issues, questions, or suggestions:
- Open an issue on GitHub
- Contact: adarshreddy532@gmail.com


**Built with ❤️ using Java and Smile ML**
