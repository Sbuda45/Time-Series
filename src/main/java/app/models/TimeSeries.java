package app.models;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents a complete time series dataset
 */
public class TimeSeries {
    private String name;
    private List<DataPoint> dataPoints;
    private String dateColumn;
    private String valueColumn;

    public TimeSeries(String name) {
        this.name = name;
        this.dataPoints = new ArrayList<>();
    }

    public TimeSeries(String name, List<DataPoint> dataPoints) {
        this.name = name;
        this.dataPoints = new ArrayList<>(dataPoints);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<DataPoint> getDataPoints() {
        return dataPoints;
    }

    public void setDataPoints(List<DataPoint> dataPoints) {
        this.dataPoints = dataPoints;
    }

    public void addDataPoint(DataPoint point) {
        this.dataPoints.add(point);
    }

    public int size() {
        return dataPoints.size();
    }

    public boolean isEmpty() {
        return dataPoints.isEmpty();
    }

    /**
     * Get values as a double array (for use with Smile library)
     */
    public double[] getValues() {
        return dataPoints.stream()
                .mapToDouble(DataPoint::getValue)
                .toArray();
    }

    /**
     * Get timestamps as a list
     */
    public List<java.time.LocalDateTime> getTimestamps() {
        return dataPoints.stream()
                .map(DataPoint::getTimestamp)
                .collect(Collectors.toList());
    }

    /**
     * Get a subset of the time series
     */
    public TimeSeries getSubset(int startIndex, int endIndex) {
        List<DataPoint> subset = new ArrayList<>();
        for (int i = startIndex; i < Math.min(endIndex, dataPoints.size()); i++) {
            subset.add(dataPoints.get(i));
        }
        return new TimeSeries(name + "_subset", subset);
    }

    public String getDateColumn() {
        return dateColumn;
    }

    public void setDateColumn(String dateColumn) {
        this.dateColumn = dateColumn;
    }

    public String getValueColumn() {
        return valueColumn;
    }

    public void setValueColumn(String valueColumn) {
        this.valueColumn = valueColumn;
    }
}
