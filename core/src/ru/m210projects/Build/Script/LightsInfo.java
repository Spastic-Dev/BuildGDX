package ru.m210projects.Build.Script;

import com.badlogic.gdx.math.Vector3;
import ru.m210projects.Build.Render.Types.LightData;

import java.util.HashMap;
import java.util.Map;

public class LightsInfo {

    public final Map<Integer, LightData> lightDataMap;
    public final Map<Integer, Vector3> lightOffset;

    public LightsInfo() {
        this.lightDataMap = new HashMap<>();
        this.lightOffset = new HashMap<>();
    }

    public LightsInfo(LightsInfo src) {
        lightDataMap = new HashMap<>(src.lightDataMap);
        lightOffset = new HashMap<>(src.lightOffset);
    }

    public LightData getLightData(int tile) {
        return lightDataMap.get(tile);
    }

    public Vector3 getLightOffset(int tile) {
        return lightOffset.get(tile);
    }

    public void addLightInfo(int tile, LightData lightData) {
        lightDataMap.put(tile, lightData);
    }

    public void addLightOffset(int tile, Vector3 vector3) {
        lightOffset.put(tile, vector3);
    }
}
