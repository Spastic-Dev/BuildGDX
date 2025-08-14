package ru.m210projects.Build.Render;

import ru.m210projects.Build.Render.GdxRender.GDXDynamicLight;

import java.util.concurrent.atomic.AtomicInteger;

public class GDXDynamicLightBVHTree extends BVHTree<GDXDynamicLight> {

    private float[] outData;
    private AtomicInteger outLightsCount;
    private int lightsCountLimit;

    public void setLightsDataAndCount(int lightsCountLimit, float[] outData, AtomicInteger outLightsCount) {
        this.outData = outData;
        this.outLightsCount = outLightsCount;
        this.lightsCountLimit = lightsCountLimit;
    }

    @Override
    protected AABB getBounds(GDXDynamicLight light)
    {
        return light.getAABB();
    }

    @Override
    protected void onLeafFound(GDXDynamicLight light) {
        if (outLightsCount.get() >= lightsCountLimit)
            return;

        // fill lights data of shader

        int offset = outLightsCount.getAndIncrement() * 8;

        float[] encodedPosIntensity = light.getEncodedPosIntensity();
        float[] encodedLightData = light.getEncodedLightData();

        outData[offset] = encodedPosIntensity[0];
        outData[offset + 1] = encodedPosIntensity[1];
        outData[offset + 2] = encodedPosIntensity[2];
        outData[offset + 3] = encodedPosIntensity[3];
        outData[offset + 4] = encodedLightData[0];
        outData[offset + 5] = encodedLightData[1];
        outData[offset + 6] = encodedLightData[2];
        outData[offset + 7] = encodedLightData[3];
    }
}
