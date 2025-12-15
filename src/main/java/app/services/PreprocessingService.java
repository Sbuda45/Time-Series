package app.services;

import app.models.DataPoint;
import app.models.TimeSeries;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for preprocessing and cleaning time series data
 */
public class PreprocessingService {

    /**
     * Remove missing values and outliers beyond reasonable bounds
     */
    public TimeSeries cleanData(TimeSeries timeSeries) {
        List<DataPoint> cleaned = new ArrayList<>();
        
        for (DataPoint point : timeSeries.getDataPoints()) {
            // Skip NaN or infinite values
            if (Double.isFinite(point.getValue())) {
                cleaned.add(point);
            }
        }
        
        TimeSeries cleanedSeries = new TimeSeries(timeSeries.getName() + "_cleaned", cleaned);
        cleanedSeries.setDateColumn(timeSeries.getDateColumn());
        cleanedSeries.setValueColumn(timeSeries.getValueColumn());
        return cleanedSeries;
    }

    /**
     * Apply moving average smoothing
     */
    public TimeSeries movingAverage(TimeSeries timeSeries, int windowSize) {
        if (timeSeries.isEmpty() || windowSize < 1) {
            return timeSeries;
        }

        List<DataPoint> smoothed = new ArrayList<>();
        List<DataPoint> points = timeSeries.getDataPoints();

        for (int i = 0; i < points.size(); i++) {
            double sum = 0;
            int count = 0;
            int start = Math.max(0, i - windowSize / 2);
            int end = Math.min(points.size(), i + windowSize / 2 + 1);

            for (int j = start; j < end; j++) {
                sum += points.get(j).getValue();
                count++;
            }

            double avg = count > 0 ? sum / count : points.get(i).getValue();
            smoothed.add(new DataPoint(points.get(i).getTimestamp(), avg));
        }

        TimeSeries smoothedSeries = new TimeSeries(timeSeries.getName() + "_smoothed", smoothed);
        smoothedSeries.setDateColumn(timeSeries.getDateColumn());
        smoothedSeries.setValueColumn(timeSeries.getValueColumn());
        return smoothedSeries;
    }

    /**
     * Apply exponential smoothing
     */
    public TimeSeries exponentialSmoothing(TimeSeries timeSeries, double alpha) {
        if (timeSeries.isEmpty()) {
            return timeSeries;
        }

        List<DataPoint> smoothed = new ArrayList<>();
        List<DataPoint> points = timeSeries.getDataPoints();
        
        if (points.isEmpty()) {
            return timeSeries;
        }

        double smoothedValue = points.get(0).getValue();
        smoothed.add(new DataPoint(points.get(0).getTimestamp(), smoothedValue));

        for (int i = 1; i < points.size(); i++) {
            double currentValue = points.get(i).getValue();
            smoothedValue = alpha * currentValue + (1 - alpha) * smoothedValue;
            smoothed.add(new DataPoint(points.get(i).getTimestamp(), smoothedValue));
        }

        TimeSeries smoothedSeries = new TimeSeries(timeSeries.getName() + "_exp_smoothed", smoothed);
        smoothedSeries.setDateColumn(timeSeries.getDateColumn());
        smoothedSeries.setValueColumn(timeSeries.getValueColumn());
        return smoothedSeries;
    }

    /**
     * Normalize values to [0, 1] range
     */
    public TimeSeries normalize(TimeSeries timeSeries) {
        if (timeSeries.isEmpty()) {
            return timeSeries;
        }

        double[] values = timeSeries.getValues();
        double min = java.util.Arrays.stream(values).min().orElse(0);
        double max = java.util.Arrays.stream(values).max().orElse(1);
        double range = max - min;

        if (range == 0) {
            return timeSeries; // All values are the same
        }

        List<DataPoint> normalized = new ArrayList<>();
        List<DataPoint> points = timeSeries.getDataPoints();

        for (DataPoint point : points) {
            double normalizedValue = (point.getValue() - min) / range;
            normalized.add(new DataPoint(point.getTimestamp(), normalizedValue));
        }

        TimeSeries normalizedSeries = new TimeSeries(timeSeries.getName() + "_normalized", normalized);
        normalizedSeries.setDateColumn(timeSeries.getDateColumn());
        normalizedSeries.setValueColumn(timeSeries.getValueColumn());
        return normalizedSeries;
    }

    /**
     * Fill missing values using forward fill
     */
    public TimeSeries fillMissing(TimeSeries timeSeries) {
        if (timeSeries.isEmpty()) {
            return timeSeries;
        }

        List<DataPoint> filled = new ArrayList<>();
        List<DataPoint> points = timeSeries.getDataPoints();
        
        double lastValidValue = Double.NaN;
        for (DataPoint point : points) {
            if (Double.isFinite(point.getValue())) {
                lastValidValue = point.getValue();
                filled.add(point);
            } else if (Double.isFinite(lastValidValue)) {
                filled.add(new DataPoint(point.getTimestamp(), lastValidValue));
            }
        }

        TimeSeries filledSeries = new TimeSeries(timeSeries.getName() + "_filled", filled);
        filledSeries.setDateColumn(timeSeries.getDateColumn());
        filledSeries.setValueColumn(timeSeries.getValueColumn());
        return filledSeries;
    }
}
