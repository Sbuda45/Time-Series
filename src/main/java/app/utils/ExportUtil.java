package app.utils;

import app.models.*;
import app.services.CsvService;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for exporting results to various formats
 */
public class ExportUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Export forecast results to CSV
     */
    public static void exportForecastToCsv(ForecastResult forecast, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(writer, 
                 CSVFormat.DEFAULT.withHeader("Timestamp", "Forecast", "Lower_Bound", "Upper_Bound"))) {

            for (ForecastResult.ForecastPoint point : forecast.getForecastPoints()) {
                printer.printRecord(
                    point.getTimestamp().format(DATE_FORMATTER),
                    point.getValue(),
                    point.getLowerBound(),
                    point.getUpperBound()
                );
            }
        }
    }

    /**
     * Export anomaly results to CSV
     */
    public static void exportAnomaliesToCsv(AnomalyResult anomalies, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(writer,
                 CSVFormat.DEFAULT.withHeader("Timestamp", "Value", "Z_Score", "Reason"))) {

            for (AnomalyResult.AnomalyPoint anomaly : anomalies.getAnomalies()) {
                printer.printRecord(
                    anomaly.getTimestamp().format(DATE_FORMATTER),
                    anomaly.getValue(),
                    anomaly.getZScore(),
                    anomaly.getReason()
                );
            }
        }
    }

    /**
     * Export full analysis report
     */
    public static void exportReport(TimeSeries timeSeries, ForecastResult forecast, 
                                   AnomalyResult anomalies, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {

            // Header
            printer.printRecord("TIME-SERIES ANALYSIS REPORT");
            printer.printRecord("Generated: " + java.time.LocalDateTime.now().format(DATE_FORMATTER));
            printer.printRecord("");

            // Dataset info
            printer.printRecord("DATASET INFORMATION");
            printer.printRecord("Name: " + timeSeries.getName());
            printer.printRecord("Total Points: " + timeSeries.size());
            printer.printRecord("");

            // Forecast metrics
            if (forecast != null) {
                printer.printRecord("FORECAST RESULTS");
                printer.printRecord("Model: " + forecast.getModelName());
                printer.printRecord("RMSE: " + String.format("%.4f", forecast.getRmse()));
                printer.printRecord("MAE: " + String.format("%.4f", forecast.getMae()));
                printer.printRecord("MAPE: " + String.format("%.4f", forecast.getMape()));
                printer.printRecord("");
            }

            // Anomaly summary
            if (anomalies != null) {
                printer.printRecord("ANOMALY DETECTION");
                printer.printRecord("Method: " + anomalies.getMethodName());
                printer.printRecord("Total Anomalies: " + anomalies.getAnomalyCount());
                printer.printRecord("");
            }
        }
    }
}
