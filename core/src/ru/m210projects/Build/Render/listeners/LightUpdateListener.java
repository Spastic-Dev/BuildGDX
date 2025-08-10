package ru.m210projects.Build.Render.listeners;

import ru.m210projects.Build.Render.Types.LightData;
import ru.m210projects.Build.Render.Types.LightEffect;

public interface LightUpdateListener<T extends LightData> {
    LightEffect.State update(LightEffect<T> effect);
}
