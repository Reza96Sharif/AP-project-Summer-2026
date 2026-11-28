package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.List;

import Ap.Sut.util.Constants;

public class SnowPeaProjectile {
    private float x, y;
    private float prevX, prevY;  // برای برخورد swept
    private int lane;
    private float damage;
    private float slowDuration;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;
    private boolean finished = false;
    private float speed = 300f;
    private float stateTime = 0;

    private List<? extends Object> targets; // لیست کلی زامبی‌ها

    public SnowPeaProjectile(float startX, float startY, int lane, float damage, float slowDuration,
                             List<? extends Object> targets,
                             PamPlayer pamPlayer, EffectAdder effectAdder) {
        this.x = startX;
        this.y = startY;
        this.prevX = startX;
        this.prevY = startY;
        this.lane = lane;
        this.damage = damage;
        this.slowDuration = slowDuration;
        this.targets = targets;
        this.pamPlayer = pamPlayer;
        this.effectAdder = effectAdder;
        pamPlayer.loadSync(Constants.SNOW_PEA_PROJECTILE_PAM);
    }

    public void update(float delta) {
        if (finished) return;

        prevX = x;
        prevY = y;
        stateTime += delta;
        x += speed * delta;

        // بررسی برخورد با همه‌ی اهداف
        for (Object obj : targets) {
            if (obj instanceof ZombieInstance) {
                ZombieInstance z = (ZombieInstance) obj;
                if (!z.isDead && !z.isDying && z.lane == lane) {
                    if (isHit(z.x, z.y, 40, 60)) {
                        z.takeDamage(damage);
                        z.slowTimer = slowDuration;
                        effectAdder.addEffect(x, y, Constants.SPLAT_SNOW_PEA_PAM, "animation");
                        finished = true;
                        return;
                    }
                }
            } else if (obj instanceof GargantuarZombie) {
                GargantuarZombie g = (GargantuarZombie) obj;
                if (!g.isDead && !g.isDying && g.lane == lane) {
                    if (isHit(g.x, g.y, 80, 120)) {
                        g.takeDamage(damage);
                        g.slowTimer = slowDuration;
                        effectAdder.addEffect(x, y, Constants.SPLAT_SNOW_PEA_PAM, "animation");
                        finished = true;
                        return;
                    }
                }
            } else if (obj instanceof ImpZombie) {
                ImpZombie imp = (ImpZombie) obj;
                if (!imp.isDead && !imp.isDying && imp.lane == lane) {
                    if (isHit(imp.x, imp.y, 30, 50)) {
                        imp.takeDamage(damage);
                        imp.slowTimer = slowDuration;
                        effectAdder.addEffect(x, y, Constants.SPLAT_SNOW_PEA_PAM, "animation");
                        finished = true;
                        return;
                    }
                }
            }
        }

        if (x > Constants.WORLD_WIDTH + 50) {
            finished = true;
        }
    }

    // برخورد swept با جعبه دور زامبی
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
        pamPlayer.draw(batch, Constants.SNOW_PEA_PROJECTILE_PAM, "animation", stateTime, x - 20, y - 20, true, null);
    }

    public boolean isFinished() {
        return finished;
    }
}