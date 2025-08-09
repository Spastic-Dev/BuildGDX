package ru.m210projects.Build.Render.Types;

import ru.m210projects.Build.Render.GdxRender.GDXDynamicLight;

public class LightData {

    private int id = -1;
    private float x, y, z;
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

    public LightData setPosition(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;

        return this;
    }

    public LightData setColor(float r, float g, float b) {
        this.r = r;
        this.g = g;
        this.b = b;

        return this;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getZ() {
        return z;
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
        light.setPosition(getX(), getY(), getZ());
        light.setColor(getR(), getG(), getB());
        light.setIntensity(getIntensity());
        light.setRadius(getRadius());

        light.setDirection(0, 0, 0);
        light.setSpotAngleMin(0);
        light.setSpotAngleMax(0);
    }


}
