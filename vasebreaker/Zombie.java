package Ap.Sut.vasebreaker;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public interface Zombie {
    void takeDamage(float dmg);
    boolean isDead();
    boolean isDying();
    float getX();
    float getY();
    int getLane();
    void applySlow(float duration);
    void update(float delta, boolean eating);   // برای حرکت و خوردن
    void updateDeath(float delta);              // برای انیمیشن مرگ
    void render(SpriteBatch batch);             // برای رسم
}