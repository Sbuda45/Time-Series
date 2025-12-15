package app.controllers;

import app.models.*;
import app.services.*;
import app.utils.ChartUtil;
import app.utils.ExportUtil;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.embed.swing.SwingNode;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.io.File;
import java.time.format.DateTimeFormatter;

/**
 * Main controller for the Time-Series application
 */
public class MainController {
    
    private TimeSeries currentTimeSeries;
    private ForecastResult currentForecast;
    private AnomalyResult currentAnomalies;
    private DecompositionResult currentDecomposition;

    // Services
    private final CsvService csvService = new CsvService();
    private final PreprocessingService preprocessingService = new PreprocessingService();
    private final ForecastService forecastService = new ForecastService();
    private final AnomalyService anomalyService = new AnomalyService();
    private final DecompositionService decompositionService = new DecompositionService();

    // UI Components (will be injected by the view)
    private javafx.stage.Stage primaryStage;
    public MenuBar menuBar;
    public TabPane tabPane;
    public Tab datasetTab;
    public Tab visualizationTab;
    public Tab forecastTab;
    public Tab anomaliesTab;
    public Tab decompositionTab;

    // Dataset Tab
    public TableView<DataPoint> dataTable;
    public Label datasetInfoLabel;
    public Button loadCsvButton;

    // Controls Panel
    public VBox controlsPanel;
    public Slider forecastHorizonSlider;
    public Label forecastHorizonLabel;
    public ComboBox<String> modelComboBox;
    public ComboBox<String> anomalyMethodComboBox;
    public Slider anomalySensitivitySlider;
    public Label anomalySensitivityLabel;
    public Button smoothButton;
    public Spinner<Integer> smoothingWindowSpinner;
    public Button analyzeButton;

    // Visualization Tab
    public BorderPane visualizationPane;

    // Forecast Tab
    public BorderPane forecastPane;
    public Label forecastMetricsLabel;

    // Anomalies Tab
    public BorderPane anomaliesPane;
    public TableView<AnomalyResult.AnomalyPoint> anomaliesTable;
    public Label anomaliesInfoLabel;

    // Decomposition Tab
    public BorderPane decompositionPane;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void setPrimaryStage(javafx.stage.Stage stage) {
        this.primaryStage = stage;
    }

    public void initialize() {
        setupMenuBar();
        setupControls();
        setupTable();
        setupAnomaliesTable();
    }

    private void setupMenuBar() {
        Menu fileMenu = new Menu("File");
        
        MenuItem loadItem = new MenuItem("Load CSV...");
        loadItem.setOnAction(e -> loadCsv());
        
        MenuItem exportForecastItem = new MenuItem("Export Forecast...");
        exportForecastItem.setOnAction(e -> exportForecast());
        
        MenuItem exportAnomaliesItem = new MenuItem("Export Anomalies...");
        exportAnomaliesItem.setOnAction(e -> exportAnomalies());
        
        MenuItem exportReportItem = new MenuItem("Export Report...");
        exportReportItem.setOnAction(e -> exportReport());
        
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> Platform.exit());
        
        fileMenu.getItems().addAll(loadItem, new SeparatorMenuItem(), 
            exportForecastItem, exportAnomaliesItem, exportReportItem, 
            new SeparatorMenuItem(), exitItem);
        
