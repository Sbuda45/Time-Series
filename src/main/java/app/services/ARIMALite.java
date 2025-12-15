package app.services;

import org.apache.commons.math3.stat.regression.OLSMultipleLinearRegression;
import java.util.Arrays;

/**
 * ARIMA-lite implementation (AR + optional differencing).
 *
 */
public class ARIMALite {

    private final int p;          // autoregressive order
    private final boolean differ; // whether to difference series
    private double[] coefficients;

    public ARIMALite(int p, boolean differ) {
        this.p = p;
        this.differ = differ;
    }

    /**
     * Fit the AR model.
     */
    public void fit(double[] originalSeries) {
        double[] series = differ ? difference(originalSeries) : originalSeries;

        if (series.length <= p) {
            throw new IllegalArgumentException("Series too short for AR(" + p + ")");
        }

        int rows = series.length - p;
        double[][] x = new double[rows][p];
        double[] y = new double[rows];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < p; j++) {
                x[i][j] = series[i + p - j - 1];
            }
            y[i] = series[i + p];
        }

        OLSMultipleLinearRegression regression = new OLSMultipleLinearRegression();
        regression.setNoIntercept(false);
        regression.newSampleData(y, x);

        coefficients = regression.estimateRegressionParameters();
    }

    /**
     * Forecast future values.
     */
    public double[] forecast(double[] originalSeries, int steps) {
        if (coefficients == null) {
            throw new IllegalStateException("Model not fitted");
        }

        double[] series = differ ? difference(originalSeries) : originalSeries;
        double[] history = Arrays.copyOf(series, series.length);
        double[] forecast = new double[steps];

        for (int i = 0; i < steps; i++) {
            double value = coefficients[0]; // intercept

            for (int j = 0; j < p; j++) {
                value += coefficients[j + 1] * history[history.length - j - 1];
            }

            forecast[i] = value;
            history = append(history, value);
        }

        if (differ) {
            forecast = invertDifference(originalSeries, forecast);
        }

        return forecast;
    }

    // ===================== Helpers =====================

    private double[] difference(double[] data) {
        double[] diff = new double[data.length - 1];
        for (int i = 1; i < data.length; i++) {
            diff[i - 1] = data[i] - data[i - 1];
        }
        return diff;
    }

    private double[] invertDifference(double[] original, double[] diffForecast) {
        double[] result = new double[diffForecast.length];
        double last = original[original.length - 1];

        for (int i = 0; i < diffForecast.length; i++) {
            last += diffForecast[i];
            result[i] = last;
        }
        return result;
    }

    private double[] append(double[] arr, double value) {
        double[] out = Arrays.copyOf(arr, arr.length + 1);
        out[arr.length] = value;
        return out;
    }
}
