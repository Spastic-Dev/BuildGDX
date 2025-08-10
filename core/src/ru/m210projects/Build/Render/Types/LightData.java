package ru.m210projects.Build.Render.Types;

import ru.m210projects.Build.Render.GdxRender.GDXDynamicLight;

public class LightData {

    private float r, g, b;
    private float intensity;
    private float radius;

    public LightData(float r, float g, float b, float intensity, float radius) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.intensity = intensity;
        this.radius = radius;
    }

    public LightData setColor(float r, float g, float b) {
        this.r = r;
        this.g = g;
        this.b = b;

        return this;
    }

    public void setIntensity(float intensity) {
        this.intensity = intensity;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }

    public float getR() {
        return r;
    }

    public float getG() {
        return g;
    }

    public float getB() {
        return b;
    }

    public float getIntensity() {
        return intensity;
    }

    public float getRadius() {
        return radius;
    }

    public void setLightValues(GDXDynamicLight light) {
        light.setColor(r, g, b);
        light.setIntensity(intensity);
        light.setRadius(radius);

        light.setSpotAngleMin(0);
        light.setSpotAngleMax(0);
    }


}
