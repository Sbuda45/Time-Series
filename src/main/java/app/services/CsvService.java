package app.services;

import app.models.DataPoint;
import app.models.TimeSeries;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for loading and parsing CSV files into TimeSeries objects
 */
public class CsvService {

    private static final String[] COMMON_DATE_FORMATS = {
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd",
        "MM/dd/yyyy HH:mm:ss",
        "MM/dd/yyyy",
        "dd/MM/yyyy HH:mm:ss",
        "dd/MM/yyyy",
        "yyyy/MM/dd HH:mm:ss",
        "yyyy/MM/dd"
    };

    /**
     * Load a CSV file and convert it to a TimeSeries
     */
    public TimeSeries loadCsv(File file) throws IOException {
        String fileName = file.getName().replace(".csv", "");
        
        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(isr)) {

            List<CSVRecord> records = parser.getRecords();
            if (records.isEmpty()) {
                throw new IOException("CSV file is empty");
            }

            List<String> headers = parser.getHeaderNames();
            String dateColumn = detectDateColumn(headers);
            String valueColumn = detectValueColumn(headers);

            if (dateColumn == null || valueColumn == null) {
                throw new IOException("Could not detect date and value columns. Headers: " + headers);
            }

            TimeSeries timeSeries = new TimeSeries(fileName);
            timeSeries.setDateColumn(dateColumn);
            timeSeries.setValueColumn(valueColumn);

            DateTimeFormatter formatter = detectDateFormat(records, dateColumn);

            for (CSVRecord record : records) {
                try {
                    String dateStr = record.get(dateColumn).trim();
                    String valueStr = record.get(valueColumn).trim();

                    if (dateStr.isEmpty() || valueStr.isEmpty()) {
                        continue; // Skip empty rows
                    }

                    LocalDateTime timestamp = parseDateTime(dateStr, formatter);
                    double value = Double.parseDouble(valueStr);

                    timeSeries.addDataPoint(new DataPoint(timestamp, value));
                } catch (Exception e) {
                    // Skip rows that can't be parsed
                    System.err.println("Skipping row: " + e.getMessage());
                }
            }

            return timeSeries;
        }
    }

    /**
     * Detect the date column by checking common date column names
     */
    private String detectDateColumn(List<String> headers) {
        String[] dateKeywords = {"date", "time", "timestamp", "datetime", "day", "month", "year"};
        for (String header : headers) {
            String lower = header.toLowerCase();
            for (String keyword : dateKeywords) {
                if (lower.contains(keyword)) {
                    return header;
                }
            }
        }
        return headers.size() > 0 ? headers.get(0) : null;
    }

    /**
     * Detect the value column by checking numeric columns
     */
    private String detectValueColumn(List<String> headers) {
        String[] valueKeywords = {"value", "price", "sales", "amount", "quantity", "temperature", "count"};
        for (String header : headers) {
            String lower = header.toLowerCase();
            for (String keyword : valueKeywords) {
                if (lower.contains(keyword)) {
                    return header;
                }
            }
        }
        // If no keyword match, return the last column (assuming it's the value)
        return headers.size() > 1 ? headers.get(headers.size() - 1) : null;
    }

    /**
     * Detect the date format used in the CSV
     */
    private DateTimeFormatter detectDateFormat(List<CSVRecord> records, String dateColumn) {
        if (records.isEmpty()) {
            return DateTimeFormatter.ofPattern(COMMON_DATE_FORMATS[0]);
        }

        for (String formatStr : COMMON_DATE_FORMATS) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formatStr);
            try {
                String sample = records.get(0).get(dateColumn).trim();
                LocalDateTime.parse(sample, formatter);
                return formatter;
            } catch (Exception e) {
                // Try next format
            }
        }

        // Default format
        return DateTimeFormatter.ofPattern(COMMON_DATE_FORMATS[0]);
    }

    /**
     * Parse a date string with the given formatter
     */
    private LocalDateTime parseDateTime(String dateStr, DateTimeFormatter formatter) {
        try {
            return LocalDateTime.parse(dateStr, formatter);
        } catch (DateTimeParseException e) {
            // Try parsing as date only and set time to midnight
            try {
                return java.time.LocalDate.parse(dateStr, 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay();
            } catch (Exception e2) {
                throw new IllegalArgumentException("Cannot parse date: " + dateStr);
            }
        }
    }

    /**
     * Export TimeSeries to CSV file
     */
    public void exportToCsv(TimeSeries timeSeries, File file) throws IOException {
        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8);
             org.apache.commons.csv.CSVPrinter printer = new org.apache.commons.csv.CSVPrinter(
                 writer, CSVFormat.DEFAULT.withHeader(timeSeries.getDateColumn(), timeSeries.getValueColumn()))) {

            for (DataPoint point : timeSeries.getDataPoints()) {
                printer.printRecord(point.getTimestamp(), point.getValue());
            }
        }
    }
}
