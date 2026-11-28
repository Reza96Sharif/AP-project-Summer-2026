package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.List;

import Ap.Sut.util.Constants;

public class RotorutabagaProjectile {
    private float x, y;
    private float prevX, prevY;
    private boolean isPlantFood;
    private List<? extends Object> targets;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;
    private boolean finished = false;
    private float stateTime = 0;
    private float dx, dy;
    private float speed = 200f;
    private String pamPath;

    // تعداد مراحل حرکت برای برخورد دقیق
    private static final int SUB_STEPS = 10;

    public RotorutabagaProjectile(float startX, float startY, float slope, boolean isPlantFood,
                                  List<? extends Object> targets,
                                  PamPlayer pamPlayer, EffectAdder effectAdder, float dxSign) {
        this.x = startX;
        this.y = startY;
        this.prevX = startX;
        this.prevY = startY;
        this.isPlantFood = isPlantFood;
        this.targets = targets;
        this.pamPlayer = pamPlayer;
        this.effectAdder = effectAdder;

        this.pamPath = isPlantFood ? Constants.ROTORUTABAGA_PROJECTILE2_PAM : Constants.ROTORUTABAGA_PROJECTILE1_PAM;
        pamPlayer.loadSync(pamPath);

        float denom = (float) Math.sqrt(1 + slope * slope);
        float baseDx = speed / denom;
        this.dx = baseDx * dxSign;
        this.dy = slope * this.dx;
    }

    public void update(float delta) {
        if (finished) return;

        float startX = x;
        float startY = y;
        float stepX = dx * delta;
        float stepY = dy * delta;

        // ===== پرینت دیباگ =====

        // ===== پایان پرینت =====

        for (int i = 1; i <= SUB_STEPS; i++) {
            float subStartX = startX + (stepX * (i - 1)) / SUB_STEPS;
            float subStartY = startY + (stepY * (i - 1)) / SUB_STEPS;
            float subEndX = startX + (stepX * i) / SUB_STEPS;
            float subEndY = startY + (stepY * i) / SUB_STEPS;

            // ===== پرینت دیباگ =====

            // ===== پایان پرینت =====

            if (checkCollision(subStartX, subStartY, subEndX, subEndY)) {

                finished = true;
                return;
            }
        }

        // به‌روزرسانی نهایی
        x = startX + stepX;
        y = startY + stepY;
        stateTime += delta;

        // ===== پرینت دیباگ =====

        // ===== پایان پرینت =====

        if (x > Constants.WORLD_WIDTH + 50 || x < -50 || y > Constants.WORLD_HEIGHT + 50 || y < -50) {
            finished = true;
        }
    }

    private boolean checkCollision(float startX, float startY, float endX, float endY) {
        // ===== پرینت دیباگ =====

        // ===== پایان پرینت =====

        for (Object obj : targets) {
            if (obj instanceof ZombieInstance) {
                ZombieInstance z = (ZombieInstance) obj;
                if (!z.isDead && !z.isDying) {
                    boolean hit = isHit(startX, startY, endX, endY, z.x, z.y, 60, 90);
                    // ===== پرینت دیباگ =====

                    // ===== پایان پرینت =====
                    if (hit) {
                        z.takeDamage(isPlantFood ? Constants.ROTORUTABAGA_PLANTFOOD_DAMAGE : Constants.ROTORUTABAGA_DAMAGE);
                        effectAdder.addEffect(endX, endY, Constants.ROTORUTABAGA_PROJECTILE_HIT_PAM, "animation");
                        return true;
                    }
                }
            } else if (obj instanceof GargantuarZombie) {
                GargantuarZombie g = (GargantuarZombie) obj;
                if (!g.isDead && !g.isDying) {
                    boolean hit = isHit(startX, startY, endX, endY, g.x, g.y, 100, 140);
                    // ===== پرینت دیباگ =====

                    // ===== پایان پرینت =====
                    if (hit) {
                        g.takeDamage(isPlantFood ? Constants.ROTORUTABAGA_PLANTFOOD_DAMAGE : Constants.ROTORUTABAGA_DAMAGE);
                        effectAdder.addEffect(endX, endY, Constants.ROTORUTABAGA_PROJECTILE_HIT_PAM, "animation");
                        return true;
                    }
                }
            } else if (obj instanceof ImpZombie) {
                ImpZombie imp = (ImpZombie) obj;
                if (!imp.isDead && !imp.isDying) {
                    boolean hit = isHit(startX, startY, endX, endY, imp.x, imp.y, 40, 60);
                    // ===== پرینت دیباگ =====

                    // ===== پایان پرینت =====
                    if (hit) {
                        imp.takeDamage(isPlantFood ? Constants.ROTORUTABAGA_PLANTFOOD_DAMAGE : Constants.ROTORUTABAGA_DAMAGE);
                        effectAdder.addEffect(endX, endY, Constants.ROTORUTABAGA_PROJECTILE_HIT_PAM, "animation");
                        return true;
                    }
                }
            } else {
                // ===== پرینت دیباگ =====

                // ===== پایان پرینت =====
            }
        }
        return false;
    }

    private boolean isHit(float startX, float startY, float endX, float endY,
                          float zombieX, float zombieY, float zombieW, float zombieH) {
        float projW = 24, projH = 24;
        float minX = Math.min(startX, endX) - projW / 2f;
        float maxX = Math.max(startX, endX) + projW / 2f;
        float minY = Math.min(startY, endY) - projH / 2f;
        float maxY = Math.max(startY, endY) + projH / 2f;

        float zMinX = zombieX - zombieW / 2f;
        float zMaxX = zombieX + zombieW / 2f;
        float zMinY = zombieY - zombieH / 2f;
        float zMaxY = zombieY + zombieH / 2f;

        return (minX <= zMaxX && maxX >= zMinX) && (minY <= zMaxY && maxY >= zMinY);
    }

    public void render(SpriteBatch batch) {
        if (finished) return;
        pamPlayer.draw(batch, pamPath, "animation", stateTime, x - 20, y - 20, true, null);
    }

    public boolean isFinished() {
        return finished;
    }
}