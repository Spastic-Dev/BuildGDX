package ru.m210projects.Build.Render;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import ru.m210projects.Build.Render.Types.LightData;
import ru.m210projects.Build.Render.Types.LightEffect;
import ru.m210projects.Build.Render.listeners.LightRenderer;
import ru.m210projects.Build.Render.listeners.LightUpdateListener;
import ru.m210projects.Build.Types.Sprite;

import static ru.m210projects.Build.Engine.MAXSTATUS;

public class Lights {

    private final Array<LightEffect<?>> lightEffects = new Array<>(false, 16, LightEffect.class);
    private final Pool<LightEffect<? extends LightData>> lightEffectPool = new Pool<LightEffect<? extends LightData>>() {
        @Override
        protected LightEffect<? extends LightData> newObject() {
            return new LightEffect<>();
        }
    };

    public void prepare() {
        for (int i = lightEffects.size - 1; i >= 0; i--) {
            lightEffectPool.free(lightEffects.removeIndex(i));
        }
    }

    public <T extends LightData> LightEffect<T> addLightEffect(T lightData, LightUpdateListener<T> action) {
        //noinspection unchecked
        LightEffect<T> effect = (LightEffect<T>) lightEffectPool.obtain();
        effect.init(lightData, action);
        lightEffects.add(effect);
        return effect;
    }

    public void update(LightRenderer renderer) {
        for (int i = lightEffects.size - 1; i >= 0; i--) {
            LightEffect<?> effect = lightEffects.items[i];

            LightEffect.State state = effect.getState();
            switch (state) {
                case NEW:
                    renderer.onCreateLight(effect);
                    break;
                case ACTIVE:
                    renderer.onUpdateLight(effect);
                    break;
                case REMOVED:
                    renderer.onRemoveLight(effect);
                    lightEffectPool.free(lightEffects.removeIndex(i));
                    break;
            }
        }
    }

    public static class SpriteUpdateListener implements LightUpdateListener<LightData> {

        public static SpriteUpdateListener SPRITE_LIGHT_DATA_LISTENER = new SpriteUpdateListener();

        @Override
        public LightEffect.State update(LightEffect<LightData> effect) {
            Sprite pSprite = effect.getSprite();
            effect.setPosition(pSprite.getX() + effect.getOffsetX(), pSprite.getY() + effect.getOffsetY(), pSprite.getZ() + effect.getOffsetZ());
            if (pSprite.getStatnum() == MAXSTATUS) {
                return LightEffect.State.REMOVED;
            }
            return LightEffect.State.ACTIVE;
        }
    }
}
