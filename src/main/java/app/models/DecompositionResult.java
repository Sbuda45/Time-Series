package app.models;

import java.util.List;

/**
 * Contains time series decomposition results (trend, seasonality, residual)
 */
public class DecompositionResult {
    private TimeSeries original;
    private TimeSeries trend;
    private TimeSeries seasonal;
    private TimeSeries residual;
    private double seasonalStrength;
    private double trendStrength;

    public DecompositionResult(TimeSeries original) {
        this.original = original;
    }

    public TimeSeries getOriginal() {
        return original;
    }

    public TimeSeries getTrend() {
        return trend;
    }

    public void setTrend(TimeSeries trend) {
        this.trend = trend;
    }

    public TimeSeries getSeasonal() {
        return seasonal;
    }

    public void setSeasonal(TimeSeries seasonal) {
        this.seasonal = seasonal;
    }

    public TimeSeries getResidual() {
        return residual;
    }

    public void setResidual(TimeSeries residual) {
        this.residual = residual;
    }

    public double getSeasonalStrength() {
        return seasonalStrength;
    }

    public void setSeasonalStrength(double seasonalStrength) {
        this.seasonalStrength = seasonalStrength;
    }

    public double getTrendStrength() {
        return trendStrength;
    }

    public void setTrendStrength(double trendStrength) {
        this.trendStrength = trendStrength;
    }
}
