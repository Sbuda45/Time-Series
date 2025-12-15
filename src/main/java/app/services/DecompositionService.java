package app.services;

import app.models.DataPoint;
import app.models.DecompositionResult;
import app.models.TimeSeries;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for decomposing time series into trend, seasonal, and residual components
 */
public class DecompositionService {

    /**
     * Decompose time series into trend, seasonal, and residual components
     * Uses classical decomposition method
     */
    public DecompositionResult decompose(TimeSeries timeSeries, int seasonalPeriod) {
        if (timeSeries.isEmpty()) {
            throw new IllegalArgumentException("Time series is empty");
        }

        DecompositionResult result = new DecompositionResult(timeSeries);

        // Step 1: Calculate trend using moving average
        TimeSeries trend = calculateTrend(timeSeries, seasonalPeriod);
        result.setTrend(trend);

        // Step 2: Detrend the series
        TimeSeries detrended = detrend(timeSeries, trend);

        // Step 3: Calculate seasonal component
        TimeSeries seasonal = calculateSeasonal(detrended, seasonalPeriod);
        result.setSeasonal(seasonal);

        // Step 4: Calculate residual (remainder)
        TimeSeries residual = calculateResidual(timeSeries, trend, seasonal);
        result.setResidual(residual);

        // Calculate strength metrics
        result.setTrendStrength(calculateTrendStrength(timeSeries, residual));
        result.setSeasonalStrength(calculateSeasonalStrength(timeSeries, residual));

        return result;
    }

    /**
     * Calculate trend using centered moving average
     */
    private TimeSeries calculateTrend(TimeSeries timeSeries, int period) {
        int windowSize = (period % 2 == 0) ? period : period;
        List<DataPoint> trendPoints = new ArrayList<>();
        List<DataPoint> points = timeSeries.getDataPoints();

        for (int i = 0; i < points.size(); i++) {
            double sum = 0;
            int count = 0;
            int halfWindow = windowSize / 2;

            // Centered moving average
            for (int j = Math.max(0, i - halfWindow); 
                 j <= Math.min(points.size() - 1, i + halfWindow); j++) {
                sum += points.get(j).getValue();
                count++;
            }

            double trendValue = count > 0 ? sum / count : points.get(i).getValue();
            trendPoints.add(new DataPoint(points.get(i).getTimestamp(), trendValue));
        }

        TimeSeries trend = new TimeSeries(timeSeries.getName() + "_trend", trendPoints);
        trend.setDateColumn(timeSeries.getDateColumn());
        trend.setValueColumn(timeSeries.getValueColumn());
        return trend;
    }

    /**
     * Detrend the series by subtracting trend
     */
    private TimeSeries detrend(TimeSeries original, TimeSeries trend) {
        List<DataPoint> detrendedPoints = new ArrayList<>();
        List<DataPoint> originalPoints = original.getDataPoints();
        List<DataPoint> trendPoints = trend.getDataPoints();

        for (int i = 0; i < originalPoints.size(); i++) {
            double detrendedValue = originalPoints.get(i).getValue() - trendPoints.get(i).getValue();
            detrendedPoints.add(new DataPoint(originalPoints.get(i).getTimestamp(), detrendedValue));
        }

        TimeSeries detrended = new TimeSeries(original.getName() + "_detrended", detrendedPoints);
        detrended.setDateColumn(original.getDateColumn());
        detrended.setValueColumn(original.getValueColumn());
        return detrended;
    }

    /**
     * Calculate seasonal component by averaging detrended values for each seasonal position
     */
    private TimeSeries calculateSeasonal(TimeSeries detrended, int period) {
        List<DataPoint> seasonalPoints = new ArrayList<>();
        List<DataPoint> points = detrended.getDataPoints();

        // Group values by seasonal position
        List<List<Double>> seasonalGroups = new ArrayList<>();
        for (int i = 0; i < period; i++) {
            seasonalGroups.add(new ArrayList<>());
        }

        for (int i = 0; i < points.size(); i++) {
            int seasonalIndex = i % period;
            seasonalGroups.get(seasonalIndex).add(points.get(i).getValue());
        }

        // Calculate average for each seasonal position
        double[] seasonalAverages = new double[period];
        for (int i = 0; i < period; i++) {
            double sum = seasonalGroups.get(i).stream().mapToDouble(Double::doubleValue).sum();
            seasonalAverages[i] = sum / seasonalGroups.get(i).size();
        }

        // Center the seasonal component (mean = 0)
        double seasonalMean = java.util.Arrays.stream(seasonalAverages).average().orElse(0);
        for (int i = 0; i < period; i++) {
            seasonalAverages[i] -= seasonalMean;
        }

        // Create seasonal component
        for (int i = 0; i < points.size(); i++) {
            int seasonalIndex = i % period;
            seasonalPoints.add(new DataPoint(points.get(i).getTimestamp(), seasonalAverages[seasonalIndex]));
        }

        TimeSeries seasonal = new TimeSeries(detrended.getName() + "_seasonal", seasonalPoints);
        seasonal.setDateColumn(detrended.getDateColumn());
        seasonal.setValueColumn(detrended.getValueColumn());
        return seasonal;
    }

    /**
     * Calculate residual component
     */
    private TimeSeries calculateResidual(TimeSeries original, TimeSeries trend, TimeSeries seasonal) {
        List<DataPoint> residualPoints = new ArrayList<>();
        List<DataPoint> originalPoints = original.getDataPoints();
        List<DataPoint> trendPoints = trend.getDataPoints();
        List<DataPoint> seasonalPoints = seasonal.getDataPoints();

        for (int i = 0; i < originalPoints.size(); i++) {
            double residualValue = originalPoints.get(i).getValue() 
                - trendPoints.get(i).getValue() 
                - seasonalPoints.get(i).getValue();
            residualPoints.add(new DataPoint(originalPoints.get(i).getTimestamp(), residualValue));
        }

        TimeSeries residual = new TimeSeries(original.getName() + "_residual", residualPoints);
        residual.setDateColumn(original.getDateColumn());
        residual.setValueColumn(original.getValueColumn());
        return residual;
    }

    /**
     * Calculate trend strength (0 to 1)
     */
    private double calculateTrendStrength(TimeSeries original, TimeSeries residual) {
        double originalVar = calculateVariance(original.getValues());
        double residualVar = calculateVariance(residual.getValues());
        
        if (originalVar == 0) return 0;
        return Math.max(0, Math.min(1, 1 - (residualVar / originalVar)));
    }

    /**
     * Calculate seasonal strength (0 to 1)
     */
    private double calculateSeasonalStrength(TimeSeries original, TimeSeries residual) {
        double originalVar = calculateVariance(original.getValues());
        double residualVar = calculateVariance(residual.getValues());
        
        if (originalVar == 0) return 0;
        return Math.max(0, Math.min(1, 1 - (residualVar / originalVar)));
    }

    /**
     * Calculate variance of values
     */
    private double calculateVariance(double[] values) {
        if (values.length == 0) return 0;
        
        double mean = java.util.Arrays.stream(values).average().orElse(0);
        double sumSquaredDiff = 0;
        for (double value : values) {
            sumSquaredDiff += Math.pow(value - mean, 2);
        }
        return sumSquaredDiff / values.length;
    }
}
