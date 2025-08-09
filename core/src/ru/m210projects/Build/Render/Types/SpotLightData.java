package ru.m210projects.Build.Render.Types;

import ru.m210projects.Build.Render.GdxRender.GDXDynamicLight;

public class SpotLightData extends LightData {

    private float dX, dY, dZ;
    private float spotMinAngle;
    private float spotMaxAngle;

    public SpotLightData(float r, float g, float b, float intensity, float radius,
                         float spotDirX, float spotDirY, float spotDirZ, float spotMinAngle, float spotMaxAngle) {
        super(r, g, b, intensity, radius);

        this.dX = spotDirX;
        this.dY = spotDirY;
        this.dZ = spotDirZ;
        this.spotMinAngle = spotMinAngle;
        this.spotMaxAngle = spotMaxAngle;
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

    @Override
    public void setLightValues(GDXDynamicLight light) {
        super.setLightValues(light);

        light.setDirection(getSpotDirX(), getSpotDirY(), getSpotDirZ());
        light.setSpotAngleMin(getSpotAngleMin());
        light.setSpotAngleMax(getSpotAngleMax());
    }
}
