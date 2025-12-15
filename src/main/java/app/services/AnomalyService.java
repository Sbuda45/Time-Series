package app.services;

import app.models.AnomalyResult;
import app.models.DataPoint;
import app.models.TimeSeries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service for detecting anomalies in time series data
 */
public class AnomalyService {

    /**
     * Detect anomalies using IQR (Interquartile Range) method
     */
    public AnomalyResult detectAnomaliesIQR(TimeSeries timeSeries, double multiplier) {
        AnomalyResult result = new AnomalyResult("IQR Method");
        double[] values = timeSeries.getValues();
        
        if (values.length < 4) {
            return result; // Not enough data
        }

        // Calculate quartiles
        double[] sortedValues = Arrays.copyOf(values, values.length);
        Arrays.sort(sortedValues);

        double q1 = percentile(sortedValues, 25);
        double q3 = percentile(sortedValues, 75);
        double iqr = q3 - q1;

        double lowerBound = q1 - multiplier * iqr;
        double upperBound = q3 + multiplier * iqr;

        List<DataPoint> points = timeSeries.getDataPoints();
        for (int i = 0; i < points.size(); i++) {
            double value = points.get(i).getValue();
            
            if (value < lowerBound || value > upperBound) {
                String reason = value < lowerBound ? 
                    String.format("Below lower bound (%.2f < %.2f)", value, lowerBound) :
                    String.format("Above upper bound (%.2f > %.2f)", value, upperBound);
                
                double zScore = calculateZScore(value, values);
                result.addAnomaly(new AnomalyResult.AnomalyPoint(
                    points.get(i).getTimestamp(), value, zScore, reason));
            }
        }

        return result;
    }

    /**
     * Detect anomalies using rolling Z-Score method
     */
    public AnomalyResult detectAnomaliesZScore(TimeSeries timeSeries, int windowSize, double threshold) {
        AnomalyResult result = new AnomalyResult("Rolling Z-Score Method");
        double[] values = timeSeries.getValues();
        List<DataPoint> points = timeSeries.getDataPoints();

        if (values.length < windowSize) {
            return result; // Not enough data
        }

        for (int i = windowSize; i < values.length; i++) {
            // Calculate mean and std for rolling window
            double[] window = Arrays.copyOfRange(values, i - windowSize, i);
            double mean = Arrays.stream(window).average().orElse(0);
            double std = calculateStd(window, mean);

            if (std == 0) continue; // Skip if no variation

            double currentValue = values[i];
            double zScore = Math.abs((currentValue - mean) / std);

            if (zScore > threshold) {
                String reason = String.format("Z-Score %.2f exceeds threshold %.2f (mean=%.2f, std=%.2f)", 
                    zScore, threshold, mean, std);
                
                result.addAnomaly(new AnomalyResult.AnomalyPoint(
                    points.get(i).getTimestamp(), currentValue, zScore, reason));
            }
        }

        return result;
    }

    /**
     * Detect anomalies using modified Z-Score (more robust to outliers)
     */
    public AnomalyResult detectAnomaliesModifiedZScore(TimeSeries timeSeries, double threshold) {
        AnomalyResult result = new AnomalyResult("Modified Z-Score Method");
        double[] values = timeSeries.getValues();
        List<DataPoint> points = timeSeries.getDataPoints();

        if (values.length < 3) {
            return result;
        }

        // Calculate median
        double[] sortedValues = Arrays.copyOf(values, values.length);
        Arrays.sort(sortedValues);
        double median = median(sortedValues);

        // Calculate Median Absolute Deviation (MAD)
        double[] deviations = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            deviations[i] = Math.abs(values[i] - median);
        }
        Arrays.sort(deviations);
        double mad = median(deviations);

        if (mad == 0) {
            return result; // No variation
        }

        // Calculate modified Z-scores
        for (int i = 0; i < values.length; i++) {
            double modifiedZScore = 0.6745 * (values[i] - median) / mad;
            double absZScore = Math.abs(modifiedZScore);

            if (absZScore > threshold) {
                String reason = String.format("Modified Z-Score %.2f exceeds threshold %.2f", 
                    absZScore, threshold);
                
                result.addAnomaly(new AnomalyResult.AnomalyPoint(
                    points.get(i).getTimestamp(), values[i], absZScore, reason));
            }
        }

        return result;
    }

    /**
     * Detect anomalies using statistical process control (3-sigma rule)
     */
    public AnomalyResult detectAnomaliesThreeSigma(TimeSeries timeSeries) {
        AnomalyResult result = new AnomalyResult("Three-Sigma Rule");
        double[] values = timeSeries.getValues();
        List<DataPoint> points = timeSeries.getDataPoints();

        if (values.length < 2) {
            return result;
        }

        double mean = Arrays.stream(values).average().orElse(0);
        double std = calculateStd(values, mean);

        if (std == 0) {
            return result; // No variation
        }

        double lowerBound = mean - 3 * std;
        double upperBound = mean + 3 * std;

        for (int i = 0; i < values.length; i++) {
            double value = values[i];
            
            if (value < lowerBound || value > upperBound) {
                double zScore = Math.abs((value - mean) / std);
                String reason = String.format("Outside 3-sigma range [%.2f, %.2f]", 
                    lowerBound, upperBound);
                
                result.addAnomaly(new AnomalyResult.AnomalyPoint(
                    points.get(i).getTimestamp(), value, zScore, reason));
            }
        }

        return result;
    }

    // Helper methods

    private double percentile(double[] sortedValues, double percentile) {
        if (sortedValues.length == 0) return 0;
        if (sortedValues.length == 1) return sortedValues[0];

        double index = percentile / 100.0 * (sortedValues.length - 1);
        int lower = (int) Math.floor(index);
        int upper = (int) Math.ceil(index);

        if (lower == upper) {
            return sortedValues[lower];
        }

        double weight = index - lower;
        return sortedValues[lower] * (1 - weight) + sortedValues[upper] * weight;
    }

    private double median(double[] sortedValues) {
        if (sortedValues.length == 0) return 0;
        int mid = sortedValues.length / 2;
        if (sortedValues.length % 2 == 0) {
            return (sortedValues[mid - 1] + sortedValues[mid]) / 2.0;
        } else {
            return sortedValues[mid];
        }
    }

    private double calculateStd(double[] values, double mean) {
        if (values.length < 2) return 0;
        double sumSquaredDiff = 0;
        for (double value : values) {
            sumSquaredDiff += Math.pow(value - mean, 2);
        }
        return Math.sqrt(sumSquaredDiff / (values.length - 1));
    }

    private double calculateZScore(double value, double[] allValues) {
        double mean = Arrays.stream(allValues).average().orElse(0);
        double std = calculateStd(allValues, mean);
        if (std == 0) return 0;
        return Math.abs((value - mean) / std);
    }
}
