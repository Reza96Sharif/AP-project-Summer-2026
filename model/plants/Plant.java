package Ap.Sut.model.plants;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.projectiles.Projectile;
import Ap.Sut.model.tiles.GraveTile;
import Ap.Sut.model.tiles.Tile;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.special.ZombossZombie; // ← اضافه شد

import java.util.ArrayList;
import java.util.List;

public class Plant {

    // ==================== فیلدهای اصلی (protected) ====================
    protected String name;
    protected int sunCost;
    protected int maxHealth;
    protected int initialMaxHealth; // سلامتی اولیه (برای محاسبه نسبت وال‌نات)
    protected int damage;
    protected int cooldown;
    protected PlantCategory category;
    protected List<PlantTag> tags;
    protected int level = 1;
    protected int x, y;
    protected boolean isAlive = true;
    protected boolean isBoosted = false;
    protected boolean isUnlocked = false;
    protected Game gameRef;

    // ==================== فیلدهای شلیک ====================
    protected float shootTimer = 0f;
    protected float shootInterval = 1.5f; // فاصله شلیک (قابل تغییر در زیرکلاس‌ها)

    // ==================== فیلدهای انیمیشن شلیک ====================
    protected boolean isShooting = false;
    protected float shootAnimTimer = 0f;
    protected static final float SHOOT_ANIM_DURATION = 0.25f;

    // ==================== فیلدهای انیمیشن ====================
    protected String idleAnimName = "idle";
    protected String shootAnimName = "shoot";

    // ==================== فیلدهای تایمر ====================
    protected int actionTimer = 0;

    // ==================== فیلدهای شلیک چندگانه ====================
    protected int shotsPerAttack = 1;
    protected int shotsFired = 0;
    protected float multiShotTimer = 0f;
    protected boolean isMultiShooting = false;
    protected float multiShotDelay = 0.15f;

    // ==================== سازنده‌ها ====================

    public Plant() {
        this.tags = new ArrayList<>();
        this.initialMaxHealth = 0;
    }

    public Plant(String name, int sunCost, int maxHealth, int damage, int cooldown,
                 PlantCategory category, List<PlantTag> tags) {
        this.name = name;
        this.sunCost = sunCost;
        this.maxHealth = maxHealth;
        this.initialMaxHealth = maxHealth;
        this.damage = damage;
        this.cooldown = cooldown;
        this.category = category;
        this.tags = (tags != null) ? new ArrayList<>(tags) : new ArrayList<>();
        this.level = 1;
        this.isAlive = true;
    }

    // ==================== متد شلیک ====================

    public void setShotsPerAttack(int shots) {
        this.shotsPerAttack = shots;
    }

    public int getShotsPerAttack() {
        return shotsPerAttack;
    }

    public void update(float delta) {
        if (!isAlive) return;
        if (category != PlantCategory.SHOOTER) return;
        if (gameRef == null) return;

        // ========== حالت شلیک چندگانه ==========
        if (isMultiShooting) {
            multiShotTimer += delta;
            if (multiShotTimer >= multiShotDelay) {
                multiShotTimer = 0f;
                shotsFired++;

                boolean isIce = hasTag(PlantTag.ICE);
                boolean isFire = hasTag(PlantTag.FIRE);

                float offsetY = (shotsFired == 1) ? 0f : 0.15f;
                Projectile proj = new Projectile(
                        this.x + 0.5f,
                        this.y + offsetY,
                        this.y,
                        this.damage,
                        isIce,
                        isFire
                );
                gameRef.addProjectile(proj);

                if (shotsFired >= shotsPerAttack) {
                    isMultiShooting = false;
                    shotsFired = 0;
                }
            }
            return;
        }

        // ========== بررسی هدف ==========
        boolean hasTarget = false;
        for (Zombie zombie : gameRef.getActiveZombies()) {
            if (!zombie.isAlive()) continue;
            if (zombie.getLane() != this.y) continue;
            if (zombie.getPositionX() <= this.x) continue;
            hasTarget = true;
            break;
        }

        // ========== بررسی زامباس (اگر در حالت باس هستیم) ==========
        if (!hasTarget && gameRef.isBossStage() && gameRef.getBossZombie() != null) {
            ZombossZombie boss = gameRef.getBossZombie();
            if (boss.isAlive() && (boss.getTopRow() == this.y || boss.getBottomRow() == this.y) &&
                    boss.getPositionX() > this.x) {
                hasTarget = true;
            }
        }

        if (!hasTarget) {
            Tile[][] grid = gameRef.getGrid();
            if (grid != null) {
                for (int col = this.x + 1; col < 9; col++) {
                    Tile tile = grid[this.y][col];
                    if (tile instanceof GraveTile) {
                        GraveTile grave = (GraveTile) tile;
                        if (!grave.isDestroyed()) {
                            hasTarget = true;
                            break;
                        }
                    }
                }
            }
        }

        if (!hasTarget) return;

        // ========== شلیک ==========
        shootTimer += delta;
        if (shootTimer >= shootInterval) {
            shootTimer = 0f;

            if (shotsPerAttack > 1) {
                boolean isIce = hasTag(PlantTag.ICE);
                boolean isFire = hasTag(PlantTag.FIRE);
                Projectile proj1 = new Projectile(
                        this.x + 0.5f,
                        this.y,
                        this.y,
                        this.damage,
                        isIce,
                        isFire
                );
                gameRef.addProjectile(proj1);

                isMultiShooting = true;
                multiShotTimer = 0f;
                shotsFired = 1;
            } else {
                boolean isIce = hasTag(PlantTag.ICE);
                boolean isFire = hasTag(PlantTag.FIRE);
                Projectile proj = new Projectile(
                        this.x + 0.5f,
                        this.y,
                        this.y,
                        this.damage,
                        isIce,
                        isFire
                );
                gameRef.addProjectile(proj);
            }

            setShooting(true);
        }
    }

