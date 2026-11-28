package Ap.Sut.model.plants;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.projectiles.Projectile;
import Ap.Sut.model.zombies.Zombie;

import java.util.Arrays;
import java.util.List;
import Ap.Sut.model.tiles.Tile;
import Ap.Sut.model.tiles.GraveTile;
public class FirePeashooter extends Plant {

    private float shootTimer = 0f;
    private static final float SHOOT_INTERVAL = 1.5f;

    public FirePeashooter() {
        super("FirePeashooter", 175, 300, 40, 5,
                PlantCategory.SHOOTER, Arrays.asList(PlantTag.FIRE, PlantTag.PEA));
        // انیمیشن‌ها (در صورت وجود)
        this.setIdleAnimName("idle");
        this.setShootAnimName("shoot");
    }

    // ========== لول‌بندی اختصاصی ==========
    @Override
    public void applyLevelBuffs() {
        int level = getLevel();
        switch (level) {
            case 1:
                this.damage = 40;
                this.maxHealth = 300;
                this.sunCost = 175;
                break;
            case 2:
                this.damage = 60;   // +20 از پایه
                this.maxHealth = 300;
                this.sunCost = 175;
                break;
            case 3:
                this.damage = 60;   // همچنان ۶۰ (یا می‌تونی بیشتر کنی، ولی طبق گفته فقط جان +۲۰۰)
                this.maxHealth = 500; // +200 از پایه
                this.sunCost = 175;
                break;
            case 4:
                this.damage = 60;
                this.maxHealth = 500;
                this.sunCost = 150; // -25 از پایه
                break;
            default:
                super.applyLevelBuffs(); // برای لول‌های بالاتر از ۴، از فرمول عمومی استفاده کن
        }
    }

    // ========== رفتار شلیک ==========
    @Override
    public void update(float delta) {
        if (!isAlive() || gameRef == null) return;

        shootTimer += delta;
        if (shootTimer >= SHOOT_INTERVAL) {
            if (hasTargetInLane()) {
                shootTimer = 0f;
                fireFirePea();
            }
        }

        // کاهش یخ‌زدگی گیاهان اطراف (اختیاری)
        thawNearbyPlants();
    }

    private boolean hasTargetInLane() {
        // ۱. بررسی زامبی‌ها
        for (Zombie z : gameRef.getActiveZombies()) {
            if (z.isAlive() && z.getLane() == getY() && z.getPositionX() > getX()) {
                return true;
            }
        }

        // ۲. بررسی قبرها (GraveTile)
        Tile[][] grid = gameRef.getGrid();
        if (grid != null) {
            for (int col = getX() + 1; col < 9; col++) { // از جلوی گیاه تا انتهای ردیف
                Tile tile = grid[getY()][col];
                if (tile instanceof GraveTile) {
                    GraveTile grave = (GraveTile) tile;
                    if (!grave.isDestroyed()) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void fireFirePea() {
        Projectile proj = new Projectile(
                this.getX() + 0.5f,
                this.getY(),
                this.getY(),
                this.getDamage(),
                false,  // isIce
                true    // isFire
        );
        gameRef.addProjectile(proj);
        setShooting(true);
    }

    private void thawNearbyPlants() {
        // اگر متد کاهش یخ در Game موجود است، اینجا صدا بزن
        // gameRef.increaseFreezeLevel(this, -1);
    }

    @Override
    public void onPlantFood() {
        System.out.println("🔥 Fire Peashooter activated Plant Food! Fire trail!");
        if (gameRef != null) {
            for (Zombie z : gameRef.getActiveZombies()) {
                if (z.isAlive() && z.getLane() == getY()) {
                    z.takeDamage(1800);
                }
            }
        }
        // مثل Jalapeno عمل می‌کنه (گیاه می‌میره)
        this.maxHealth = 0;
        this.setAlive(false);
    }
}