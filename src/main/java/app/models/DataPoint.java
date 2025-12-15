package app.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a single data point in a time series
 */
public class DataPoint {
    private LocalDateTime timestamp;
    private double value;

    public DataPoint(LocalDateTime timestamp, double value) {
        this.timestamp = timestamp;
        this.value = value;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return String.format("DataPoint{timestamp=%s, value=%.2f}", timestamp, value);
    }
}
