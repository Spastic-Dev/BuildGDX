package ru.m210projects.Build.Render;

import com.badlogic.gdx.math.Vector3;
import ru.m210projects.Build.Render.GdxRender.GDXDynamicLight;

import java.util.ArrayList;
import java.util.List;

class FloorRORInfo {
    public final AABB aabb = new AABB();
    public final Vector3 lowerOffset = new Vector3();
    public final Vector3 upperOffset = new Vector3();
    public float height = 0.0f;

    FloorRORInfo(AABB aabb, Vector3 lowerOffset, Vector3 upperOffset, float height) {
        this.aabb.set(aabb);
        this.upperOffset.set(upperOffset);
        this.lowerOffset.set(lowerOffset);
        this.height = height;
    }
}

public class GDXFloorsRORBVHTree extends BVHTree<FloorRORInfo> {

    GDXDynamicLight currentLight = null;
    Boolean currentRORIsUpper = false;
    Boolean rorFloorsIsDirty = true;

    public void setCurrentRORIsUpper(Boolean isUpper) {
        this.currentRORIsUpper = isUpper;
    }

    public void clearRORFloors() {
        floorsROR.clear();
        rorFloorsIsDirty = true;
    }

    public void addRORFloor(AABB aabb, Vector3 lowerOffset, Vector3 upperOffset, float height) {
        floorsROR.add(new FloorRORInfo(aabb, lowerOffset, upperOffset, height));
        rorFloorsIsDirty = true;
    }

    public void updateRORCorrection(ArrayList<GDXDynamicLight> lights, Boolean isUpper) {
        if (rorFloorsIsDirty) {
            rorFloorsIsDirty = false;
            build(floorsROR);
        }

        for (GDXDynamicLight light : lights) {
            currentLight = light;
            light.setOffset(0.0f, 0.0f, 0.0f);
            traverse(light.getAABB());
        }
    }

    private final List<FloorRORInfo> floorsROR = new ArrayList<>();

    @Override
    protected AABB getBounds(FloorRORInfo ror) {
        return ror.aabb;
    }

    @Override
    protected void onLeafFound(FloorRORInfo ror) {
        Boolean isUpper = currentLight.getPosition().y >= ror.height;

        if (currentRORIsUpper && isUpper) {
            currentLight.setOffset(ror.upperOffset);
        } else if (!currentRORIsUpper && !isUpper) {
            currentLight.setOffset(ror.lowerOffset);
        }
    }
}
