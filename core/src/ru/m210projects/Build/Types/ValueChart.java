// This file is part of BuildGDX.
// Copyright (C) 2023-2024 Alexander Makarov-[M210] (m210-2007@mail.ru)
//
// BuildGDX is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// BuildGDX is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with BuildGDX.  If not, see <http://www.gnu.org/licenses/>.

package ru.m210projects.Build.Types;

import com.badlogic.gdx.Gdx;
import ru.m210projects.Build.EngineUtils;
import ru.m210projects.Build.Render.Renderer;
import ru.m210projects.Build.Types.font.Font;
import ru.m210projects.Build.Types.font.TextAlign;
import ru.m210projects.Build.osd.OsdColor;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class ValueChart {

    private static final int CHAR_BUFFER_SIZE = 32;
    private static final float AVERAGE_SCALE_FACTOR = 10.0f;
    private static final float Y_SCALE_CONSTANT = 4096f;

    private final List<Graph> graphs = new ArrayList<>();

    private final StringBuilder stringBuilder = new StringBuilder();
    private final char[] charBuffer = new char[CHAR_BUFFER_SIZE];

    private final int width;
    private final int height;
    private final String name;
    private float maxAllowedValue;
    private int pointsCount; // Общее количество точек на графике
    private boolean showAverage = true; // Показать среднее значение

    private float updateRate;
    private float accumulatedTime = 0;
    private int chartPal;

    public ValueChart(String name, int width, int height, float maxAllowedValue) {
        this.width = width;
        this.height = height;
        this.name = name;
        this.maxAllowedValue = maxAllowedValue;
        this.pointsCount = Math.min((int) maxAllowedValue, height);
        this.updateRate = calculateUpdateRate(pointsCount, 10);
        this.chartPal = 31; //OsdColor.WHITE.getColorIndex();
    }

    public ValueChart setChartColor(int chartPal) {
        this.chartPal = chartPal;
        return this;
    }

    protected float calculateUpdateRate(int pointsCount, float targetDuration) {
        return targetDuration / (pointsCount + 1);
    }

    public ValueChart initGraph(int index, String measUnit) {
        while (index >= graphs.size()) {
            graphs.add(new Graph(measUnit)); // Создаем новый график с заданным размером
        }
        return this;
    }

    public ValueChart setColor(int index, int color) {
        if (index < 0 || index >= graphs.size()) {
            throw new IndexOutOfBoundsException("Graph index out of bounds: " + index);
        }
        graphs.get(index).setColor(color);
        return this;
    }

    public ValueChart addValue(int index, float value) {
        if (index < 0 || index >= graphs.size()) {
            throw new IndexOutOfBoundsException("Graph index out of bounds: " + index);
        }

        Graph graph = graphs.get(index);
        graph.addValue(value);
        return this;
    }

    public void render(Renderer renderer, int chartX, int chartY) {
        Font font = EngineUtils.getLargeFont();
        float deltaTime = Gdx.graphics.getDeltaTime();
        accumulatedTime += deltaTime;

        float t = 1.0f;
        boolean updateGraphs = false;
        if (Float.compare(updateRate, 0.0f) != 0) {
            t = Math.min(1.0f, accumulatedTime / updateRate);
            while (accumulatedTime >= updateRate) {
                updateGraphs = true;
                accumulatedTime -= updateRate;
            }
        } else {
            updateGraphs = true;
        }

        renderer.rotatesprite(chartX << 16, chartY << 16, 655360, 0, 0,
                128, 0, 16 | 1, 0, 0, chartX + width, chartY + height + 5);

        font.drawText(renderer, chartX + 5, chartY + 5, name, 1.0f, 0, chartPal, TextAlign.Left, Transparent.None, false);
        float pointWidth = (float) width / pointsCount;
        int yBase = chartY + height;

        int i = 0;
        for (Graph graph : graphs) {
            graph.setSmoothratio(t);
            if (updateGraphs) {
                graph.update();
            }

            graph.render(renderer, chartX + 5, yBase, pointWidth);
            drawMinMax(font, renderer, chartX + width + 5, chartY + (font.getSize() * (showAverage ? 3 : 2) + 8) * i + 5, graph);
            i++;
        }
    }

    public void setMaxAllowedValue(float maxAllowedValue) {
        this.maxAllowedValue = maxAllowedValue;
        this.pointsCount = Math.min((int) maxAllowedValue, height); // Устанавливаем новое общее количество точек
    }

    public ValueChart setShowAverage(boolean showAverage) {
        this.showAverage = showAverage;
        return this;
    }

    public ValueChart setPointsCount(int pointsCount) {
        this.pointsCount = pointsCount;
        this.updateRate = calculateUpdateRate(pointsCount, 10);
        return this;
    }

    private char[] buildString(String name, float value, String measUnit) {
        stringBuilder.setLength(0);
        stringBuilder.append(name).append(Math.round(value * AVERAGE_SCALE_FACTOR) / AVERAGE_SCALE_FACTOR).append(measUnit);
        int length = stringBuilder.length();
        System.arraycopy(stringBuilder.toString().toCharArray(), 0, charBuffer, 0, length);
        charBuffer[length] = 0; // Завершение строки
        return charBuffer;
    }

    private void drawMinMax(Font font, Renderer renderer, int chartX, int chartY, Graph graph) {
        // Отображение min и max значений для каждого графика
        int col = graph.getColor();

        font.drawText(renderer, chartX, chartY, buildString("Min: ", graph.getMinValue(), graph.measUnit), 1.0f, 0, col, TextAlign.Left, Transparent.None, false);
        font.drawText(renderer, chartX, chartY + font.getSize() + 2, buildString("Max: ", graph.getMaxValue(), graph.measUnit), 1.0f, 0, col, TextAlign.Left, Transparent.None, false);
        if (showAverage) {
            font.drawText(renderer, chartX, chartY + 2 * (font.getSize() + 2), buildString("Avg: ", graph.getAverageValue(), graph.measUnit), 1.0f, 0, col, TextAlign.Left, Transparent.None, false);
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    private class Graph {
        private final LinkedList<Float> values = new LinkedList<>();
        private int color = chartPal;
        private float minValue = Float.MAX_VALUE;
        private float maxValue = Float.MIN_VALUE;
        private float averageValue = 0;
        private final List<Float> bufferedValues = new ArrayList<>();
        private float smoothratio = 1.0f;
        private final String measUnit;

        public Graph(String measUnit) {
            for (int i = 0; i < pointsCount; i++) {
                values.add(0.0f);
            }
            this.measUnit = measUnit;
        }

        public String getMeasUnit() {
            return measUnit;
        }

        public void setColor(int color) {
            this.color = color;
        }

        public void setSmoothratio(float smoothratio) {
            this.smoothratio = smoothratio;
        }

        public void addValue(float value) {
            bufferedValues.add(value);
        }

        private void updateMinMax(float value) {
            if (value < minValue) {
                minValue = value;
            }
            if (value > maxValue) {
                maxValue = value;
            }
        }

        public float getMinValue() {
            return minValue;
        }

        public float getMaxValue() {
            return maxValue;
        }

        public float getAverageValue() {
            return averageValue;
        }

        private void calculateAverage() {
            if (values.isEmpty()) return;

            averageValue = 0;
            for (Float value : values) {
                averageValue += value;
            }
            averageValue /= values.size();
        }

        public int getColor() {
            return Math.max(color, 0);
        }

        public void render(Renderer renderer, int chartX, int yBase, float pointWidth) {
            if (values.size() < 2) return;

            Iterator<Float> iterator = values.iterator();
            if (!iterator.hasNext()) return;

            float previousValue = iterator.next(); // Первое значение

            int index = 0;
            while (iterator.hasNext()) {
                float currentValue = iterator.next();
                int col = getColor();
                if (currentValue == 0.0 && previousValue == 0.0) {
                    col = chartPal;
                }

                float x1 = chartX + index * pointWidth;
                float x2 = chartX + (index + 1) * pointWidth;

                float interpolatedX1 = Math.max(chartX, x1 + ((x1 - pointWidth) - x1) *  smoothratio);
                float interpolatedX2 = Math.min(chartX + width - 2 * pointWidth, x2 + ((x2 - pointWidth) - x2) *  smoothratio);

                int y1 = yBase - scaleValue(previousValue);
                int y2 = yBase - scaleValue(currentValue);

                renderer.drawline256(
                        (int) (interpolatedX1 * Y_SCALE_CONSTANT),
                        (int) (y1 * Y_SCALE_CONSTANT),
                        (int) (interpolatedX2 * Y_SCALE_CONSTANT),
                        (int) (y2 * Y_SCALE_CONSTANT),
                        col
                );

                previousValue = currentValue;
                index++;
            }
        }

        private int scaleValue(float value) {
            value = Math.min(maxAllowedValue, value);
            return (int) ((value / maxAllowedValue) * height);
        }

        public void update() {
            float value = (float) bufferedValues.stream()
                    .mapToDouble(Float::doubleValue)
                    .sum();
            bufferedValues.clear();

            if (values.size() >= pointsCount) {
                values.removeFirst();
            }

            values.add(value);
            calculateAverage();
            recalculateMinMax();
        }

        private void recalculateMinMax() {
            minValue = maxValue = values.getFirst();
            for (float value : values) {
                updateMinMax(value);
            }
        }
    }
}