package Ap.Sut.vasebreaker;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.List;

public interface Plant {
    void update(float delta);
    void render(SpriteBatch batch);
    void takeDamage(float dmg);
    boolean isDead();
    int getRow();
    int getCol();
    void applyPlantFood(List<? extends Object> targets, PamPlayer pamPlayer);
    void shoot(List<? extends Object> targets, PamPlayer pamPlayer);
}