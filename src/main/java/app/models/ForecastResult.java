package app.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Contains forecasting results including predictions and confidence intervals
 */
public class ForecastResult {
    private String modelName;
    private List<ForecastPoint> forecastPoints;
    private double rmse;
    private double mae;
    private double mape;

    public ForecastResult(String modelName) {
        this.modelName = modelName;
        this.forecastPoints = new ArrayList<>();
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public List<ForecastPoint> getForecastPoints() {
        return forecastPoints;
    }

    public void setForecastPoints(List<ForecastPoint> forecastPoints) {
        this.forecastPoints = forecastPoints;
    }

    public void addForecastPoint(ForecastPoint point) {
        this.forecastPoints.add(point);
    }

    public double getRmse() {
        return rmse;
    }

    public void setRmse(double rmse) {
        this.rmse = rmse;
    }

    public double getMae() {
        return mae;
    }

    public void setMae(double mae) {
        this.mae = mae;
    }

    public double getMape() {
        return mape;
    }

    public void setMape(double mape) {
        this.mape = mape;
    }

    /**
     * Represents a single forecast point with confidence intervals
     */
    public static class ForecastPoint {
        private LocalDateTime timestamp;
        private double value;
        private double lowerBound;
        private double upperBound;

        public ForecastPoint(LocalDateTime timestamp, double value, double lowerBound, double upperBound) {
            this.timestamp = timestamp;
            this.value = value;
            this.lowerBound = lowerBound;
            this.upperBound = upperBound;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public double getValue() {
            return value;
        }

        public double getLowerBound() {
            return lowerBound;
        }

        public double getUpperBound() {
            return upperBound;
        }
    }
}
