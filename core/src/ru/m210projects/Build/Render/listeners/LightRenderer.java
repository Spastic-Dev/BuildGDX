package ru.m210projects.Build.Render.listeners;

import ru.m210projects.Build.Render.Types.LightEffect;

public interface LightRenderer {

    void onCreateLight(LightEffect<?> effect);

    void onUpdateLight(LightEffect<?> effect);

    void onRemoveLight(LightEffect<?> effect);

}
