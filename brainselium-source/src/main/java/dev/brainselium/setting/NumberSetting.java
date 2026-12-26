package dev.brainselium.setting;

public class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, double value, double min, double max, double step) {
        super(name, value);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getRatio() {
        return (value - min) / (max - min);
    }

    public void setFromRatio(double ratio) {
        double clamped = Math.max(0.0, Math.min(1.0, ratio));
        double raw = min + (max - min) * clamped;
        double snapped = Math.round(raw / step) * step;
        value = Math.max(min, Math.min(max, snapped));
    }
}
