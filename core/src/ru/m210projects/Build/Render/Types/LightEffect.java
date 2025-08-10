package ru.m210projects.Build.Render.Types;

import com.badlogic.gdx.math.Vector3;
import ru.m210projects.Build.Render.GdxRender.GDXDynamicLight;
import ru.m210projects.Build.Render.listeners.LightUpdateListener;
import ru.m210projects.Build.Types.Sprite;

public class LightEffect<T extends LightData> {

    public static LightEffect<LightData> DUMMY_LIGHT_EFFECT = new LightEffect<>();

    public enum State {
        NEW,
        REMOVED,
        ACTIVE
    }

    protected int id = -1;
    protected State state = State.NEW;
    protected T lightData; // properties of light (point light or spotlight)
    protected LightUpdateListener<T> action; // to update states, position and direction

    protected Sprite sprite; // sprite pointer
    protected Vector3 pos = new Vector3(); // position of light
    protected Vector3 dir = new Vector3(); // direction of spotlight

    public LightEffect<T> init(T lightData, LightUpdateListener<T> action) {
        this.lightData = lightData;
        this.state = State.NEW;
        this.action = action;

        return this;
    }

    public void update() {
        if (action != null) {
            state = action.update(this);
        }
    }

    public T getLightData() {
        return lightData;
    }

    public LightEffect<T> setSprite(Sprite sprite) {
        this.sprite = sprite;
        return this;
    }

    public Sprite getSprite() {
        return sprite;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setPosition(float x, float y, float z) {
        pos.set(x, y, z);
    }

    public void setSpotDirection(float x, float y, float z) {
        dir.set(x, y, z);
    }

    public void setLightValues(GDXDynamicLight light) {
        lightData.setLightValues(light);

        light.setPosition(pos.x, pos.y, pos.z);
        light.setDirection(dir.x, dir.y, dir.z);
    }
}
