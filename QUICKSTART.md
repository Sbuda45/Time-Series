# Quick Start Guide

## Running the Application

### Option 1: Using Maven (Recommended)

```bash
mvn clean javafx:run
```

### Option 2: Build and Run JAR

```bash
# Build
mvn clean package

# Run (Windows)
java --module-path "/path/to/javafx/lib" --add-modules javafx.controls,javafx.fxml,javafx.swing 
     --add-exports=javafx.graphics/com.sun.javafx.scene=ALL-UNNAMED 
     -jar target/time-series-app-1.0.0.jar

# Run (Linux/Mac)
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -jar target/time-series-app-1.0.0.jar
```

### Option 3: Using JavaFX SDK

If you have JavaFX SDK installed separately:

```bash
java -p "C:\javafx-sdk-21\lib" -m app.Main
```

## Using the Application

### Step 1: Load a CSV File

1. Click **"File" → "Load CSV..."** or the **"Load CSV"** button
2. Select your CSV file (see sample.csv for format reference)
3. Wait for data to load and display

### Step 2: Configure Analysis Settings

In the left control panel:

- **Forecast Horizon**: Select number of future periods (default: 30)
- **Model Selection**: Choose forecasting model
  - Auto ARIMA (recommended)
  - ARIMA(1,1,1)
  - ARIMA(2,1,2)
  - Holt-Winters
  - Linear Trend
- **Anomaly Method**: Select detection algorithm
  - IQR (recommended for most cases)
  - Rolling Z-Score
  - Modified Z-Score
  - Three-Sigma
- **Anomaly Sensitivity**: Adjust threshold (default: 1.5)
- **Smoothing Window**: Optional - apply moving average (default: 7)

### Step 3: Run Analysis

Click **"Run Analysis"** button. This will:
- Decompose the time series
- Generate forecasts
- Detect anomalies

Processing may take a few seconds depending on dataset size.

### Step 4: View Results

Navigate through tabs:
- **Dataset**: View raw data in table
- **Visualization**: Time series chart
- **Decomposition**: Trend, seasonal, residual components
- **Forecast**: Forecasted values with confidence intervals
- **Anomalies**: Outliers highlighted on chart and listed in table

### Step 5: Export Results (Optional)

- **File → Export Forecast...**: Save forecast predictions
- **File → Export Anomalies...**: Save anomaly report
- **File → Export Report...**: Save comprehensive analysis

## CSV File Format

Your CSV file should have:

1. **Header row** with column names
2. **Date column** with one of these names:
   - date, time, timestamp, datetime, day, month, year
3. **Value column** with numeric values

### Example Format

```csv
date,value
2020-01-01,100.5
2020-01-02,102.3
2020-01-03,98.7
...
```

### Supported Date Formats

- `yyyy-MM-dd` (e.g., 2020-01-01)
- `yyyy-MM-dd HH:mm:ss` (e.g., 2020-01-01 12:00:00)
- `MM/dd/yyyy`
- `dd/MM/yyyy`
- And other common formats

## Tips

1. **Large datasets**: The app can handle datasets with hundreds of points efficiently
2. **Missing values**: The app automatically handles and cleans missing values
3. **Anomaly detection**: Adjust sensitivity based on your data characteristics
4. **Forecast horizon**: Longer horizons have wider confidence intervals
5. **Seasonal data**: Ensure you have at least 2-3 seasonal cycles for accurate Holt-Winters forecasting

## Troubleshooting

### "Insufficient data" error
- Ensure you have at least 10-20 data points
- For Holt-Winters, need at least 2 seasonal periods

### "Could not detect date and value columns"
- Check that your CSV has headers
- Ensure column names contain keywords like "date", "value", "sales", etc.

### Charts not displaying
- Ensure JavaFX is properly installed
- Check that XChart library is included in classpath

### Slow performance
- Large datasets (>1000 points) may take longer
- Try reducing forecast horizon
- Apply smoothing to reduce noise

## Sample Data

A sample CSV file is included at `src/main/resources/sample.csv` for testing.
