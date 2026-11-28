package Ap.Sut.view.animation;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.util.HashMap;
import java.util.Map;

public class PlantAnimationController {

    // حالات مختلف انیمیشن گیاه
    public enum AnimState {
        ENTER, IDLE, SHOUT, EXIT
    }

    private AnimState currentState = AnimState.ENTER;
    private float stateTime = 0f;

    // نگهداری انیمیشن‌های مختلف هر گیاه (مثلا Sunflower)
    private Map<AnimState, Animation<TextureRegion>> animations = new HashMap<>();

    public void addAnimation(AnimState state, Animation<TextureRegion> animation) {
        animations.put(state, animation);
    }

    public void update(float delta) {
        stateTime += delta;

        // اگر انیمیشن ورود تمام شد، به صورت خودکار به حالت Idle برو
        if (currentState == AnimState.ENTER && animations.containsKey(AnimState.ENTER)) {
            if (animations.get(AnimState.ENTER).isAnimationFinished(stateTime)) {
                setState(AnimState.IDLE);
            }
        }
    }

    public void setState(AnimState newState) {
        if (this.currentState != newState && animations.containsKey(newState)) {
            this.currentState = newState;
            this.stateTime = 0f; // ریست کردن تایمر برای انیمیشن جدید
        }
    }

    public void render(Batch batch, float x, float y, float width, float height) {
        Animation<TextureRegion> currentAnim = animations.get(currentState);
        if (currentAnim == null) {
            // اگر انیمیشنی برای این حالت نبود، حالت پیش‌فرض (Idle) را بیاور
            currentAnim = animations.get(AnimState.IDLE);
        }

        if (currentAnim != null) {
            TextureRegion frame = currentAnim.getKeyFrame(stateTime, currentState == AnimState.IDLE);
            batch.draw(frame, x, y, width, height);
        }
    }
}
