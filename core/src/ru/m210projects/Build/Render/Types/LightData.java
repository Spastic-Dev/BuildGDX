package ru.m210projects.Build.Render.Types;

import com.badlogic.gdx.math.Vector3;
import ru.m210projects.Build.Render.GdxRender.GDXDynamicLight;

public class LightData {

    private int id = -1;
    private Vector3 pos = new Vector3();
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

    public LightData setPosition(Vector3 pos) {
        this.pos = pos;
        return this;
    }

    public LightData setPosition(float x, float y, float z) {
        pos.set(x, y, z);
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
        return pos.x;
    }

    public float getY() {
        return pos.y;
    }

    public float getZ() {
        return pos.z;
    }

    public Vector3 getPosition() {
        return pos;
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