        menuBar.getMenus().add(fileMenu);
    }

    private void setupControls() {
        // Forecast horizon slider
        forecastHorizonSlider.setMin(5);
        forecastHorizonSlider.setMax(100);
        forecastHorizonSlider.setValue(30);
        forecastHorizonSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            forecastHorizonLabel.setText("Forecast Horizon: " + newVal.intValue());
        });
        forecastHorizonLabel.setText("Forecast Horizon: " + (int) forecastHorizonSlider.getValue());

        // Model selection
        modelComboBox.setItems(FXCollections.observableArrayList(
            "Auto ARIMA", "ARIMA(1,1,1)", "ARIMA(2,1,2)", "Holt-Winters", "Linear Trend"
        ));
        modelComboBox.setValue("Auto ARIMA");

        // Anomaly detection method
        anomalyMethodComboBox.setItems(FXCollections.observableArrayList(
            "IQR", "Rolling Z-Score", "Modified Z-Score", "Three-Sigma"
        ));
        anomalyMethodComboBox.setValue("IQR");

        // Anomaly sensitivity
        anomalySensitivitySlider.setMin(1.0);
        anomalySensitivitySlider.setMax(5.0);
        anomalySensitivitySlider.setValue(1.5);
        anomalySensitivitySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            anomalySensitivityLabel.setText("Sensitivity: " + String.format("%.1f", newVal));
        });
        anomalySensitivityLabel.setText("Sensitivity: 1.5");

        // Smoothing
        smoothingWindowSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(3, 50, 7));

        smoothButton.setOnAction(e -> applySmoothing());
        analyzeButton.setOnAction(e -> performAnalysis());
    }

    private void setupTable() {
        TableColumn<DataPoint, String> dateColumn = new TableColumn<>("Date");
        dateColumn.setCellValueFactory(param -> {
            return new javafx.beans.property.SimpleStringProperty(
                param.getValue().getTimestamp().format(DATE_FORMATTER));
        });

        TableColumn<DataPoint, Double> valueColumn = new TableColumn<>("Value");
        valueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        valueColumn.setCellFactory(col -> new TableCell<DataPoint, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f", item));
                }
            }
        });

        dataTable.getColumns().addAll(dateColumn, valueColumn);
    }

    private void setupAnomaliesTable() {
        TableColumn<AnomalyResult.AnomalyPoint, String> dateColumn = new TableColumn<>("Date");
        dateColumn.setCellValueFactory(param -> {
            return new javafx.beans.property.SimpleStringProperty(
                param.getValue().getTimestamp().format(DATE_FORMATTER));
        });

        TableColumn<AnomalyResult.AnomalyPoint, Double> valueColumn = new TableColumn<>("Value");
        valueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        valueColumn.setCellFactory(col -> new TableCell<AnomalyResult.AnomalyPoint, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f", item));
                }
            }
        });

        TableColumn<AnomalyResult.AnomalyPoint, Double> zScoreColumn = new TableColumn<>("Z-Score");
        zScoreColumn.setCellValueFactory(new PropertyValueFactory<>("zScore"));
        zScoreColumn.setCellFactory(col -> new TableCell<AnomalyResult.AnomalyPoint, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f", item));
                }
            }
        });

        TableColumn<AnomalyResult.AnomalyPoint, String> reasonColumn = new TableColumn<>("Reason");
        reasonColumn.setCellValueFactory(new PropertyValueFactory<>("reason"));

        anomaliesTable.getColumns().addAll(dateColumn, valueColumn, zScoreColumn, reasonColumn);
    }

    public void loadCsv() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Select CSV File");
        fileChooser.getExtensionFilters().add(
            new javafx.stage.FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        
        javafx.stage.Window window = primaryStage != null ? primaryStage : 
            (tabPane != null && tabPane.getScene() != null ? tabPane.getScene().getWindow() : null);
        File file = fileChooser.showOpenDialog(window);
        if (file != null) {
            Task<TimeSeries> loadTask = new Task<TimeSeries>() {
                @Override
                protected TimeSeries call() throws Exception {
                    updateMessage("Loading CSV file...");
                    TimeSeries ts = csvService.loadCsv(file);
                    updateMessage("Cleaning data...");
                    return preprocessingService.cleanData(ts);
                }
            };

            loadTask.setOnSucceeded(e -> {
                currentTimeSeries = loadTask.getValue();
                updateDatasetDisplay();
                showAlert("Success", "CSV loaded successfully!\n" + 
                    "Points: " + currentTimeSeries.size(), Alert.AlertType.INFORMATION);
            });

            loadTask.setOnFailed(e -> {
                showAlert("Error", "Failed to load CSV: " + loadTask.getException().getMessage(), 
                    Alert.AlertType.ERROR);
            });

            new Thread(loadTask).start();
        }
    }

    private void updateDatasetDisplay() {
        if (currentTimeSeries == null) return;

        ObservableList<DataPoint> data = FXCollections.observableArrayList(currentTimeSeries.getDataPoints());
        dataTable.setItems(data);

        datasetInfoLabel.setText(String.format(
            "Dataset: %s | Points: %d | Date Column: %s | Value Column: %s",
            currentTimeSeries.getName(),
            currentTimeSeries.size(),
            currentTimeSeries.getDateColumn(),
            currentTimeSeries.getValueColumn()
        ));

        // Update visualization
        SwingNode chartNode = ChartUtil.createTimeSeriesChart(currentTimeSeries, "Time Series Data");
        visualizationPane.setCenter(chartNode);
    }

    private void applySmoothing() {
        if (currentTimeSeries == null) {
            showAlert("Warning", "Please load a dataset first", Alert.AlertType.WARNING);
            return;
        }

        int window = smoothingWindowSpinner.getValue();
        currentTimeSeries = preprocessingService.movingAverage(currentTimeSeries, window);
        updateDatasetDisplay();
        showAlert("Success", "Applied moving average smoothing (window=" + window + ")", 
            Alert.AlertType.INFORMATION);
    }

    private void performAnalysis() {
        if (currentTimeSeries == null) {
            showAlert("Warning", "Please load a dataset first", Alert.AlertType.WARNING);
            return;
        }

        Task<Void> analysisTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                updateMessage("Analyzing time series...");

                // Decomposition
                updateMessage("Decomposing time series...");
                int seasonalPeriod = Math.min(12, currentTimeSeries.size() / 4);
                if (seasonalPeriod < 2) seasonalPeriod = 2;
                currentDecomposition = decompositionService.decompose(currentTimeSeries, seasonalPeriod);

                // Forecast
                updateMessage("Generating forecast...");
                int horizon = (int) forecastHorizonSlider.getValue();
                String model = modelComboBox.getValue();
                if ("Auto ARIMA".equals(model)) {
                    currentForecast = forecastService.forecastAutoARIMA(currentTimeSeries, horizon);
                } else if ("ARIMA(1,1,1)".equals(model)) {
                    currentForecast = forecastService.forecastARIMA(currentTimeSeries, horizon, 1, 1, 1);
                } else if ("ARIMA(2,1,2)".equals(model)) {
                    currentForecast = forecastService.forecastARIMA(currentTimeSeries, horizon, 2, 1, 2);
                } else if ("Holt-Winters".equals(model)) {
                    currentForecast = forecastService.forecastHoltWinters(
                        currentTimeSeries, horizon, seasonalPeriod, false);
                } else {
                    currentForecast = forecastService.forecastLinear(currentTimeSeries, horizon);
                }

                // Anomaly detection
                updateMessage("Detecting anomalies...");
                String anomalyMethod = anomalyMethodComboBox.getValue();
                double sensitivity = anomalySensitivitySlider.getValue();
                if ("IQR".equals(anomalyMethod)) {
                    currentAnomalies = anomalyService.detectAnomaliesIQR(currentTimeSeries, sensitivity);
                } else if ("Rolling Z-Score".equals(anomalyMethod)) {
                    currentAnomalies = anomalyService.detectAnomaliesZScore(
                        currentTimeSeries, (int) sensitivity * 10, sensitivity * 2);
                } else if ("Modified Z-Score".equals(anomalyMethod)) {
                    currentAnomalies = anomalyService.detectAnomaliesModifiedZScore(
                        currentTimeSeries, sensitivity * 2);
                } else {
                    currentAnomalies = anomalyService.detectAnomaliesThreeSigma(currentTimeSeries);
                }

                return null;
            }
        };

        analysisTask.setOnSucceeded(e -> {
            updateForecastDisplay();
            updateAnomaliesDisplay();
            updateDecompositionDisplay();
            showAlert("Success", "Analysis completed!", Alert.AlertType.INFORMATION);
        });

        analysisTask.setOnFailed(e -> {
            showAlert("Error", "Analysis failed: " + analysisTask.getException().getMessage(), 
                Alert.AlertType.ERROR);
        });

        new Thread(analysisTask).start();
    }

    private void updateForecastDisplay() {
        if (currentForecast == null || currentTimeSeries == null) return;

        SwingNode chartNode = ChartUtil.createForecastChart(currentTimeSeries, currentForecast);
        forecastPane.setCenter(chartNode);

        forecastMetricsLabel.setText(String.format(
            "Model: %s | RMSE: %.4f | MAE: %.4f | MAPE: %.2f%%",
            currentForecast.getModelName(),
            currentForecast.getRmse(),
            currentForecast.getMae(),
            currentForecast.getMape()
        ));
    }

    private void updateAnomaliesDisplay() {
        if (currentAnomalies == null || currentTimeSeries == null) return;

        SwingNode chartNode = ChartUtil.createAnomalyChart(currentTimeSeries, currentAnomalies);
        anomaliesPane.setCenter(chartNode);

        ObservableList<AnomalyResult.AnomalyPoint> anomalies = 
            FXCollections.observableArrayList(currentAnomalies.getAnomalies());
        anomaliesTable.setItems(anomalies);

        anomaliesInfoLabel.setText(String.format(
            "Method: %s | Total Anomalies: %d",
            currentAnomalies.getMethodName(),
            currentAnomalies.getAnomalyCount()
        ));
    }

    private void updateDecompositionDisplay() {
        if (currentDecomposition == null) return;

        SwingNode chartNode = ChartUtil.createDecompositionChart(currentDecomposition);
        decompositionPane.setCenter(chartNode);
    }

    private void exportForecast() {
        if (currentForecast == null) {
            showAlert("Warning", "No forecast data available", Alert.AlertType.WARNING);
            return;
        }

        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Export Forecast");
        fileChooser.getExtensionFilters().add(
            new javafx.stage.FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        
        javafx.stage.Window window = primaryStage != null ? primaryStage : 
            (tabPane != null && tabPane.getScene() != null ? tabPane.getScene().getWindow() : null);
        File file = fileChooser.showSaveDialog(window);
        if (file != null) {
            try {
                ExportUtil.exportForecastToCsv(currentForecast, file.getAbsolutePath());
                showAlert("Success", "Forecast exported successfully", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                showAlert("Error", "Export failed: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void exportAnomalies() {
        if (currentAnomalies == null) {
            showAlert("Warning", "No anomaly data available", Alert.AlertType.WARNING);
            return;
        }

        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Export Anomalies");
        fileChooser.getExtensionFilters().add(
            new javafx.stage.FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        
        javafx.stage.Window window = primaryStage != null ? primaryStage : 
            (tabPane != null && tabPane.getScene() != null ? tabPane.getScene().getWindow() : null);
        File file = fileChooser.showSaveDialog(window);
        if (file != null) {
            try {
                ExportUtil.exportAnomaliesToCsv(currentAnomalies, file.getAbsolutePath());
                showAlert("Success", "Anomalies exported successfully", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                showAlert("Error", "Export failed: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void exportReport() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Export Report");
        fileChooser.getExtensionFilters().add(
            new javafx.stage.FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        
        javafx.stage.Window window = primaryStage != null ? primaryStage : 
            (tabPane != null && tabPane.getScene() != null ? tabPane.getScene().getWindow() : null);
        File file = fileChooser.showSaveDialog(window);
        if (file != null) {
            try {
                ExportUtil.exportReport(currentTimeSeries, currentForecast, currentAnomalies, 
                    file.getAbsolutePath());
                showAlert("Success", "Report exported successfully", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                showAlert("Error", "Export failed: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
