package ru.m210projects.Build.Render.listeners;

import ru.m210projects.Build.Render.Types.LightData;

public interface LightRenderer {

    int onCreateLight(LightData light);

    void onUpdateLight(LightData light);

    void onRemoveLight(LightData light);

}
