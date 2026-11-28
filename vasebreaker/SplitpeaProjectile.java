package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.List;

import Ap.Sut.util.Constants;

public class SplitpeaProjectile {
    private float x, y;
    private float prevX, prevY;
    private int lane;
    private int direction;
    private float damage;
    private List<? extends Object> targets;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;
    private boolean finished = false;
    private float stateTime = 0;
    private float speed = 300f;

    public SplitpeaProjectile(float startX, float startY, int lane, int direction, float damage,
                              List<? extends Object> targets,
                              PamPlayer pamPlayer, EffectAdder effectAdder) {
        this.x = startX;
        this.y = startY;
        this.prevX = startX;
        this.prevY = startY;
        this.lane = lane;
        this.direction = direction;
        this.damage = damage;
        this.targets = targets;
        this.pamPlayer = pamPlayer;
        this.effectAdder = effectAdder;
        pamPlayer.loadSync(Constants.PEA_PROJECTILE_PAM);
        pamPlayer.loadSync(Constants.SPLAT_PEA_PAM);
    }

    public void update(float delta) {
        if (finished) return;
        prevX = x;
        prevY = y;
        stateTime += delta;
        x += direction * speed * delta;

        for (Object obj : targets) {
            if (obj instanceof ZombieInstance) {
                ZombieInstance z = (ZombieInstance) obj;
                if (!z.isDead && !z.isDying && z.lane == lane) {
                    if ((direction == 1 && z.x >= x) || (direction == -1 && z.x <= x)) {
                        if (isHit(z.x, z.y, 40, 60)) {
                            z.takeDamage(damage);
                            effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM, "animation");
                            finished = true;
                            return;
                        }
                    }
                }
            } else if (obj instanceof GargantuarZombie) {
                GargantuarZombie g = (GargantuarZombie) obj;
                if (!g.isDead && !g.isDying && g.lane == lane) {
                    if ((direction == 1 && g.x >= x) || (direction == -1 && g.x <= x)) {
                        if (isHit(g.x, g.y, 80, 120)) {
                            g.takeDamage(damage);
                            effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM, "animation");
                            finished = true;
                            return;
                        }
                    }
                }
            } else if (obj instanceof ImpZombie) {
                ImpZombie imp = (ImpZombie) obj;
                if (!imp.isDead && !imp.isDying && imp.lane == lane) {
                    if ((direction == 1 && imp.x >= x) || (direction == -1 && imp.x <= x)) {
                        if (isHit(imp.x, imp.y, 30, 50)) {
                            imp.takeDamage(damage);
                            effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM, "animation");
                            finished = true;
                            return;
                        }
                    }
                }
            }
        }

        if (x > Constants.WORLD_WIDTH + 50 || x < -50) {
            finished = true;
        }
    }

    private boolean isHit(float zombieX, float zombieY, float zombieW, float zombieH) {
        float projW = 20, projH = 20;
        float minX = Math.min(prevX, x) - projW / 2f;
        float maxX = Math.max(prevX, x) + projW / 2f;
        float minY = Math.min(prevY, y) - projH / 2f;
        float maxY = Math.max(prevY, y) + projH / 2f;

        float zMinX = zombieX - zombieW / 2f;
        float zMaxX = zombieX + zombieW / 2f;
        float zMinY = zombieY - zombieH / 2f;
        float zMaxY = zombieY + zombieH / 2f;

        return (minX <= zMaxX && maxX >= zMinX) && (minY <= zMaxY && maxY >= zMinY);
    }

    public void render(SpriteBatch batch) {
        if (finished) return;
        pamPlayer.draw(batch, Constants.PEA_PROJECTILE_PAM, "animation", stateTime, x - 20, y - 20, true, null);
    }

    public boolean isFinished() {
        return finished;
    }
}