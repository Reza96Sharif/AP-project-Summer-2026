package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;

import Ap.Sut.util.Constants;

public class BowlingBulbProjectile {
    private float x, y;
    private float dx, dy;
    private float damage;
    private boolean isPlantFood;
    private String pamPath;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;
    private boolean finished = false;
    private float stateTime = 0;
    private float speed = 250f;
    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;
    private List<Object> hitZombies = new ArrayList<>(); // برای جلوگیری از آسیب دوباره به یک زامبی

    public BowlingBulbProjectile(float startX, float startY, float dxSign, float damage, String pamPath,
                                 boolean isPlantFood,
                                 List<ZombieInstance> basicZombies,
                                 List<GargantuarZombie> gargantuars,
                                 List<ImpZombie> imps,
                                 PamPlayer pamPlayer, EffectAdder effectAdder) {
        this.x = startX;
        this.y = startY;
        this.damage = damage;
        this.isPlantFood = isPlantFood;
        this.pamPath = pamPath;
        this.basicZombies = basicZombies;
        this.gargantuars = gargantuars;
        this.imps = imps;
        this.pamPlayer = pamPlayer;
        this.effectAdder = effectAdder;

        // حرکت اولیه: همیشه به سمت راست (dxSign=1) یا چپ (dxSign=-1)
        this.dx = speed * dxSign;
        this.dy = 80f; // سرعت عمودی اولیه (برای کمانه)
        pamPlayer.loadSync(pamPath);
    }

    public void update(float delta) {
        if (finished) return;
        stateTime += delta;
        x += dx * delta;
        y += dy * delta;

        // کمانه از موانع بالا و پایین
        if (y <= Constants.BOWLINGBULB_TOP_BOUND) {
            y = Constants.BOWLINGBULB_TOP_BOUND;
            dy = -dy; // برگردان جهت عمودی
        } else if (y >= Constants.BOWLINGBULB_BOTTOM_BOUND) {
            y = Constants.BOWLINGBULB_BOTTOM_BOUND;
            dy = -dy;
        }

        // برخورد با زامبی‌ها و کمانه از آن‌ها
        for (ZombieInstance z : basicZombies) {
            if (!z.isDead && !z.isDying && !hitZombies.contains(z) && Math.abs(z.x - x) < 30 && Math.abs(z.y - y) < 30) {
                z.takeDamage(damage);
                hitZombies.add(z); // دیگر به این زامبی آسیب نمی‌زند
                dy = -dy; // کمانه عمودی
                if (isPlantFood) {
                    effectAdder.addEffect(x, y, pamPath, "explosion");
                } else {
                    effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM, "animation");
                }
            }
        }
        for (GargantuarZombie g : gargantuars) {
            if (!g.isDead && !g.isDying && !hitZombies.contains(g) && Math.abs(g.x - x) < 30 && Math.abs(g.y - y) < 30) {
                g.takeDamage(damage);
                hitZombies.add(g);
                dy = -dy;
                if (isPlantFood) {
                    effectAdder.addEffect(x, y, pamPath, "explosion");
                } else {
                    effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM, "animation");
                }
            }
        }
        for (ImpZombie imp : imps) {
            if (!imp.isDead && !imp.isDying && !hitZombies.contains(imp) && Math.abs(imp.x - x) < 30 && Math.abs(imp.y - y) < 30) {
                imp.takeDamage(damage);
                hitZombies.add(imp);
                dy = -dy;
                if (isPlantFood) {
                    effectAdder.addEffect(x, y, pamPath, "explosion");
                } else {
                    effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM, "animation");
                }
            }
        }

        // خارج شدن از صفحه (سمت راست یا چپ)
        if (x > Constants.WORLD_WIDTH + 50 || x < -50 || y < -50 || y > Constants.WORLD_HEIGHT + 50) {
            finished = true;
        }
    }

    public void render(SpriteBatch batch) {
        if (finished) return;
        pamPlayer.draw(batch, pamPath, "animation", stateTime, x - 20, y - 20, true, null);
    }

    public boolean isFinished() {
        return finished;
    }
}