    // ==================== منطق ارتقا ====================

    public void setLevel(int level) {
        this.level = level;
        applyLevelBuffs();
    }

    public void upgrade() {
        this.level++;
        applyLevelBuffs();
    }

    protected void applyLevelBuffs() {
        if (level > 1) {
            double multiplier = 1.0 + (0.2 * (level - 1));
            this.damage = (int) (this.damage * multiplier);
            this.maxHealth = (int) (this.maxHealth * multiplier);
        }
    }

    // ==================== انیمیشن شلیک ====================

    public void setShooting(boolean shooting) {
        this.isShooting = shooting;
        if (shooting) {
            shootAnimTimer = SHOOT_ANIM_DURATION;
        }
    }

    public boolean isShooting() {
        return isShooting;
    }

    public void updateShootAnimation(float delta) {
        if (isShooting) {
            shootAnimTimer -= delta;
            if (shootAnimTimer <= 0) {
                isShooting = false;
            }
        }
    }

    // ==================== منطق غذای گیاه ====================

    public void onPlantFood() {
        System.out.println("🌱 " + name + " (Level " + level + ") activated BOOST/PlantFood!");

        if (category == null) return;

        switch (category) {
            case SUN_PRODUCER:
                if (gameRef != null && gameRef.getSunManager() != null) {
                    int bonusSun = 150 + (level * 10);
                    gameRef.getSunManager().addSun(bonusSun);
                    System.out.println("☀️ " + name + " generated " + bonusSun + " sun from Boost!");
                }
                break;

            case SHOOTER:
                this.damage *= 2;
                System.out.println("🔫 " + name + " doubled its damage for boosted barrage!");
                break;

            case WALL:
                this.maxHealth *= 2;
                System.out.println("🛡️ " + name + " gained double max health!");
                break;

            case EXPLOSIVE:
                this.damage *= 3;
                System.out.println("💥 " + name + " explosive damage tripled!");
                break;

            default:
                this.damage = (int) (this.damage * 1.5);
                break;
        }
    }

    // ==================== متدهای بازی ====================

    public void plant(int x, int y) {
        this.x = x;
        this.y = y;
        this.isAlive = true;
    }

    public void takeDamage(int dmg) {
        if (isAlive) {
            maxHealth -= dmg;
            if (maxHealth <= 0) {
                maxHealth = 0;
                isAlive = false;
            }
        }
    }

    public void onTick() {
        if (!isAlive) return;

        actionTimer++;

        if (category == PlantCategory.SUN_PRODUCER && actionTimer >= 300) {
            actionTimer = 0;
            if (gameRef != null) {
                gameRef.plantProducedSun(x, y);
                System.out.println("☀️ " + name + " produced sun at (" + x + ", " + y + ")");
            }
        }
    }

    // ==================== انتخاب انیمیشن (وال‌نات + بقیه) ====================

    public String getCurrentAnimation() {
        if (!"WallNut".equals(name)) {
            return isShooting ? shootAnimName : idleAnimName;
        }

        if (initialMaxHealth == 0) {
            initialMaxHealth = maxHealth;
        }

        float healthRatio = (float) this.maxHealth / this.initialMaxHealth;

        if (healthRatio > 0.8f) {
            return "idle";
        } else if (healthRatio > 0.6f) {
            return "idle2";
        } else if (healthRatio > 0.4f) {
            return "damage";
        } else if (healthRatio > 0.2f) {
            return "damage2";
        } else {
            return "damage3";
        }
    }

    // ==================== Getters & Setters ====================

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getSunCost() { return sunCost; }
    public void setSunCost(int sunCost) { this.sunCost = sunCost; }

    public int getMaxHealth() { return maxHealth; }
    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
        if (this.initialMaxHealth == 0) {
            this.initialMaxHealth = maxHealth;
        }
    }

    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }

    public int getCooldown() { return cooldown; }
    public void setCooldown(int cooldown) { this.cooldown = cooldown; }

    public PlantCategory getCategory() { return category; }
    public void setCategory(PlantCategory category) { this.category = category; }

    public List<PlantTag> getTags() { return tags; }
    public void setTags(List<PlantTag> tags) { this.tags = tags; }

    public boolean hasTag(PlantTag tag) {
        return tags != null && tags.contains(tag);
    }

    public int getLevel() { return level; }
    public int getX() { return x; }
    public int getY() { return y; }

    public boolean isAlive() { return isAlive; }
    public void setAlive(boolean alive) { this.isAlive = alive; }

    public boolean isBoosted() { return isBoosted; }
    public void setBoosted(boolean boosted) { this.isBoosted = boosted; }

    public boolean isUnlocked() { return isUnlocked; }
    public void setUnlocked(boolean unlocked) { this.isUnlocked = unlocked; }

    public Game getGameRef() { return gameRef; }
    public void setGameRef(Game gameRef) { this.gameRef = gameRef; }

    public String getIdleAnimName() { return idleAnimName; }
    public void setIdleAnimName(String idleAnimName) { this.idleAnimName = idleAnimName; }

    public String getShootAnimName() { return shootAnimName; }
    public void setShootAnimName(String shootAnimName) { this.shootAnimName = shootAnimName; }

    public int getUpgradeCostCoins() { return 100 * level; }
    public int getUpgradeCostSeedPackets() { return 5 + (level - 1) * 2; }

    // ========== متدهای اضافی برای دسترسی به فیلدهای شلیک ==========
    public float getShootInterval() { return shootInterval; }
    public void setShootInterval(float shootInterval) { this.shootInterval = shootInterval; }
}