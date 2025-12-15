package app.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Contains anomaly detection results
 */
public class AnomalyResult {
    private String methodName;
    private List<AnomalyPoint> anomalies;

    public AnomalyResult(String methodName) {
        this.methodName = methodName;
        this.anomalies = new ArrayList<>();
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public List<AnomalyPoint> getAnomalies() {
        return anomalies;
    }

    public void setAnomalies(List<AnomalyPoint> anomalies) {
        this.anomalies = anomalies;
    }

    public void addAnomaly(AnomalyPoint anomaly) {
        this.anomalies.add(anomaly);
    }

    public int getAnomalyCount() {
        return anomalies.size();
    }

    /**
     * Represents a detected anomaly point
     */
    public static class AnomalyPoint {
        private java.time.LocalDateTime timestamp;
        private double value;
        private double zScore;
        private String reason;

        public AnomalyPoint(java.time.LocalDateTime timestamp, double value, double zScore, String reason) {
            this.timestamp = timestamp;
            this.value = value;
            this.zScore = zScore;
            this.reason = reason;
        }

        public java.time.LocalDateTime getTimestamp() {
            return timestamp;
        }

        public double getValue() {
            return value;
        }

        public double getZScore() {
            return zScore;
        }

        public String getReason() {
            return reason;
        }
    }
}
