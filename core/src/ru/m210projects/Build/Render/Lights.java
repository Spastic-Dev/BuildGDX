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
    private final Pool<LightEffect<? extends LightData>> lightEffectPool = new Pool<>() {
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

    public <T extends LightData> void addLightEffect(T lightData, LightUpdateListener<T> action) {
        //noinspection unchecked
        LightEffect<T> effect = (LightEffect<T>) lightEffectPool.obtain();
        effect.init(lightData, action);
        lightEffects.add(effect);
    }

    public void update(LightRenderer renderer) {
        for (int i = lightEffects.size - 1; i >= 0; i--) {
            LightEffect<?> effect = lightEffects.items[i];

            LightEffect.State state = effect.getState();
            switch (state) {
                case NEW:
                    int id = renderer.onCreateLight(effect.lightData);
                    if (id != -1) {
                        effect.state = LightEffect.State.ACTIVE;
                    } else {
                        effect.state = LightEffect.State.REMOVED;
                    }
                    break;
                case ACTIVE:
                    effect.update();
                    renderer.onUpdateLight(effect.lightData);
                    break;
                case REMOVED:
                    renderer.onRemoveLight(effect.lightData);
                    lightEffectPool.free(lightEffects.removeIndex(i));
                    break;
            }
        }
    }

    public static class SpriteUpdateListener implements LightUpdateListener<LightData> {

        private Sprite pSprite;

        public SpriteUpdateListener setSprite(Sprite pSprite) {
            this.pSprite = pSprite;
            return this;
        }

        @Override
        public LightEffect.State update(LightData lightData) {
            lightData.setPosition(pSprite.getX(), pSprite.getY(), pSprite.getZ());
            if (pSprite.getStatnum() == MAXSTATUS) {
                return LightEffect.State.REMOVED;
            }
            return LightEffect.State.ACTIVE;
        }
    }
}
