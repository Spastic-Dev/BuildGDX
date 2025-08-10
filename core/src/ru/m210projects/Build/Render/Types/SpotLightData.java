package ru.m210projects.Build.Render.Types;

import ru.m210projects.Build.Render.GdxRender.GDXDynamicLight;

public class SpotLightData extends LightData {

    private float spotMinAngle;
    private float spotMaxAngle;

    public SpotLightData(float r, float g, float b, float intensity, float radius,
                         float spotMinAngle, float spotMaxAngle) {
        super(r, g, b, intensity, radius);

        this.spotMinAngle = spotMinAngle;
        this.spotMaxAngle = spotMaxAngle;
    }

    public LightData setSpotAngles(float min, float max) {
        this.spotMinAngle = min;
        this.spotMaxAngle = max;

        return this;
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

        light.setSpotAngleMin(getSpotAngleMin());
        light.setSpotAngleMax(getSpotAngleMax());
    }
}
