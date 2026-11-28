package Ap.Sut.view.menus;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import pvz.libpvz.pam.PamPlayer;

public class PamAnimationActor extends Actor {
    private final PamPlayer pamPlayer;
    private final String pamPath;
    private final String animName;
    private float stateTime = 0f;
    private boolean loop;
    private float scale = 1f;
    private float offsetX = 0f;
    private float offsetY = 0f;

    public PamAnimationActor(PamPlayer pamPlayer, String pamPath, String animName, boolean loop) {
        this.pamPlayer = pamPlayer;
        this.pamPath = pamPath;
        this.animName = animName;
        this.loop = loop;
        setWidth(90);
        setHeight(90);
    }

    public void setScale(float scale) {
        this.scale = scale;
    }

    public void setOffset(float x, float y) {
        this.offsetX = x;
        this.offsetY = y;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        stateTime += delta;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);

        float x = getX() + getWidth() / 2f + offsetX;
        float y = getY() + getHeight() / 2f + offsetY;
        float w = getWidth();
        float h = getHeight();

        // ===== دقیقاً مثل GamePlayView =====
        batch.end();
        com.badlogic.gdx.math.Matrix4 oldTransform = batch.getTransformMatrix().cpy();
        com.badlogic.gdx.math.Matrix4 newTransform = oldTransform.cpy();
        newTransform.scale(scale, scale, 1.0f);
        batch.setTransformMatrix(newTransform);
        batch.begin();

        // رسم انیمیشن با PAM (دقیقاً مثل بقیه جاها)
        pamPlayer.draw(batch, pamPath, animName, stateTime, x / scale, y / scale, loop);

        batch.end();
        batch.setTransformMatrix(oldTransform);
        batch.begin();
    }
}
