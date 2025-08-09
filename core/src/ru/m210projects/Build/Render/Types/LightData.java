package ru.m210projects.Build.Render.Types;

public class LightData {

    private int id = -1;
    private float x, y, z;
    private float r, g, b;
    private float intensity;
    private float radius;
    private float dX, dY, dZ;
    private float spotMinAngle;
    private float spotMaxAngle;

    public LightData(float r, float g, float b, float intensity, float radius) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.intensity = intensity;
        this.radius = radius;
    }

    public LightData(float r, float g, float b, float intensity, float radius,
                     float spotDirX, float spotDirY, float spotDirZ, float spotMinAngle, float spotMaxAngle) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.intensity = intensity;
        this.radius = radius;

        // additional spot data
        this.dX = spotDirX;
        this.dY = spotDirY;
        this.dZ = spotDirZ;
        this.spotMinAngle = spotMinAngle;
        this.spotMaxAngle = spotMaxAngle;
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

    public LightData setSpotDirection(float x, float y, float z) {
        this.dX = x;
        this.dY = y;
        this.dZ = z;

        return this;
    }

    public LightData setSpotAngles(float min, float max) {
        this.spotMinAngle = min;
        this.spotMaxAngle = max;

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

    public float getSpotDirX() {
        return dX;
    }

    public float getSpotDirY() {
        return dY;
    }

    public float getSpotDirZ() {
        return dZ;
    }

    public float getSpotAngleMin() {
        return spotMinAngle;
    }

    public float getSpotAngleMax() {
        return spotMaxAngle;
    }
}
