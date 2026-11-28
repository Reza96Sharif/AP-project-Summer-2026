package Ap.Sut.model.projectiles;

import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantTag;
import Ap.Sut.model.tiles.GraveTile;
import Ap.Sut.model.tiles.Tile;
import Ap.Sut.model.zombies.Effect;
import Ap.Sut.model.zombies.EffectType;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.special.ExplorerZombie;
import Ap.Sut.model.zombies.special.ImpDragonZombie; // اضافه شد
import java.util.List;

public class Projectile {
    private float x, y;
    private int lane;
    private float speed = 2.4f; // سرعت حرکت افقی
    private int damage;
    private boolean active = true;
    private boolean isIce;
    private boolean isFire;
    private int COLS = 9;

    public Projectile(float startX, float startY, int lane, int damage, boolean isIce, boolean isFire) {
        this.x = startX;
        this.y = startY;
        this.lane = lane;
        this.damage = damage;
        this.isIce = isIce;
        this.isFire = isFire;
    }

    public void update(int ticks, List<Zombie> zombies, Tile[][] grid) {
        if (!active) return;

        // حرکت به اندازه‌ی ticks (هر تیک = ۰.۱ ثانیه)
        x += speed * (ticks * 0.1f);

        // خروج از صفحه (سمت راست)
        if (x > 10.0f) {
            active = false;
            return;
        }

        int col = (int) Math.floor(x);
        if (col >= 0 && col < COLS) {
            // ۱. برخورد با قبر (Grave)
            Tile tile = grid[lane][col];
            if (tile instanceof GraveTile) {
                GraveTile grave = (GraveTile) tile;
                if (!grave.isDestroyed()) {
                    grave.takeDamage(damage);
                    active = false;
                    System.out.println("💥 Projectile hit grave at (" + col + ", " + lane + ")");
                    return;
                }
            }

            // ۲. برخورد با زامبی
            for (Zombie zombie : zombies) {
                if (!zombie.isAlive()) continue;
                if (zombie.getLane() != lane) continue;
                if (Math.abs(zombie.getPositionX() - x) < 0.3f) {
                    // ===== ایمپ اژدها در برابر آتش مصون است =====
                    if (zombie instanceof ImpDragonZombie && isFire) {
                        active = false; // پرتابه از بین می‌رود ولی آسیبی نمی‌زند
                        System.out.println("🔥 ImpDragon is immune to fire! Projectile vanished.");
                        return;
                    }

                    int finalDamage = damage;
                    if (isFire) finalDamage *= 2;
                    zombie.takeDamage(finalDamage);

                    // ===== منطق خاص Explorer =====
                    if (zombie instanceof ExplorerZombie) {
                        ExplorerZombie explorer = (ExplorerZombie) zombie;
                        if (isIce) {
                            explorer.extinguishTorch();
                            System.out.println("🧊 Explorer's torch extinguished!");
                        } else if (isFire) {
                            explorer.lightTorch();
                            System.out.println("🔥 Explorer's torch relit!");
                        }
                    }

                    if (isIce) {
                        zombie.addEffect(new Effect(EffectType.CHILLED, 50));
                    }
                    active = false;
                    System.out.println("💥 Projectile hit " + zombie.getName() + " at (" + col + ", " + lane + ")");
                    return;
                }
            }
        }
    }

    // ===== متد جدید برای غیرفعال کردن پرتابه (مثلاً بعد از برخورد با باس) =====
    public void setInactive() {
        this.active = false;
    }

    // Getters
    public float getX() { return x; }
    public float getY() { return y; }
    public int getLane() { return lane; }
    public boolean isActive() { return active; }
    public boolean isIce() { return isIce; }
    public boolean isFire() { return isFire; }
    public int getDamage() { return damage; }
}