package ru.m210projects.Build.Types;

public class MemChart extends ValueChart {

    public static MemChart MEM_USAGE_CHART = (MemChart) new MemChart("mem usage chart",300, 50, 256.0f)
            .setPointsCount(5120)
            .setShowAverage(true)
            .initGraph(0, "mb");

    public MemChart(String name, int width, int height, float maxAllowedValue) {
        super(name, width, height, maxAllowedValue);
    }

    @Override
    protected float calculateUpdateRate(int pointsCount, float targetDuration) {
        return 0.0f;
    }

    public void update() {
        MEM_USAGE_CHART.addValue(0, MemLog.used());
    }
}
