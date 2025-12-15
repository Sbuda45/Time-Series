package app;

import app.controllers.MainController;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Main application entry point for Time-Series Forecasting & Anomaly Detection App
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Time-Series Forecasting & Anomaly Detection");

        // Create main controller
        MainController controller = new MainController();

        // Create root layout
        BorderPane root = new BorderPane();

        // Menu Bar
        MenuBar menuBar = new MenuBar();
        controller.menuBar = menuBar;

        // Create TabPane
        TabPane tabPane = new TabPane();
        controller.tabPane = tabPane;

        // Dataset Tab
        Tab datasetTab = createDatasetTab(controller);
        controller.datasetTab = datasetTab;

        // Visualization Tab
        Tab visualizationTab = createVisualizationTab(controller);
        controller.visualizationTab = visualizationTab;

        // Forecast Tab
        Tab forecastTab = createForecastTab(controller);
        controller.forecastTab = forecastTab;

        // Anomalies Tab
        Tab anomaliesTab = createAnomaliesTab(controller);
        controller.anomaliesTab = anomaliesTab;

        // Decomposition Tab
        Tab decompositionTab = createDecompositionTab(controller);
        controller.decompositionTab = decompositionTab;

        tabPane.getTabs().addAll(datasetTab, visualizationTab, decompositionTab, forecastTab, anomaliesTab);

        // Controls Panel (Left Sidebar)
        VBox controlsPanel = createControlsPanel(controller);
        controller.controlsPanel = controlsPanel;

        // Main layout
        HBox mainLayout = new HBox();
        mainLayout.getChildren().addAll(controlsPanel, tabPane);
        HBox.setHgrow(tabPane, Priority.ALWAYS);

        root.setTop(menuBar);
        root.setCenter(mainLayout);

        // Initialize controller
        controller.setPrimaryStage(primaryStage);
        controller.initialize();

        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private Tab createDatasetTab(MainController controller) {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        // Top panel with button and info
        HBox topPanel = new HBox(10);
        Button loadButton = new Button("Load CSV");
        loadButton.setPrefWidth(120);
        controller.loadCsvButton = loadButton;
        loadButton.setOnAction(e -> controller.loadCsv());

        Label infoLabel = new Label("No dataset loaded");
        controller.datasetInfoLabel = infoLabel;
        HBox.setHgrow(infoLabel, Priority.ALWAYS);

        topPanel.getChildren().addAll(loadButton, infoLabel);

        // Table
        TableView tableView = new TableView();
        tableView.setPrefHeight(600);
        controller.dataTable = tableView;

        content.getChildren().addAll(topPanel, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        Tab tab = new Tab("Dataset");
        tab.setContent(content);
        tab.setClosable(false);
        return tab;
    }

    private Tab createVisualizationTab(MainController controller) {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(10));
        controller.visualizationPane = pane;

        Label placeholder = new Label("Load a dataset and click 'Analyze' to visualize");
        placeholder.setStyle("-fx-font-size: 14px;");
        pane.setCenter(placeholder);

        Tab tab = new Tab("Visualization");
        tab.setContent(pane);
        tab.setClosable(false);
        return tab;
    }

    private Tab createForecastTab(MainController controller) {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(10));

        Label metricsLabel = new Label("No forecast available. Click 'Analyze' to generate forecast.");
        metricsLabel.setStyle("-fx-font-size: 12px; -fx-padding: 5px;");
        controller.forecastMetricsLabel = metricsLabel;
        pane.setTop(metricsLabel);

        controller.forecastPane = pane;

        Tab tab = new Tab("Forecast");
        tab.setContent(pane);
        tab.setClosable(false);
        return tab;
    }

    private Tab createAnomaliesTab(MainController controller) {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        Label infoLabel = new Label("No anomalies detected. Click 'Analyze' to detect anomalies.");
        infoLabel.setStyle("-fx-font-size: 12px;");
        controller.anomaliesInfoLabel = infoLabel;

        BorderPane chartPane = new BorderPane();
        controller.anomaliesPane = chartPane;

        TableView anomaliesTable = new TableView();
        anomaliesTable.setPrefHeight(200);
        controller.anomaliesTable = anomaliesTable;

        content.getChildren().addAll(infoLabel, chartPane, new Label("Anomaly Details:"), anomaliesTable);
        VBox.setVgrow(chartPane, Priority.ALWAYS);

        Tab tab = new Tab("Anomalies");
        tab.setContent(content);
        tab.setClosable(false);
        return tab;
    }

    private Tab createDecompositionTab(MainController controller) {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(10));

        Label placeholder = new Label("Load a dataset and click 'Analyze' to see decomposition");
        placeholder.setStyle("-fx-font-size: 14px;");
        pane.setCenter(placeholder);

        controller.decompositionPane = pane;

        Tab tab = new Tab("Decomposition");
        tab.setContent(pane);
        tab.setClosable(false);
        return tab;
    }

    private VBox createControlsPanel(MainController controller) {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(250);
        panel.setStyle("-fx-background-color: #f0f0f0;");

        Label titleLabel = new Label("Analysis Controls");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Forecast controls
        Label forecastLabel = new Label("Forecast Settings:");
        forecastLabel.setStyle("-fx-font-weight: bold;");
        Slider horizonSlider = new Slider(5, 100, 30);
        controller.forecastHorizonSlider = horizonSlider;
        Label horizonLabel = new Label("Forecast Horizon: 30");
        controller.forecastHorizonLabel = horizonLabel;

        ComboBox<String> modelCombo = new ComboBox<>();
        controller.modelComboBox = modelCombo;

        // Anomaly controls
        Label anomalyLabel = new Label("Anomaly Detection:");
        anomalyLabel.setStyle("-fx-font-weight: bold;");
        ComboBox<String> anomalyMethodCombo = new ComboBox<>();
        controller.anomalyMethodComboBox = anomalyMethodCombo;
        Slider sensitivitySlider = new Slider(1.0, 5.0, 1.5);
        controller.anomalySensitivitySlider = sensitivitySlider;
        Label sensitivityLabel = new Label("Sensitivity: 1.5");
        controller.anomalySensitivityLabel = sensitivityLabel;

        // Smoothing controls
        Label smoothingLabel = new Label("Smoothing:");
        smoothingLabel.setStyle("-fx-font-weight: bold;");
        HBox smoothingBox = new HBox(5);
        Spinner<Integer> windowSpinner = new Spinner<>();
        controller.smoothingWindowSpinner = windowSpinner;
        Button smoothButton = new Button("Apply");
        smoothButton.setPrefWidth(80);
        controller.smoothButton = smoothButton;

        smoothingBox.getChildren().addAll(new Label("Window:"), windowSpinner, smoothButton);

        // Analyze button
        Button analyzeButton = new Button("Run Analysis");
        analyzeButton.setPrefWidth(Double.MAX_VALUE);
        analyzeButton.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-color: #4CAF50; -fx-text-fill: white;");
        controller.analyzeButton = analyzeButton;

        panel.getChildren().addAll(
            titleLabel, new Separator(),
            forecastLabel, horizonSlider, horizonLabel, modelCombo,
            new Separator(),
            anomalyLabel, anomalyMethodCombo, sensitivitySlider, sensitivityLabel,
            new Separator(),
            smoothingLabel, smoothingBox,
            new Separator(),
            analyzeButton
        );

        return panel;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
