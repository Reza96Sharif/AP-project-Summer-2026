package Ap.Sut.model.game;

import Ap.Sut.model.game.LawnMower;
import Ap.Sut.model.game.SunManager;
import Ap.Sut.model.game.TickManager;
import Ap.Sut.model.game.Wave;
import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.plants.PlantTag;
import Ap.Sut.model.plants.PlantCategory;
import Ap.Sut.model.projectiles.Projectile;
import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.stages.special.ConveyorBeltStage;
import Ap.Sut.model.tiles.*;
import Ap.Sut.model.zombies.Effect;
import Ap.Sut.model.zombies.EffectType;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.ZombieFactory;
import Ap.Sut.model.zombies.special.*;
import Ap.Sut.model.user.User;

import com.badlogic.gdx.graphics.Texture; // اضافه شد

import java.util.*;

public class Game {
    private List<String> availablePlants;
    private List<String> boostedPlants = new ArrayList<>();

    private Tile[][] grid;
    private List<Wave> waves;
    private int currentWaveIndex;
    private SunManager sunManager;
    private TickManager tickManager;
    private List<LawnMower> lawnMowers;
    private List<Plant> plants;
    private List<Zombie> activeZombies;
    private int plantFoods;
    private boolean isGameOver;
    private boolean isWin;
    private Random random;
    private int difficulty;

    private int coinsEarned = 0;
    private int diamondsEarned = 0;
    private int mewoPointsEarned = 0;

    private String currentChapterName;
    private boolean isNightStage;
    private int waterLevel;
    private int maxWaterLevel;
    private Map<Plant, Integer> plantFreezeLevel;
    private static final int MAX_FREEZE_LEVEL = 3;

    private int wizardCooldown = 0;
    private int hunterCooldown = 0;
    private int fishermanCooldown = 0;
    private int deadLineX = -1;

    private User currentUser;

    private boolean isConveyorBelt = false;
    private ConveyorBeltStage conveyorBeltStage = null;

    // ===== نوع مرحله =====
    private String stageType = "Normal";

    // ===== فیلدهای مخصوص مرحله باس =====
    private boolean isBossStage = false;
    private ZombossZombie bossZombie = null;

    // ===== فیلدهای موشک =====
    private List<RocketEffect> activeRockets = new ArrayList<>();
    private Texture rocketTexture; // تکسچر موشک

    private Map<String, Float> plantCooldowns = new HashMap<>();
    private static final float TICK_INTERVAL = 0.1f;
    private int totalDamageLastInterval;
    private int tickCountSinceLastLog;
    private static final int DAMAGE_LOG_TICKS = 100;
    private float accumulatedTime = 0f;
    private static final float TICK_DURATION = 0.1f;
    private static final int ROWS = 5;
    private static final int COLS = 9;
    private List<Projectile> activeProjectiles = new ArrayList<>();

    // ===== ثابت‌های کمکی =====
    private static final float GRID_START_X = 530f;
    private static final float GRID_START_Y = 80f;
    private static final float CELL_WIDTH = 82f;
    private static final float CELL_HEIGHT = 94f;

    private List<Zombie> dyingZombies = new ArrayList<>();

    public Game(int difficulty) {
        this.availablePlants = new ArrayList<>();
        this.difficulty = difficulty;
        this.grid = new Tile[ROWS][COLS];
        this.waves = new ArrayList<>();
        this.currentWaveIndex = 0;
        this.sunManager = new SunManager();
        this.tickManager = new TickManager();
        this.lawnMowers = new ArrayList<>();
        this.plants = new ArrayList<>();
        this.activeZombies = new ArrayList<>();
        this.plantFoods = 0;
        this.isGameOver = false;
        this.isWin = false;
        this.random = new Random();
        this.currentUser = null;

        this.totalDamageLastInterval = 0;
        this.tickCountSinceLastLog = 0;

        this.currentChapterName = "AncientEgypt";
        this.isNightStage = false;
        this.waterLevel = 2;
        this.maxWaterLevel = 3;
        this.plantFreezeLevel = new HashMap<>();
        this.stageType = "Normal";
        this.isBossStage = false;
        this.bossZombie = null;
        this.activeRockets = new ArrayList<>();
        this.rocketTexture = null;

        initializeGrid();
        initializeLawnMowers();
    }

    // ========== متدهای تنظیم ==========
    public void setUser(User user) { this.currentUser = user; }

    public void setChapter(String chapterName) {
        this.currentChapterName = chapterName;
        if ("DarkAges".equals(chapterName) || isNightStage) {
            sunManager.setNightMode(true);
        } else {
            sunManager.setNightMode(false);
        }
        if ("BigWaveBeach".equals(chapterName)) {
            this.waterLevel = 2;
            this.maxWaterLevel = 4;
        } else {
            this.waterLevel = 0;
            this.maxWaterLevel = 0;
        }
        initializeGrid();
    }

    public void setNightStage(boolean night) {
        this.isNightStage = night;
        if (night || "DarkAges".equals(currentChapterName)) {
            sunManager.setNightMode(true);
        }
    }

    public void setAvailablePlants(List<String> plants) { this.availablePlants = new ArrayList<>(plants); }
    public List<String> getAvailablePlants() { return availablePlants; }

    public void setDeadLine(int x) {
        this.deadLineX = x;
        System.out.println("🚫 Dead Line set at column " + x);
    }

    public String getChapterName() { return currentChapterName; }

    // ========== متدهای نوار نقاله ==========
    public void setConveyorBelt(boolean isConveyorBelt) {
        this.isConveyorBelt = isConveyorBelt;
        if (isConveyorBelt) {
            System.out.println("🔧 Conveyor Belt mode activated: Plants are FREE to plant!");
        }
    }

    public void setConveyorBeltStage(ConveyorBeltStage stage) { this.conveyorBeltStage = stage; }

