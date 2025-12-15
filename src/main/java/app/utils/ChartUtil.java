package app.utils;

import app.models.*;
import javafx.embed.swing.SwingNode;
import org.knowm.xchart.*;
import org.knowm.xchart.style.Styler;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for creating charts using XChart
 */
public class ChartUtil {

    /**
     * Create a time series chart and embed it in JavaFX
     */
    public static SwingNode createTimeSeriesChart(TimeSeries timeSeries, String title) {

        XYChart chart = new XYChartBuilder()
                .width(800)
                .height(500)
                .title(title)
                .xAxisTitle("Time")
                .yAxisTitle("Value")
                .build();

        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);
        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Line);

        List<Long> xData = new ArrayList<>();
        List<Double> yData = new ArrayList<>();

        for (DataPoint p : timeSeries.getDataPoints()) {
            xData.add(p.getTimestamp()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli());
            yData.add(p.getValue());
        }

        chart.addSeries("Time Series", xData, yData);

        SwingNode node = new SwingNode();
        node.setContent(new XChartPanel<>(chart));
        return node;
    }

    /**
     * Decomposition chart
     */
    public static SwingNode createDecompositionChart(DecompositionResult d) {

        XYChart chart = new XYChartBuilder()
                .width(800)
                .height(600)
                .title("Time Series Decomposition")
                .xAxisTitle("Index")
                .yAxisTitle("Value")
                .build();

        List<Integer> x = new ArrayList<>();
        List<Double> o = new ArrayList<>();
        List<Double> t = new ArrayList<>();
        List<Double> s = new ArrayList<>();
        List<Double> r = new ArrayList<>();

        for (int i = 0; i < d.getOriginal().size(); i++) {
            x.add(i);
            o.add(d.getOriginal().getDataPoints().get(i).getValue());

            if (d.getTrend() != null && i < d.getTrend().size())
                t.add(d.getTrend().getDataPoints().get(i).getValue());
            if (d.getSeasonal() != null && i < d.getSeasonal().size())
                s.add(d.getSeasonal().getDataPoints().get(i).getValue());
            if (d.getResidual() != null && i < d.getResidual().size())
                r.add(d.getResidual().getDataPoints().get(i).getValue());
        }

        chart.addSeries("Original", x, o);
        if (!t.isEmpty()) chart.addSeries("Trend", x, t);
        if (!s.isEmpty()) chart.addSeries("Seasonal", x, s);
        if (!r.isEmpty()) chart.addSeries("Residual", x, r);

        SwingNode node = new SwingNode();
        node.setContent(new XChartPanel<>(chart));
        return node;
    }

    /**
     * Forecast chart
     */
    public static SwingNode createForecastChart(TimeSeries original, ForecastResult forecast) {

        XYChart chart = new XYChartBuilder()
                .width(800)
                .height(500)
                .title("Forecast: " + forecast.getModelName())
                .xAxisTitle("Time")
                .yAxisTitle("Value")
                .build();

        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);

        List<Long> hx = new ArrayList<>();
        List<Double> hy = new ArrayList<>();

        for (DataPoint p : original.getDataPoints()) {
            hx.add(p.getTimestamp().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli());
            hy.add(p.getValue());
        }

        chart.addSeries("Historical", hx, hy);

        List<Long> fx = new ArrayList<>();
        List<Double> fy = new ArrayList<>();
        List<Double> ub = new ArrayList<>();
        List<Double> lb = new ArrayList<>();

        for (ForecastResult.ForecastPoint p : forecast.getForecastPoints()) {
            fx.add(p.getTimestamp().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli());
            fy.add(p.getValue());
            ub.add(p.getUpperBound());
            lb.add(p.getLowerBound());
        }

        chart.addSeries("Forecast", fx, fy);
        chart.addSeries("Upper CI", fx, ub);
        chart.addSeries("Lower CI", fx, lb);

        SwingNode node = new SwingNode();
        node.setContent(new XChartPanel<>(chart));
        return node;
    }

    /**
     * Anomaly chart
     */
    public static SwingNode createAnomalyChart(TimeSeries ts, AnomalyResult ar) {

        XYChart chart = new XYChartBuilder()
                .width(800)
                .height(500)
                .title("Anomalies: " + ar.getMethodName())
                .xAxisTitle("Time")
                .yAxisTitle("Value")
                .build();

        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);

        List<Long> x = new ArrayList<>();
        List<Double> y = new ArrayList<>();

        for (DataPoint p : ts.getDataPoints()) {
            x.add(p.getTimestamp().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli());
            y.add(p.getValue());
        }

        chart.addSeries("Normal", x, y);

        if (ar.getAnomalyCount() > 0) {
            List<Long> ax = new ArrayList<>();
            List<Double> ay = new ArrayList<>();

            for (AnomalyResult.AnomalyPoint p : ar.getAnomalies()) {
                ax.add(p.getTimestamp().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli());
                ay.add(p.getValue());
            }

            XYSeries s = chart.addSeries("Anomalies", ax, ay);
            s.setMarkerColor(Color.RED);
        }

        SwingNode node = new SwingNode();
        node.setContent(new XChartPanel<>(chart));
        return node;
    }
}
