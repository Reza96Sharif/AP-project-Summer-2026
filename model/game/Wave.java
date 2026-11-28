package Ap.Sut.model.game;

import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.ZombieFactory;
import Ap.Sut.model.zombies.special.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Wave {

    private int waveNumber;
    private int difficulty;
    private boolean isFinalWave;
    private boolean isStarted;
    private boolean isComplete;
    private Random random;
    private String chapterName;
    private Game gameRef;

    private List<Zombie> pendingZombies;
    private List<Zombie> activeZombiesInWave;
    private List<Float> spawnDelays;
    private int spawnIndex = 0;
    private float elapsedTime = 0f;

    private float initialDelay = 2.0f;
    private float minSpawnInterval = 4f;
    private float maxSpawnInterval = 6f;

    // ===== احتمال گردباد (فقط در موج آخر فعال می‌شود) =====
    private static final double TORNADO_CHANCE = 0.5; // می‌توانی مقدار را تغییر دهی (0.1 = 10%)

    public Wave(int waveNumber, int difficulty, boolean isFinalWave, String chapterName) {
        this.waveNumber = waveNumber;
        this.difficulty = difficulty;
        this.isFinalWave = isFinalWave;
        this.isStarted = false;
        this.isComplete = false;
        this.random = new Random();
        this.chapterName = chapterName;
        this.gameRef = null;

        this.pendingZombies = new ArrayList<>();
        this.activeZombiesInWave = new ArrayList<>();
        this.spawnDelays = new ArrayList<>();
        this.spawnIndex = 0;
        this.elapsedTime = 0f;
    }

    public void setGame(Game game) {
        this.gameRef = game;
    }

    public void start() {
        if (isStarted) {
            System.out.println("⚠️ Wave " + waveNumber + " already started! Ignoring.");
            return;
        }
        isStarted = true;
        elapsedTime = 0f;
        spawnIndex = 0;
        pendingZombies.clear();
        spawnDelays.clear();
        activeZombiesInWave.clear();

        System.out.println("🌊 Wave " + waveNumber + " started.");

        try {
            generateZombies();
            System.out.println("✅ generateZombies() completed successfully.");
        } catch (Exception e) {
            System.err.println("❌ CRASH in generateZombies(): " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private void generateZombies() {
        int totalCost = difficulty;
        String[] zombieTypes = getZombieTypesForChapter();

        int minCost = Integer.MAX_VALUE;
        for (String type : zombieTypes) {
            Zombie z = ZombieFactory.createZombie(type);
            if (z != null) {
                minCost = Math.min(minCost, z.getWaveCost());
            }
        }
        if (minCost == Integer.MAX_VALUE) {
            System.err.println("❌ No valid zombie types found!");
            return;
        }
        System.out.println("🔍 totalCost=" + totalCost + ", minCost=" + minCost);

        int attempts = 0;
        final int MAX_ATTEMPTS = 10000;
        boolean hasBucketHead = false;

        // ===== محاسبه ضریب سختی کاربر =====
        double diffMultiplier = 1.0;
        if (gameRef != null) {
            int userDiff = gameRef.getDifficulty();
            diffMultiplier = 1.0 + ((userDiff - 3) * 0.2);
        }
        System.out.println("📊 Difficulty multiplier: " + diffMultiplier);

        while (totalCost > 0 && attempts < MAX_ATTEMPTS) {
            attempts++;

            if (totalCost < minCost) {
                System.out.println("⚠️ Remaining cost " + totalCost + " is less than minCost (" + minCost + "). Adding a BasicZombie as fallback.");
                Zombie fallback = ZombieFactory.createZombie("BasicZombie");
                if (fallback != null) {
                    // ===== اعمال ضریب روی زامبی پیش‌فرض =====
                    fallback.setMaxHealth((int)(fallback.getMaxHealth() * diffMultiplier));
                    fallback.setDamage((int)(fallback.getDamage() * diffMultiplier));
                    fallback.setSpeed(fallback.getSpeed() * diffMultiplier);

                    int lane = random.nextInt(5);
                    float spawnX = 10.0f + (float)(Math.random() * 4.0f);
                    fallback.setPosition(spawnX, lane);
                    pendingZombies.add(fallback);
                    System.out.println("🧟 Fallback BasicZombie queued (cost: " + fallback.getWaveCost() + ")");
                }
                totalCost = 0;
                break;
            }

            String type = zombieTypes[random.nextInt(zombieTypes.length)];
            Zombie zombie = ZombieFactory.createZombie(type);
            if (zombie == null) {
                System.out.println("⚠️ Unknown zombie type: " + type);
                continue;
            }
            int cost = zombie.getWaveCost();
            if (cost <= totalCost) {
                // ===== اعمال ضریب سختی روی زامبی =====
                zombie.setMaxHealth((int)(zombie.getMaxHealth() * diffMultiplier));
                zombie.setDamage((int)(zombie.getDamage() * diffMultiplier));
                zombie.setSpeed(zombie.getSpeed() * diffMultiplier);

                int lane = random.nextInt(5);

                // ===== کد گردباد (فقط در موج آخر) =====
                float spawnX;
                boolean isTornado = false;

                boolean isEgypt = "AncientEgypt".equals(chapterName) || "Ancient Egypt".equals(chapterName);
                boolean isNormalStage = (gameRef == null) || "Normal".equals(gameRef.getStageType());

                if (isEgypt
                    && isNormalStage
                    && isFinalWave
                    && (gameRef == null || !gameRef.isConveyorBelt())
                    && random.nextDouble() < TORNADO_CHANCE) {

                    spawnX = 3.0f + random.nextInt(2);
                    isTornado = true;
                    zombie.setSpawnedInTornado(true);
                    System.out.println("🌪️ A tornado appeared in FINAL WAVE! " + type + " started from column " + (int)spawnX + "!");
                } else {
                    spawnX = 10.0f + (float)(Math.random() * 4.0f);
                }

                zombie.setPosition(spawnX, lane);

                if (gameRef != null) {
                    if (zombie instanceof TombRaiserZombie) {
                        ((TombRaiserZombie) zombie).setGameRef(gameRef);
                    }
                    if (zombie instanceof ExplorerZombie) {
                        ((ExplorerZombie) zombie).setGameRef(gameRef);
                    }
                    if (zombie instanceof ProspectorZombie) {
                        ((ProspectorZombie) zombie).setGameRef(gameRef);
                    }
                    if (zombie instanceof PianoZombie) {
                        ((PianoZombie) zombie).setGameRef(gameRef);
                    }
                }

                pendingZombies.add(zombie);
                if (zombie.getName().equals("BucketHead")) {
                    hasBucketHead = true;
                }
                totalCost -= cost;
                System.out.println("🧟 " + type + " queued (cost: " + cost + "), remaining: " + totalCost);
            }
        }

        if (totalCost > 0 && attempts >= MAX_ATTEMPTS) {
            System.err.println("❌ Max attempts reached! Remaining cost: " + totalCost);
        }

        if (!hasBucketHead) {
            System.out.println("🧟 No BucketHead in wave! Adding one forcibly...");
            Zombie bucketHead = ZombieFactory.createZombie("BucketHead");
            if (bucketHead != null) {
                // ===== اعمال ضریب روی باکت‌هد =====
                bucketHead.setMaxHealth((int)(bucketHead.getMaxHealth() * diffMultiplier));
                bucketHead.setDamage((int)(bucketHead.getDamage() * diffMultiplier));
                bucketHead.setSpeed(bucketHead.getSpeed() * diffMultiplier);

                int bucketCost = bucketHead.getWaveCost();
                if (!pendingZombies.isEmpty()) {
                    int removeIndex = random.nextInt(pendingZombies.size());
                    Zombie removed = pendingZombies.remove(removeIndex);
                    totalCost += removed.getWaveCost();
                    System.out.println("🔄 Removed " + removed.getName() + " (cost: " + removed.getWaveCost() + ") to make room for BucketHead.");
                }
                int lane = random.nextInt(5);
                float spawnX = 10.0f + (float)(Math.random() * 4.0f);
                bucketHead.setPosition(spawnX, lane);
                pendingZombies.add(bucketHead);
                hasBucketHead = true;
                if (bucketCost <= totalCost) {
                    totalCost -= bucketCost;
                } else {
                    totalCost = 0;
                }
                System.out.println("🧟 BucketHead forcibly queued (cost: " + bucketCost + "), remaining: " + totalCost);
            }
        }

        if (pendingZombies.isEmpty()) {
            System.err.println("❌ No zombies were generated for wave " + waveNumber + "!");
            Zombie emergency = ZombieFactory.createZombie("BasicZombie");
            if (emergency != null) {
                emergency.setMaxHealth((int)(emergency.getMaxHealth() * diffMultiplier));
                emergency.setDamage((int)(emergency.getDamage() * diffMultiplier));
                emergency.setSpeed(emergency.getSpeed() * diffMultiplier);
                emergency.setPosition(10.0, random.nextInt(5));
                pendingZombies.add(emergency);
                System.out.println("🚨 Emergency BasicZombie added!");
            }
        }

        float accumulated = initialDelay;
        for (int i = 0; i < pendingZombies.size(); i++) {
            float interval = minSpawnInterval + (float)(Math.random() * (maxSpawnInterval - minSpawnInterval));
            accumulated += interval;
            spawnDelays.add(accumulated);
        }

        System.out.println("📊 Wave " + waveNumber + ": " + pendingZombies.size() +
            " zombies. Spawn times: " + spawnDelays);
    }

    public void update(float delta) {
        if (!isStarted || isComplete) return;
        elapsedTime += delta;

        if (spawnIndex < spawnDelays.size() && elapsedTime >= spawnDelays.get(spawnIndex)) {

            if (pendingZombies.isEmpty()) {
                System.err.println("⚠️ Warning: pendingZombies is empty but spawnIndex=" + spawnIndex +
                        " is scheduled. Skipping to next spawn.");
                spawnIndex++;
                return;
            }

            Zombie next = pendingZombies.remove(0);

            if (gameRef != null) {
                List<Zombie> activeZombies = gameRef.getActiveZombies();
                int originalLane = next.getLane();
                double spawnX = next.getPositionX();
                boolean conflict = false;

                for (Zombie existing : activeZombies) {
                    if (existing.getLane() == originalLane &&
                            Math.abs(existing.getPositionX() - spawnX) < 1.5) {
                        conflict = true;
                        break;
                    }
                }

                if (conflict) {
                    int newLane = originalLane;
                    int attempts = 0;
                    boolean found = false;
                    while (attempts < 10 && !found) {
                        int deltaLane = (random.nextBoolean() ? 1 : -1) * (1 + random.nextInt(2));
                        newLane = originalLane + deltaLane;
                        newLane = Math.max(0, Math.min(4, newLane));

                        boolean occupied = false;
                        for (Zombie existing : activeZombies) {
                            if (existing.getLane() == newLane &&
                                    Math.abs(existing.getPositionX() - spawnX) < 1.5) {
                                occupied = true;
                                break;
                            }
                        }
                        if (!occupied) {
                            found = true;
                            break;
                        }
                        attempts++;
                    }
                    if (found && newLane != originalLane) {
                        next.setPosition(spawnX, newLane);
                        System.out.println("🔄 Changed lane " + originalLane + " → " + newLane + " for " + next.getName());
                    } else if (!found) {
                        System.out.println("⏳ All lanes busy, delaying " + next.getName());
                        pendingZombies.add(0, next);
                        spawnDelays.add(spawnIndex, elapsedTime + 1.0f);
                        return;
                    }
                }
            }

            activeZombiesInWave.add(next);
            if (gameRef != null) {
                gameRef.addActiveZombie(next);
                System.out.println("🚀 " + next.getName() + " spawned at lane " + next.getLane() +
                        " (time: " + String.format("%.1f", elapsedTime) + "s)");
            }
            spawnIndex++;
        }

        if (pendingZombies.isEmpty() && activeZombiesInWave.stream().allMatch(z -> !z.isAlive())) {
            isComplete = true;
            System.out.println("✅ Wave " + waveNumber + " complete!");
        }
    }

    private String[] getZombieTypesForChapter() {
        if (chapterName == null) {
            return new String[]{"BasicZombie", "ConeHead", "BucketHead"};
        }
        return switch (chapterName) {
            case "AncientEgypt", "Ancient Egypt" -> new String[]{
                    "BasicZombie", "ConeHead", "BucketHead",
                    "Ra", "Explorer", "TombRaiser"
            };
            case "FrostbiteCaves" -> new String[]{
                    "BasicZombie", "ConeHead", "BucketHead",
                    "Dodo", "Hunter", "Troglobite"
            };
            case "BigWaveBeach" -> new String[]{
                    "BasicZombie", "ConeHead", "BucketHead",
                    "Fisherman", "Snorkel", "Octopus"
            };
            case "DarkAges" -> new String[]{
                    "BasicZombie", "ConeHead", "BucketHead",
                    "Juggler", "Wizard", "King", "ImpDragon"
            };
            default -> new String[]{"BasicZombie", "ConeHead", "BucketHead"};
        };
    }

    public List<Zombie> getZombies() {
        List<Zombie> all = new ArrayList<>(activeZombiesInWave);
        all.addAll(pendingZombies);
        return all;
    }

    public int getWaveNumber() { return waveNumber; }
    public boolean isFinalWave() { return isFinalWave; }
    public boolean isStarted() { return isStarted; }
    public boolean isComplete() { return isComplete; }
    public boolean isActive() { return isStarted && !isComplete; }
    public void setComplete(boolean complete) { this.isComplete = complete; }
    public int getDifficulty() { return difficulty; }

    public List<Zombie> getActiveZombiesInWave() { return activeZombiesInWave; }
    public List<Zombie> getPendingZombies() { return pendingZombies; }
    public List<Float> getSpawnDelays() { return spawnDelays; }
}