    // ========== تنظیم نوع مرحله ==========
    public void setStageType(String stageType) { this.stageType = stageType; }
    public String getStageType() { return stageType; }

    // ========== متدهای مخصوص مرحله باس ==========
    public void setBossStage(boolean bossStage) {
        this.isBossStage = bossStage;
        if (bossStage) {
            setConveyorBelt(true);
        }
    }

    public boolean isBossStage() { return isBossStage; }

    public void setBossZombie(ZombossZombie boss) { this.bossZombie = boss; }
    public ZombossZombie getBossZombie() { return bossZombie; }

    // متد نابود کردن گیاه در خانه مشخص (برای موشک زامباس)
    public void destroyPlantAt(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) return;
        Tile tile = grid[row][col];
        if (tile != null && tile.getPlant() != null && tile.getPlant().isAlive()) {
            tile.getPlant().takeDamage(9999);
            plants.remove(tile.getPlant());
            plantFreezeLevel.remove(tile.getPlant());
            tile.setPlant(null);
            System.out.println("💥 Plant destroyed at (" + col + ", " + row + ")");
        }
    }

    // ========== متدهای موشک ==========
    public void setRocketTexture(Texture rocketTexture) {
        this.rocketTexture = rocketTexture;
    }

    public Texture getRocketTexture() {
        return rocketTexture;
    }

    public List<RocketEffect> getActiveRockets() {
        return activeRockets;
    }

    public void addRocket(RocketEffect rocket) {
        if (rocket != null) {
            activeRockets.add(rocket);
        }
    }

    // ========== جزر و مد (Tide) ==========
    public void changeTide(int newLevel) {
        if (!"BigWaveBeach".equals(currentChapterName)) return;

        int oldLevel = this.waterLevel;
        if (newLevel < 0) newLevel = 0;
        if (newLevel > maxWaterLevel) newLevel = maxWaterLevel;
        this.waterLevel = newLevel;

        if (newLevel > oldLevel) {
            for (int r = 0; r < ROWS; r++) {
                for (int c = COLS - newLevel; c < COLS - oldLevel; c++) {
                    if (c < 0) continue;
                    Tile tile = grid[r][c];
                    Plant plant = tile.getPlant();

                    if (plant != null) {
                        boolean isLilyPad = plant.hasTag(PlantTag.STACK) && plant.hasTag(PlantTag.WATER);
                        boolean isAquatic = plant.hasTag(PlantTag.AQUATIC);
                        if (!isLilyPad && !isAquatic) {
                            System.out.println("🌊 Tide destroyed " + plant.getName() + " at (" + c + ", " + r + ")!");
                            plant.takeDamage(9999);
                            plants.remove(plant);
                            plantFreezeLevel.remove(plant);
                        }
                    }

                    WaterTile waterTile = new WaterTile(r, c);
                    if (plant != null) {
                        boolean isLilyPad = plant.hasTag(PlantTag.STACK) && plant.hasTag(PlantTag.WATER);
                        boolean isAquatic = plant.hasTag(PlantTag.AQUATIC);
                        if (isLilyPad || isAquatic) {
                            waterTile.setPlant(plant);
                        }
                    }
                    grid[r][c] = waterTile;
                }
            }
            System.out.println("🌊 Tide rose! Water level: " + waterLevel + "/" + maxWaterLevel);
        }
        else if (newLevel < oldLevel) {
            for (int r = 0; r < ROWS; r++) {
                for (int c = COLS - oldLevel; c < COLS - newLevel; c++) {
                    if (c < 0) continue;
                    Tile tile = grid[r][c];
                    Plant plant = tile.getPlant();
                    NormalTile normalTile = new NormalTile(r, c);
                    if (plant != null) {
                        normalTile.setPlant(plant);
                    }
                    grid[r][c] = normalTile;
                }
            }
            System.out.println("🌊 Tide receded! Water level: " + waterLevel + "/" + maxWaterLevel);
        }
    }

    // ========== مقداردهی اولیه ==========
    private void initializeGrid() {
        plantFreezeLevel.clear();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                grid[r][c] = createTileForChapter(r, c);
            }
        }
    }

    private Tile createTileForChapter(int r, int c) {
        String chapter = currentChapterName;
        if ("AncientEgypt".equals(chapter)) {
            if ("Normal".equals(stageType) && random.nextDouble() < 0.15 && c > 2 && c < 7) {
                return new GraveTile(r, c);
            }
            return new NormalTile(r, c);
        }

        if ("FrostbiteCaves".equals(chapter)) {
            double rand = random.nextDouble();
            if (rand < 0.10) {
                return new IceTile(r, c);
            } else if (rand < 0.15) {
                SlipperyTile.Direction dir = random.nextBoolean() ?
                        SlipperyTile.Direction.UP : SlipperyTile.Direction.DOWN;
                return new SlipperyTile(r, c, dir);
            }
            return new NormalTile(r, c);
        }

        if ("BigWaveBeach".equals(chapter)) {
            if (c >= COLS - waterLevel) {
                return new WaterTile(r, c);
            }
            return new NormalTile(r, c);
        }

        if ("DarkAges".equals(chapter)) {
            if (random.nextDouble() < 0.08) {
                NecromancyTile necro = new NecromancyTile(r, c);
                if (random.nextDouble() < 0.3) {
                    necro.placeGrave();
                }
                return necro;
            }
            return new NormalTile(r, c);
        }

        return new NormalTile(r, c);
    }

    private void initializeLawnMowers() {
        for (int r = 0; r < ROWS; r++) {
            lawnMowers.add(new LawnMower(r));
        }
    }

    public void addWave(Wave wave) { waves.add(wave); }

    public void startGame() {
        if (isBossStage && bossZombie != null) {
            System.out.println("🤖 Boss mode started!");
            return; // موج‌ها را شروع نکن
        }
        if (waves.isEmpty()) {
            System.out.println("No waves configured!");
            return;
        }
        for (Wave wave : waves) {
            wave.setGame(this);
        }
        waves.get(0).start();
    }

    // ========== هسته اصلی بازی ==========
    public void update(float deltaTime) {
        // آپدیت همه چمن‌زن‌ها
        for (LawnMower mower : lawnMowers) {
            mower.update(deltaTime, activeZombies);
        }

        // بررسی زامبی‌هایی که به چمن‌زن رسیدن
        for (Zombie zombie : activeZombies) {
            if (zombie.isAlive() && zombie.getPositionX() <= 1.0f) {
                LawnMower mower = null;
                for (LawnMower m : lawnMowers) {
                    if (m.getRow() == zombie.getLane()) {
                        mower = m;
                        break;
                    }
                }
                if (mower != null && !mower.isUsed() && !mower.isTriggered()) {
                    mower.trigger(); // چمن‌زن فعال می‌شه و حرکت می‌کنه
                    zombie.takeDamage(9999); // نابودی فوری زامبی
                    System.out.println("💥 Zombie destroyed by lawn mower!");

                    // آسیب به زامباس اگر در همان لاین باشد
                    if (isBossStage && bossZombie != null && bossZombie.isAlive()) {
                        if (zombie.getLane() == bossZombie.getTopRow() || zombie.getLane() == bossZombie.getBottomRow()) {
                            bossZombie.takeDamage(50);
                            System.out.println("💥 Lawn mower hit Zomboss! Damage: 50");
                        }
                    }
                } else if (mower == null || mower.isUsed()) {
                    this.isGameOver = true;
                    System.out.println("زامبی وارد خانه شد! باختید.");
                }
            }
        }
    }

    public float getZombieProgress() {
        if (waves == null || waves.isEmpty()) return 0f;

        float totalProgress = 0f;
        for (int i = 0; i < waves.size(); i++) {
            if (i < currentWaveIndex) {
                totalProgress += 1f;
            } else if (i == currentWaveIndex) {
                Wave currentWave = waves.get(i);
                List<Zombie> zombies = currentWave.getZombies();
                if (zombies == null || zombies.isEmpty()) continue;

                int totalHealth = 0;
                int remainingHealth = 0;
                for (Zombie z : zombies) {
                    totalHealth += z.getMaxHealth();
                    remainingHealth += Math.max(0, z.getHealth());
                }

                if (totalHealth > 0) {
                    float waveProg = 1f - ((float) remainingHealth / totalHealth);
                    totalProgress += Math.max(0f, Math.min(1f, waveProg));
                }
            }
        }

        return totalProgress / waves.size();
    }

    public int getTotalWaves() { return waves.size(); }
    public int getCurrentWaveNumber() { return currentWaveIndex + 1; }

    public float getWaveProgress() {
        if (waves.isEmpty() || currentWaveIndex >= waves.size()) return 1f;

        Wave currentWave = waves.get(currentWaveIndex);
        List<Zombie> zombies = currentWave.getZombies();
        if (zombies.isEmpty()) return 1f;

        int totalHealth = 0;
        int remainingHealth = 0;
        for (Zombie z : zombies) {
            totalHealth += z.getMaxHealth();
            remainingHealth += Math.max(0, z.getHealth());
        }

        if (totalHealth == 0) return 1f;
        return 1f - ((float) remainingHealth / totalHealth);
    }

    // ========== Getters ==========
    public int getDifficulty() { return difficulty; }
    public List<String> getBoostedPlants() { return boostedPlants; }

    public void addActiveZombie(Zombie zombie) {
        if (zombie != null) {
            activeZombies.add(zombie);
            zombie.onSpawn();
            if (currentUser != null) {
                currentUser.addSeenZombie(zombie.getName());
            }
        }
    }

    public void advanceTime(float delta) {
        if (isGameOver) return;
        accumulatedTime += delta;
        while (accumulatedTime >= TICK_DURATION) {
            tick();
            accumulatedTime -= TICK_DURATION;
        }
    }
    public void addMewoPoints(int points) {
        this.mewoPointsEarned += points;
    }
    public void addCoinsEarned(int amount) { this.coinsEarned += amount; }
    public void addDiamondsEarned(int amount) { this.diamondsEarned += amount; }
    public void setMewoPointsEarned(int points) { this.mewoPointsEarned = points; }
    public int getCoinsEarned() { return coinsEarned; }
    public int getDiamondsEarned() { return diamondsEarned; }
    public int getMewoPointsEarned() { return mewoPointsEarned; }

    private void tick() {
        if (isGameOver) return;

        tickManager.advance(1);
        updateCooldowns();

        boolean isDarkAges = "DarkAges".equals(currentChapterName) || isNightStage;
        if (isConveyorBelt) {
            sunManager.updateFallingSunsOnly(1);
        } else if (isDarkAges) {
            sunManager.updateFallingSunsOnly(1);
        } else {
            sunManager.update(1);
        }

        if (!isDarkAges) {
            sunManager.update(1);
        } else {
            sunManager.updateFallingSunsOnly(1);
        }

        if (conveyorBeltStage != null) {
            conveyorBeltStage.updateConveyorBelt();
        }

        // ===== به‌روزرسانی پرتابه‌ها (برای هر دو حالت) =====
        for (Projectile p : new ArrayList<>(activeProjectiles)) {
            if (p.isActive()) {
                p.update(1, activeZombies, grid);
            }
        }
        activeProjectiles.removeIf(p -> !p.isActive());

        // ===== آپدیت موشک‌ها (در هر دو حالت) =====
        for (RocketEffect rocket : new ArrayList<>(activeRockets)) {
            rocket.update(TICK_DURATION);
            if (rocket.isReachedTarget()) {
                // تبدیل مختصات به سلول
                int targetCol = (int) Math.floor((rocket.getTargetX() - GRID_START_X) / CELL_WIDTH);
                int targetRow = (int) Math.floor((rocket.getTargetY() - GRID_START_Y) / CELL_HEIGHT);
                destroyPlantAt(targetRow, targetCol);
                // ایجاد دو قبر تصادفی در خانه‌های خالی
                for (int i = 0; i < 2; i++) {
                    int row = random.nextInt(ROWS);
                    int col = random.nextInt(COLS);
                    if (isTileEmpty(row, col)) {
                        createGraveAt(row, col);
                    }
                }
                activeRockets.remove(rocket);
            }
        }

        if (isBossStage) {
            if (bossZombie != null) {
                bossZombie.onTick();

                for (Projectile p : new ArrayList<>(activeProjectiles)) {
                    if (!p.isActive()) continue;
                    int projLane = p.getLane();
                    float projX = p.getX();
                    if (bossZombie.isAlive() &&
                            (projLane == bossZombie.getTopRow() || projLane == bossZombie.getBottomRow()) &&
                            projX >= 8.0f) {
                        bossZombie.takeDamage(p.getDamage());
                        p.setInactive();
                        System.out.println("💥 Projectile hit Zomboss! Damage: " + p.getDamage());
                    }
                }

                if (!bossZombie.isAlive() && bossZombie.isDeathAnimationFinished()) {
                    isWin = true;
                    isGameOver = true;
                    return;
                }
            }

            // ===== به‌روزرسانی زامبی‌های معمولی =====
            for (Zombie zombie : new ArrayList<>(activeZombies)) {
                if (!zombie.isAlive()) continue;

                zombie.onTick();
                zombie.updateEffects();

                Plant blocker = getPlantInFront(zombie);
                if (blocker != null && blocker.isAlive()) {
                    zombie.onAttack();
                    blocker.takeDamage(zombie.getDamage());
                    if (!blocker.isAlive()) {
                        grid[blocker.getY()][blocker.getX()].setPlant(null);
                        plants.remove(blocker);
                        plantFreezeLevel.remove(blocker);
                    }
                } else {
                    zombie.move();
                }

                // رسیدن به چمن‌زن (فقط فعال می‌کنیم)
                if (zombie.getPositionX() <= 1.0f) {
                    LawnMower mower = lawnMowers.get(zombie.getLane());
                    if (mower != null && !mower.isUsed() && !mower.isTriggered()) {
                        mower.trigger();
                        if (bossZombie != null && bossZombie.isAlive() &&
                                (zombie.getLane() == bossZombie.getTopRow() || zombie.getLane() == bossZombie.getBottomRow())) {
                            bossZombie.takeDamage(50);
                            System.out.println("💥 Lawn mower hit Zomboss! Damage: 50");
                        }
                    } else if (mower == null || mower.isUsed()) {
                        this.isGameOver = true;
                        return;
                    }
                }
            }

            // ===== آپدیت ماشین‌های چمن‌زن (حرکت و نابودی زامبی‌ها) =====
            for (LawnMower mower : lawnMowers) {
                mower.update(TICK_DURATION, activeZombies);
            }

            // حذف زامبی‌های مرده
// حذف زامبی‌های مرده
            Iterator<Zombie> iterator = activeZombies.iterator();
            while (iterator.hasNext()) {
                Zombie z = iterator.next();
                if (!z.isAlive()) {
                    z.onDeath();
                    dyingZombies.add(z);
                    iterator.remove();

                    // ⭐ افزایش میوپوینت هنگام مرگ زامبی (با ضریب سختی)
                    addMewoPoints(100 * this.difficulty);

                    // 1. بررسی دراپ Plant Food (5%)
                    if (random.nextDouble() < 0.05) {
                        addPlantFood();
                    }

                    // 2. بررسی دراپ Coin / Diamond / Pot (10%)
                    if (random.nextDouble() < 0.10) {
                        double roll = random.nextDouble();
                        if (roll < 0.60) {
                            addCoinsEarned(50);
                            if (currentUser != null) currentUser.addCoins(50);
                        } else if (roll < 0.85) {
                            addDiamondsEarned(1);
                            if (currentUser != null) currentUser.addDiamonds(1);
                        } else {
                            if (currentUser != null) {
                                for (Ap.Sut.model.greenhouse.GreenhousePot pot : currentUser.getGreenhousePots()) {
                                    if (!pot.isUnlocked()) {
                                        pot.setUnlocked(true);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // آپدیت تایمر مرگ
            Iterator<Zombie> deathIter = dyingZombies.iterator();
            while (deathIter.hasNext()) {
                Zombie z = deathIter.next();
                z.updateDeathTimer(1);
                if (z.isDeathAnimationFinished()) {
                    deathIter.remove();
                }
            }

            // آپدیت گیاهان
            for (Plant plant : new ArrayList<>(plants)) {
                if (plant.isAlive()) {
                    int freezeLevel = plantFreezeLevel.getOrDefault(plant, 0);
                    if (freezeLevel < MAX_FREEZE_LEVEL) {
                        plant.onTick();
                        if (plant.hasTag(PlantTag.FIRE)) {
                            plantFreezeLevel.put(plant, Math.max(0, freezeLevel - 1));
                        }
                    }
                }
            }

            plants.removeIf(p -> !p.isAlive());
            activeZombies.removeIf(z -> !z.isAlive());

        } else {
            // ===== پردازش امواج و زامبی‌های معمولی =====
            for (Wave wave : waves) {
                if (wave.isActive()) {
                    wave.update(TICK_DURATION);
                }
            }

            for (Zombie zombie : new ArrayList<>(activeZombies)) {
                if (!zombie.isAlive()) continue;

                zombie.onTick();
                zombie.updateEffects();

                double zxDouble = zombie.getPositionX();
                int zy = zombie.getLane();

                int zx = (int) Math.floor(zxDouble);
                if (zx >= 0 && zx < COLS && grid[zy][zx] instanceof SlipperyTile) {
                    SlipperyTile slip = (SlipperyTile) grid[zy][zx];
                    int targetRow = slip.getTargetRow();
                    if (targetRow != zy) {
                        zombie.setPosition(zxDouble, targetRow);
                        zy = targetRow;
                    }
                }

                if (deadLineX >= 0 && zxDouble <= deadLineX) {
                    isGameOver = true;
                    return;
                }

                // ===== Ra Zombie =====
                if (zombie instanceof RaZombie) {
                    RaZombie ra = (RaZombie) zombie;
                    ra.setGameRef(this);
                    SunDrop bestSun = null;
                    double bestDist = Double.MAX_VALUE;
                    for (SunDrop drop : sunManager.getFallingSuns()) {
                        if (drop.isCollected() || drop.isExpired() || drop.isBeingPulled()) continue;
                        if (!drop.isReachedGround()) continue;
                        double dist = Math.abs(zombie.getPositionX() - drop.getX()) + Math.abs(zombie.getLane() - drop.getY());
                        if (dist < bestDist) {
                            bestDist = dist;
                            bestSun = drop;
                        }
                    }
                    if (bestSun != null) {
                        float sunWorldX = GRID_START_X + (bestSun.getX() * CELL_WIDTH) + CELL_WIDTH/2f;
                        float sunWorldY = GRID_START_Y + (bestSun.getY() * CELL_HEIGHT) + CELL_HEIGHT/2f;
                        float zombieWorldX = GRID_START_X + ((float) zombie.getPositionX() * CELL_WIDTH);
                        float zombieWorldY = GRID_START_Y + (zombie.getLane() * CELL_HEIGHT) + CELL_HEIGHT/2f;
                        bestSun.startPull(sunWorldX, sunWorldY, zombieWorldX, zombieWorldY, ra);
                        ra.startStealing();
                        break;
                    }
                }

                // ===== Wizard =====
                if (zombie instanceof WizardZombie) {
                    wizardCooldown++;
                    if (wizardCooldown >= 60) {
                        wizardCooldown = 0;
                        Plant target = null;
                        double minDist = Double.MAX_VALUE;
                        for (Plant p : plants) {
                            if (!p.isAlive()) continue;
                            if (p.getY() != zy) continue;
                            double dist = Math.abs(p.getX() - zxDouble);
                            if (dist < minDist && dist < 4) {
                                minDist = dist;
                                target = p;
                            }
                        }
                        if (target != null) {
                            target.takeDamage(9999);
                            plantFreezeLevel.remove(target);
                        }
                    }
                }

                // ===== Hunter =====
                if (zombie instanceof HunterZombie) {
                    hunterCooldown++;
                    if (hunterCooldown >= 30) {
                        hunterCooldown = 0;
                        Plant target = null;
                        double minDist = Double.MAX_VALUE;
                        for (Plant p : plants) {
                            if (!p.isAlive()) continue;
                            if (p.getY() != zy) continue;
                            double dist = Math.abs(p.getX() - zxDouble);
                            if (dist < minDist && dist < 5) {
                                minDist = dist;
                                target = p;
                            }
                        }
                        if (target != null) {
                            int currentLevel = plantFreezeLevel.getOrDefault(target, 0);
                            plantFreezeLevel.put(target, Math.min(currentLevel + 1, MAX_FREEZE_LEVEL));
                        }
                    }
                }

                // ===== Fisherman =====
                if (zombie instanceof FishermanZombie) {
                    fishermanCooldown++;
                    if (fishermanCooldown >= 50) {
                        fishermanCooldown = 0;
                        Plant target = null;
                        double minDist = Double.MAX_VALUE;
                        for (Plant p : plants) {
                            if (!p.isAlive()) continue;
                            if (p.getY() != zy) continue;
                            if (p.getX() <= zxDouble) continue;
                            double dist = Math.abs(p.getX() - zxDouble);
                            if (dist < minDist && dist < 5) {
                                minDist = dist;
                                target = p;
                            }
                        }
                        if (target != null) {
                            int newX = target.getX() - 1;
                            if (newX >= 0 && grid[zy][newX].canPlant()) {
                                grid[zy][target.getX()].setPlant(null);
                                target.plant(newX, zy);
                                grid[zy][newX].setPlant(target);
                            } else {
                                target.takeDamage(9999);
                                plantFreezeLevel.remove(target);
                            }
                        }
                    }
                }

                // ===== TombRaiser =====
                if (zombie instanceof TombRaiserZombie) {
                    ((TombRaiserZombie) zombie).setGameRef(this);
                }

                // ===== Explorer =====
                if (zombie instanceof ExplorerZombie) {
                    ((ExplorerZombie) zombie).setGameRef(this);
                }

                // حمله به گیاه
                Plant blocker = getPlantInFront(zombie);
                if (blocker != null && blocker.isAlive()) {
                    int freezeLevel = plantFreezeLevel.getOrDefault(blocker, 0);
                    if (freezeLevel >= MAX_FREEZE_LEVEL) {
                        zombie.move();
                        continue;
                    }
                    zombie.onAttack();
                    blocker.takeDamage(zombie.getDamage());
                    if (!blocker.isAlive()) {
                        grid[blocker.getY()][blocker.getX()].setPlant(null);
                        plants.remove(blocker);
                        plantFreezeLevel.remove(blocker);
                    }
                    continue;
                }

                zombie.move();

                if (zombie.getPositionX() <= 0) {
                    LawnMower mower = lawnMowers.get(zombie.getLane());
                    if (!mower.isUsed() && !mower.isTriggered()) {
                        mower.setPositionX((float) zombie.getPositionX());
                        mower.trigger();
                        zombie.takeDamage(9999);
                    } else if (mower.isUsed()) {
                        this.isGameOver = true;
                        return;
                    }
                }
            }

            // حذف زامبی‌های مرده
// در بخش مرگ زامبی‌ها در tick():
            Iterator<Zombie> iterator = activeZombies.iterator();
            while (iterator.hasNext()) {
                Zombie z = iterator.next();
                if (!z.isAlive()) {
                    z.onDeath();
                    dyingZombies.add(z);
                    iterator.remove();

                    // 1. بررسی دراپ Plant Food (5%)
                    if (random.nextDouble() < 0.05) {
                        addPlantFood();
                    }

                    // 2. بررسی دراپ Coin / Diamond / Pot (10%)
                    if (random.nextDouble() < 0.10) {
                        double roll = random.nextDouble();
                        if (roll < 0.60) {
                            // سکه (۵۰ عدد)
                            addCoinsEarned(50);
                            if (currentUser != null) currentUser.addCoins(50);
                        } else if (roll < 0.85) {
                            // الماس (۱ عدد)
                            addDiamondsEarned(1);
                            if (currentUser != null) currentUser.addDiamonds(1);
                        } else {
                            // گلدان گلخانه (باز کردن اولین گلدان قفل شده)
                            if (currentUser != null) {
                                for (Ap.Sut.model.greenhouse.GreenhousePot pot : currentUser.getGreenhousePots()) {
                                    if (!pot.isUnlocked()) {
                                        pot.setUnlocked(true);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // آپدیت تایمر مرگ
            Iterator<Zombie> deathIter = dyingZombies.iterator();
            while (deathIter.hasNext()) {
                Zombie z = deathIter.next();
                z.updateDeathTimer(1);
                if (z.isDeathAnimationFinished()) {
                    deathIter.remove();
                }
            }

            for (LawnMower mower : lawnMowers) {
                mower.update(TICK_DURATION, activeZombies);
            }

            for (Plant plant : new ArrayList<>(plants)) {
                if (plant.isAlive()) {
                    int freezeLevel = plantFreezeLevel.getOrDefault(plant, 0);
                    if (freezeLevel < MAX_FREEZE_LEVEL) {
                        plant.onTick();
                        if (plant.hasTag(PlantTag.FIRE)) {
                            plantFreezeLevel.put(plant, Math.max(0, freezeLevel - 1));
                        }
                    }
                }
            }

            plants.removeIf(p -> !p.isAlive());
            activeZombies.removeIf(z -> !z.isAlive());

            tickCountSinceLastLog++;
            if (tickCountSinceLastLog >= DAMAGE_LOG_TICKS) {
                totalDamageLastInterval = 0;
                tickCountSinceLastLog = 0;
            }

            for (Projectile p : activeProjectiles) {
                if (p.isActive()) {
                    p.update((int) 1, activeZombies, grid);
                }
            }
            activeProjectiles.removeIf(p -> !p.isActive());

            checkWaveCompletion();
            checkGameOver();
        }
    }

    // ========== برخورد پرتابه‌ها با قبر ==========
    private int checkProjectileCollisionsWithGraves() {
        int totalDamage = 0;

        for (Plant plant : plants) {
            if (!plant.isAlive()) continue;
            if (plant.getDamage() <= 0) continue;

            int lane = plant.getY();
            int plantX = plant.getX();

            boolean graveBlocked = false;
            for (int c = plantX + 1; c < COLS; c++) {
                Tile tile = grid[lane][c];
                if (tile instanceof GraveTile) {
                    GraveTile grave = (GraveTile) tile;
                    if (!grave.isDestroyed()) {
                        graveBlocked = true;
                        grave.takeDamage(plant.getDamage());
                        System.out.println("💥 Pea hit grave at (" + c + ", " + lane + ")");
                        break;
                    }
                }
            }
            if (graveBlocked) continue;

            for (Zombie zombie : activeZombies) {
                if (!zombie.isAlive()) continue;
                if (zombie.getLane() != lane) continue;
                if ((int) Math.floor(zombie.getPositionX()) > plantX) {

                    int damage = plant.getDamage();

                    if (zombie instanceof BarrelRollerZombie) {
                        BarrelRollerZombie barrelZombie = (BarrelRollerZombie) zombie;
                        if (!barrelZombie.isBarrelDestroyed()) {
                            barrelZombie.damageBarrel(damage);
                            System.out.println("🛢️ Bullet hit BarrelRoller's barrel!");
                            break;
                        } else {
                            System.out.println("💥 Barrel destroyed! Hitting Zombie itself!");
                        }
                    }

                    if (plant.hasTag(PlantTag.ICE)) {
                        zombie.addEffect(new Effect(EffectType.CHILLED, 50));
                        System.out.println("❄️ " + zombie.getName() + " is chilled!");
                    }
                    if (plant.hasTag(PlantTag.FIRE)) {
                        damage *= 2;
                        for (Plant p : plants) {
                            if (Math.abs(p.getX() - plantX) <= 1 && Math.abs(p.getY() - lane) <= 1) {
                                plantFreezeLevel.put(p, 0);
                            }
                        }
                    }

                    zombie.takeDamage(damage);
                    totalDamage += damage;

                    if (!zombie.isAlive()) {
                        System.out.println("💀 " + zombie.getName() + " was killed by " + plant.getName() + "!");
                    }
                    break;
                }
            }
        }
        return totalDamage;
    }

    public Plant getPlantInFront(Zombie zombie) {
        int x = (int) Math.floor(zombie.getPositionX());
        int y = zombie.getLane();
        if (x >= 0 && x < COLS) {
            Plant plant = grid[y][x].getPlant();
            if (plant != null && plant.isAlive()) {
                return plant;
            }
        }
        return null;
    }

    // ==================== متدهای کمکی برای TombRaiser ====================
    public boolean isTileEmpty(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) return false;
        Tile tile = grid[row][col];
        return tile != null && tile.getPlant() == null && !(tile instanceof GraveTile) && !(tile instanceof WaterTile);
    }

    public void createGraveAt(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) return;
        if (grid[row][col] instanceof GraveTile) return;
        if (grid[row][col].getPlant() != null) return;
        GraveTile grave = new GraveTile(row, col);
        grid[row][col] = grave;
        System.out.println("🪦 Grave created at (" + col + ", " + row + ")");
    }
    // =========================================================

    private void checkWaveCompletion() {
        if (isBossStage) return;
        if (currentWaveIndex >= waves.size()) return;

        Wave currentWave = waves.get(currentWaveIndex);
        if (!currentWave.isStarted()) return;

        if (currentWave.isComplete()) {
            // ⭐ ۵۰۰ امتیاز برای اتمام هر موج
            addMewoPoints(500);

            currentWaveIndex++;
            if (currentWaveIndex < waves.size()) {
                waves.get(currentWaveIndex).start();
                System.out.println("🌊 Wave " + (currentWaveIndex + 1) + " started!");
            }
        }

        boolean allWavesComplete = waves.stream().allMatch(Wave::isComplete);
        if (allWavesComplete && !waves.isEmpty() && activeZombies.isEmpty()) {
            // ⭐ ۱۰۰۰ امتیاز پاداش برد کل مرحله
            addMewoPoints(1000);
            isWin = true;
            isGameOver = true;
            System.out.println("🎉 You Win!");
        }
    }

    private void checkGameOver() {
        // Game over already set by lawn mower
    }

    // ==================== PLUCK PLANT ====================
    public void pluckPlant(int x, int y) {
        if (x < 0 || x >= COLS || y < 0 || y >= ROWS) {
            System.out.println("❌ Invalid position!");
            return;
        }

        Plant plant = grid[y][x].getPlant();
        if (plant == null) {
            System.out.println("❌ No plant at (" + x + ", " + y + ")");
            return;
        }

        plants.remove(plant);
        plantFreezeLevel.remove(plant);
        grid[y][x].setPlant(null);

        activeProjectiles.removeIf(p -> p.getLane() == y);
        System.out.println("🧹 Removed " + activeProjectiles.size() + " projectiles in lane " + y);

        System.out.println("🌿 Plucked plant at (" + x + ", " + y + ")");
    }

    // ==================== FEED PLANT ====================
    public void feedPlant(int x, int y) {
        if (plantFoods <= 0) {
            System.out.println("No plant food available!");
            return;
        }

        Plant plant = grid[y][x].getPlant();
        if (plant == null) {
            System.out.println("No plant at (" + x + ", " + y + ")");
            return;
        }

        plant.onPlantFood();
        plantFoods--;
        System.out.println("🍎 Fed " + plant.getName() + " at (" + x + ", " + y + ")");
    }

    public void addPlantFood() {
        if (plantFoods < 3) {
            plantFoods++;
            System.out.println("🍎 You have " + plantFoods + " plant foods now.");
        } else {
            System.out.println("Maximum plant foods reached!");
        }
    }

    // ==================== COLLECT SUN ====================
    public boolean isPlantReady(String plantName) {
        float remaining = plantCooldowns.getOrDefault(plantName, 0f);
        return remaining <= 0f;
    }

    public float getPlantCooldownRemaining(String plantName) {
        return Math.max(0f, plantCooldowns.getOrDefault(plantName, 0f));
    }

    public void startPlantCooldown(String plantName, float cooldownSeconds) {
        plantCooldowns.put(plantName, cooldownSeconds);
    }

    private void updateCooldowns() {
        float speedFactor = 5f;
        float decrement = TICK_INTERVAL / speedFactor;
        List<String> keys = new ArrayList<>(plantCooldowns.keySet());
        for (String key : keys) {
            float remaining = plantCooldowns.get(key) - decrement;
            if (remaining <= 0f) {
                plantCooldowns.remove(key);
            } else {
                plantCooldowns.put(key, remaining);
            }
        }
    }

    public void collectSunAt(int x, int y) {
        SunDrop radioactiveDrop = sunManager.getFallingSuns().stream()
                .filter(s -> !s.isCollected() && s.getX() == x && s.getY() == y && s.getType() == SunType.RADIOACTIVE && !s.isReachedGround())
                .findFirst()
                .orElse(null);

        if (radioactiveDrop != null) {
            System.out.println("💥 Radioactive sun exploded while falling!");
            for (Zombie zombie : activeZombies) {
                if (Math.abs(zombie.getPositionX() - x) <= 2 && Math.abs(zombie.getLane() - y) <= 2) {
                    zombie.takeDamage(150);
                    System.out.println("🧟 Zombie " + zombie.getName() + " took 150 damage from radioactive sun!");
                }
            }
            for (Plant plant : plants) {
                if (Math.abs(plant.getX() - x) <= 1 && Math.abs(plant.getY() - y) <= 1) {
                    plant.takeDamage(80);
                    System.out.println("🌱 Plant " + plant.getName() + " took 80 damage from radioactive sun!");
                }
            }
            radioactiveDrop.collect();
            return;
        }

        sunManager.collectSunAt(x, y);
    }

    public void spawnZombie(String type, int x, int y) {
        if (y < 0 || y >= ROWS) return;

        Zombie zombie = ZombieFactory.createZombie(type);
        if (zombie == null) {
            System.out.println("❌ Zombie type not found in factory: " + type);
            return;
        }

        double startX = (x >= COLS - 1) ? 10f : (double) 9;
        zombie.setPosition(startX, y);

        activeZombies.add(zombie);
        zombie.onSpawn();
    }

    public void plantProducedSun(int x, int y) {
        SunDrop drop = new SunDrop(x, y, SunType.NORMAL);
        drop.update(0);
        sunManager.addSunDrop(drop);
    }

    public List<Projectile> getActiveProjectiles() { return activeProjectiles; }
    public void addProjectile(Projectile projectile) {
        if (projectile != null) {
            activeProjectiles.add(projectile);
        }
    }

    // ==================== GETTERS ====================
    public Tile[][] getGrid() { return grid; }
    public List<Plant> getPlants() { return plants; }
    public List<Zombie> getActiveZombies() { return activeZombies; }
    public List<Zombie> getDyingZombies() { return dyingZombies; }
    public SunManager getSunManager() { return sunManager; }
    public TickManager getTickManager() { return tickManager; }
    public int getPlantFoods() { return plantFoods; }
    public boolean isGameOver() { return isGameOver; }
    public boolean isWin() { return isWin; }
    public int getCurrentWave() { return currentWaveIndex; }
    public List<Wave> getWaves() { return waves; }
    public List<LawnMower> getLawnMowers() { return lawnMowers; }
    public Map<Plant, Integer> getPlantFreezeLevel() { return plantFreezeLevel; }
    public void increaseFreezeLevel(Plant plant, int amount) {
        if (plant == null) return;
        int current = plantFreezeLevel.getOrDefault(plant, 0);
        plantFreezeLevel.put(plant, Math.min(current + amount, MAX_FREEZE_LEVEL));
        if (plantFreezeLevel.get(plant) >= MAX_FREEZE_LEVEL) {
            System.out.println("❄️ " + plant.getName() + " is COMPLETELY FROZEN!");
        }
    }

    public User getCurrentUser() { return currentUser; }
    public boolean isConveyorBelt() { return isConveyorBelt; }

    public String getMapString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Wave: ").append(currentWaveIndex + 1).append("/").append(waves.size());
        sb.append(" | Sun: ").append(sunManager.getCurrentSun());
        sb.append(" | Plant Foods: ").append(plantFoods).append("\n");

        for (int r = 0; r < ROWS; r++) {
            sb.append("Row ").append(r).append(": ");
            for (int c = 0; c < COLS; c++) {
                Tile tile = grid[r][c];
                if (tile.getPlant() != null) {
                    int freeze = plantFreezeLevel.getOrDefault(tile.getPlant(), 0);
                    if (freeze >= MAX_FREEZE_LEVEL) {
                        sb.append("[❄]");
                    } else {
                        sb.append("[P]");
                    }
                    continue;
                }
                boolean hasZombie = false;
                for (Zombie z : activeZombies) {
                    if (z.isAlive() && z.getLane() == r && (int) Math.floor(z.getPositionX()) == c) {
                        hasZombie = true;
                        break;
                    }
                }
                if (hasZombie) {
                    sb.append("[Z]");
                    continue;
                }
                sb.append("[").append(tile.getDisplayChar()).append("]");
            }
            sb.append("\n");
        }

        sb.append("Lawn Mowers: ");
        for (LawnMower lm : lawnMowers) {
            sb.append(lm.isUsed() ? "[x]" : "[ ]");
        }
        sb.append("\n");

        return sb.toString();
    }

    public void setBoostedPlants(List<String> boostedPlantNames) {
        this.boostedPlants = (boostedPlantNames != null) ? boostedPlantNames : new ArrayList<>();
        System.out.println("🌟 Boosted plants in game: " + this.boostedPlants);
    }

    public boolean isPlantBoosted(String plantName) {
        return boostedPlants != null && boostedPlants.contains(plantName);
    }

    public boolean plantPlant(String type, int x, int y) {

        if (x < 0 || x >= COLS || y < 0 || y >= ROWS) {
            System.out.println("❌ Invalid position! x=" + x + ", y=" + y);
            return false;
        }

        if (!isPlantReady(type)) {
            float remaining = getPlantCooldownRemaining(type);
            System.out.println("⏳ " + type + " is on cooldown! Wait " + String.format("%.1f", remaining) + "s");
            return false;
        }

        int plantLevel = 1;
        if (currentUser != null && currentUser.getPlantLevels() != null) {
            plantLevel = currentUser.getPlantLevels().getOrDefault(type, 1);
        }

        Plant plant = PlantFactory.createPlant(type, plantLevel);
        if (plant == null) {
            System.out.println("❌ Plant type not found: " + type);
            return false;
        }
// قبل از کاشت: بررسی بوست گلخانه یا منوی انتخاب گیاه
        boolean hasUserBoost = (currentUser != null && currentUser.hasBoost(type));
        if (isPlantBoosted(type) || hasUserBoost) {
            plant.setBoosted(true);
            plant.onPlantFood();
            if (hasUserBoost) {
                currentUser.consumeBoost(type); // مصرف بوست گلخانه
                DataSaver.saveUsers();
            }
            System.out.println("🌟 " + type + " is BOOSTED! Plant Food effect triggered.");
        }
        int sunCost = plant.getSunCost();
        if (!isConveyorBelt) {
            if (!sunManager.spendSun(sunCost)) {
                System.out.println("❌ Not enough sun! Need " + sunCost + ", have " + sunManager.getCurrentSun());
                return false;
            }
        }

        Tile tile = grid[y][x];
        if (!tile.canPlant()) {
            System.out.println("❌ Cannot plant here!");
            return false;
        }

        plant.plant(x, y);
        plant.setGameRef(this);

        if (isPlantBoosted(type)) {
            plant.setBoosted(true);
            System.out.println("🌟 " + type + " is BOOSTED! Triggering Boost Effect...");
            plant.onPlantFood();
        }

        plants.add(plant);
        grid[y][x].setPlant(plant);
        plantFreezeLevel.put(plant, 0);

        int cooldownSeconds = plant.getCooldown();
        startPlantCooldown(type, cooldownSeconds);

        System.out.println("🌱 Successfully planted " + type + " (Lvl " + plantLevel + ") at (" + x + ", " + y + ")");
        return true;
    }


}
