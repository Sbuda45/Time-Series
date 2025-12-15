# Time-Series Forecasting & Anomaly Detection Desktop App

A comprehensive JavaFX desktop application for time-series analysis, forecasting, and anomaly detection. This app allows users to upload CSV time-series datasets and automatically:

- ✔ Clean and preprocess data
- ✔ Visualize the time series
- ✔ Decompose into trend + seasonality
- ✔ Forecast future values (ARIMA / Holt-Winters)
- ✔ Detect anomalies using multiple methods
- ✔ Export results

**No paid APIs required - everything runs locally!**

## 🎯 Features

### Data Processing
- CSV file loading with automatic date/value column detection
- Missing value handling and data cleaning
- Moving average and exponential smoothing
- Data normalization

### Time Series Analysis
- **Decomposition**: Separate time series into trend, seasonal, and residual components
- **Visualization**: Interactive charts using XChart library

### Forecasting Models
- **ARIMA**: Auto ARIMA and manual parameter selection
- **Holt-Winters**: Exponential triple smoothing (additive)
- **Linear Trend**: Simple baseline forecasting

### Anomaly Detection
- **IQR Method**: Interquartile Range based detection
- **Rolling Z-Score**: Statistical outlier detection with rolling window
- **Modified Z-Score**: Robust to outliers using Median Absolute Deviation
- **Three-Sigma Rule**: Statistical process control

### Export Functionality
- Export forecast results to CSV
- Export anomaly reports
- Export comprehensive analysis reports

## 🔧 Tech Stack

| Component | Technology |
|-----------|-----------|
| UI | JavaFX 21 |
| Forecasting Models | Smile (ARIMA) |
| Charts | XChart 3.8.7 |
| CSV Handling | Apache Commons CSV |
| Statistics | Smile Stats + Commons Math |

All libraries are 100% free and open-source.

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## 🚀 Getting Started

### 1. Clone and Build

```bash
# Clone the repository
git clone <repository-url>
cd Time-Series

# Build the project
mvn clean compile

# Run the application
mvn javafx:run
```

### 2. Package as Executable JAR

```bash
mvn clean package
```

This will create an executable JAR in the `target` directory:
```
target/time-series-app-1.0.0.jar
```

### 3. Run the Application

```bash
java --module-path "/path/to/javafx/lib" --add-modules javafx.controls,javafx.fxml,javafx.swing 
     --add-exports=javafx.graphics/com.sun.javafx.scene=ALL-UNNAMED 
     -jar target/time-series-app-1.0.0.jar
```

Or use the JavaFX Maven plugin:
```bash
mvn javafx:run
```

## 📖 Usage Guide

### Loading a Dataset

1. Click **"File" → "Load CSV..."** or use the **"Load CSV"** button
2. Select your CSV file
3. The app automatically detects:
   - Date column (searches for: date, time, timestamp, datetime, etc.)
   - Value column (searches for: value, price, sales, amount, etc.)

**CSV Format Requirements:**
- First row should contain column headers
- Date column should be in format: `yyyy-MM-dd` or `yyyy-MM-dd HH:mm:ss`
- Value column should contain numeric values

**Sample CSV format:**
```csv
date,value
2020-01-01,100.5
2020-01-02,102.3
2020-01-03,98.7
...
```

### Running Analysis

1. **Load your dataset** (see above)
2. **Configure settings** in the left control panel:
   - **Forecast Horizon**: Number of future periods to forecast (5-100)
   - **Model Selection**: Choose forecasting model
   - **Anomaly Method**: Select anomaly detection algorithm
   - **Anomaly Sensitivity**: Adjust detection threshold (1.0-5.0)
   - **Smoothing Window**: Apply moving average smoothing
3. Click **"Run Analysis"** to perform:
   - Time series decomposition
   - Forecast generation
   - Anomaly detection

### Viewing Results

Navigate through tabs to view different analyses:

- **Dataset**: Raw data preview in table format
- **Visualization**: Time series chart
- **Decomposition**: Trend, seasonal, and residual components
- **Forecast**: Forecasted values with confidence intervals
- **Anomalies**: Detected outliers highlighted on chart and listed in table

### Exporting Results

- **File → Export Forecast...**: Export forecast predictions to CSV
- **File → Export Anomalies...**: Export anomaly report to CSV
- **File → Export Report...**: Export comprehensive analysis report

## Results Images
### Main Menu
![Normal](doc/Image_1.png)

### Visualization
![Normal](doc/Image_2.png)

### Decomposition
![Normal](doc/Image_3.png)

### Forecast
![Normal](doc/Image_4.png)

### Anomalies
![Normal](doc/Image_5.png)

## 🏗️ Project Structure

```
time-series-app/
├── src/main/java/
│   ├── app/
│   │   ├── Main.java                    # Application entry point
│   │   ├── controllers/
│   │   │   └── MainController.java      # UI controller
│   │   ├── models/
│   │   │   ├── DataPoint.java           # Single data point
│   │   │   ├── TimeSeries.java          # Time series dataset
│   │   │   ├── ForecastResult.java      # Forecast results
│   │   │   ├── AnomalyResult.java       # Anomaly detection results
│   │   │   └── DecompositionResult.java # Decomposition results
│   │   ├── services/
│   │   │   ├── CsvService.java          # CSV loading/export
│   │   │   ├── PreprocessingService.java # Data cleaning/smoothing
│   │   │   ├── DecompositionService.java # Trend/seasonality extraction
│   │   │   ├── ForecastService.java     # Forecasting models
│   │   │   └── AnomalyService.java      # Anomaly detection
│   │   └── utils/
│   │       ├── ChartUtil.java           # Chart generation
│   │       └── ExportUtil.java          # Export utilities
│   └── resources/
│       └── sample.csv                   # Sample dataset
├── pom.xml                              # Maven configuration
└── README.md                            # This file
```

## 🧮 Model Details

### ARIMA (Auto-Regressive Integrated Moving Average)
- Automatically selects optimal (p,d,q) parameters
- Supports manual parameter specification
- Provides 95% confidence intervals

### Holt-Winters (Exponential Triple Smoothing)
- Additive seasonal decomposition
- Suitable for data with trend and seasonality
- Requires at least 2 seasonal periods of data

### Anomaly Detection Methods

1. **IQR (Interquartile Range)**
   - Flags values outside Q1 - 1.5×IQR to Q3 + 1.5×IQR
   - Adjustable multiplier for sensitivity

2. **Rolling Z-Score**
   - Uses rolling window to calculate mean and standard deviation
   - Flags values with |z-score| > threshold

3. **Modified Z-Score**
   - Uses Median Absolute Deviation (MAD) instead of standard deviation
   - More robust to outliers

4. **Three-Sigma Rule**
   - Flags values outside ±3 standard deviations from mean
   - Classic statistical process control method

## 📊 Metrics

Forecast accuracy metrics:
- **RMSE**: Root Mean Squared Error
- **MAE**: Mean Absolute Error
- **MAPE**: Mean Absolute Percentage Error

## 🎓 Skills Demonstrated

This project showcases:

- **Data Science**: Forecasting (ARIMA, ETS), trend analysis, outlier detection, data cleaning
- **Software Engineering**: Modular architecture, MVC pattern, threading, JavaFX dashboards
- **Time-Series Analysis**: Decomposition, smoothing, statistical methods
- OCI Data Science Professional
- OCI Data Platform Foundation
- Statistical Process Control
- Algorithm design and data pipelines

## 📝 License

This project is open-source and available for educational use.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📧 Contact

For questions or issues, please open an issue on GitHub.

---

**Note**: This application runs entirely locally - no internet connection or paid APIs required!
