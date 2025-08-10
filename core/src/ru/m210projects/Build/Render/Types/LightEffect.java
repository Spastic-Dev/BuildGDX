package ru.m210projects.Build.Render.Types;

import ru.m210projects.Build.Render.listeners.LightUpdateListener;

public class LightEffect<T extends LightData> {

    public enum State {
        NEW,
        REMOVED,
        ACTIVE
    }

    public T lightData;
    public State state = State.NEW;
    public LightUpdateListener<T> action;

    public LightEffect<T> init(T lightData, LightUpdateListener<T> action) {
        this.lightData = lightData;
        this.state = State.NEW;
        this.action = action;

        return this;
    }

    public void update() {
        if (action != null) {
            state = action.update(lightData);
        }
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }
}
