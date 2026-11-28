package Ap.Sut.model.repository;

import Ap.Sut.model.user.User;
import Ap.Sut.model.user.Gender;
import Ap.Sut.model.user.SecurityQuestion;
import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.plants.PlantCategory;
import Ap.Sut.model.plants.PlantTag;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.ZombieFactory;
import Ap.Sut.model.zombies.Armor;
import Ap.Sut.model.zombies.ArmorType;

import java.io.*;
import java.util.*;

public class DataLoader {

    // ========== مسیر فایل‌ها ==========
    private static final String USERS_FILE = "data/users.dat";
    private static final String DATA_DIR = "data/";
    private static final String PLANTS_FILE = DATA_DIR + "plants.csv";
    private static final String ZOMBIES_FILE = DATA_DIR + "zombies.csv";
    private static Map<String, User> users = new HashMap<>();

    public static void loadAll() {
        createDataDirectory();
        loadUsers();
        loadPlants();
        loadZombies();
        System.out.println("Data loaded successfully!");
    }

    private static void createDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    @SuppressWarnings("unchecked")
    public static void loadUsers() {
        File file = new File(USERS_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                users = (Map<String, User>) ois.readObject();
                System.out.println("Loaded " + users.size() + " users from file.");
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Error loading users file. Creating new sample data.");
                users = new HashMap<>();
            }
        } else {
            users = new HashMap<>();
        }

        if (users == null || users.isEmpty()) {
            System.out.println("No users found. Initializing sample data...");
            DataInitializer.initializeSampleData(users);
        }
    }

    public static Map<String, User> getUsers() { return users; }

    public static User getStayLoggedInUser() {
        for (User user : users.values()) {
            if (user.isStayLoggedIn() && user.isLoggedIn()) {
                return user;
            }
        }
        return null;
    }

    // ==================== PARSE CSV HELPER ====================
    private static List<String> parseCSVLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        result.add(sb.toString().trim());
        return result;
    }

    // ==================== ثبت گیاهان پیش‌فرض ====================
    private static void registerDefaultPlants() {
        Plant sunflower = new Plant("Sunflower", 50, 300, 0, 5,
                PlantCategory.SUN_PRODUCER, Arrays.asList(PlantTag.DAY, PlantTag.SUN));
        // تنظیم انیمیشن‌ها برای Sunflower
        setPlantAnimations(sunflower);
        PlantFactory.registerPlant("Sunflower", sunflower);

        Plant peashooter = new Plant("Peashooter", 100, 300, 20, 5,
                PlantCategory.SHOOTER, Arrays.asList(PlantTag.DAY, PlantTag.PEA));
        setPlantAnimations(peashooter);
        PlantFactory.registerPlant("Peashooter", peashooter);

        Plant wallNut = new Plant("WallNut", 50, 4000, 0, 20,
                PlantCategory.WALL, Arrays.asList(PlantTag.DAY));
        setPlantAnimations(wallNut);
        PlantFactory.registerPlant("WallNut", wallNut);

        System.out.println("✅ Registered default plants: Sunflower, Peashooter, WallNut");
    }

    // ========== تنظیم انیمیشن‌های هر گیاه بر اساس نام ==========
    private static void setPlantAnimations(Plant plant) {
        String name = plant.getName();
        String lowerName = name.toLowerCase();

        // مقادیر پیش‌فرض (اگه گیاه در لیست نبود)
        String idle = lowerName + "_idle";
        String shout = lowerName + "_shoot";

        // تنظیمات اختصاصی برای گیاهان شناخته‌شده
        switch (name) {
            case "Sunflower":
                idle = "sunflower_idle";
                shout = "sunflower_idle"; // آفتاب‌گردان شلیک نداره
                break;

            case "Peashooter":
                idle = "peashooter_idle";
                shout = "peashooter_shout";
                break;

            case "WallNut":
                idle = "idle";
                shout = "idle"; // گردو شلیک نداره
                break;

            case "SnowPea":
                idle = "idle";
                shout = "attack";
                break;

            case "Repeater":
                idle = "idle";
                shout = "attack";
                break;

            case "CherryBomb":
                idle = "cherrybomb_idle";
                shout = "cherrybomb_explode";
                break;

            // ===== برای گیاهان جدید، می‌تونی اینجا اضافه کنی =====
            default:
                // اگه اسم خاصی نداشت، از همین الگو استفاده کن
                idle = lowerName + "_idle";
                shout = lowerName + "_shout";
                break;
        }

        plant.setIdleAnimName(idle);
        plant.setShootAnimName(shout);

        // برای Repeater
        if (name.equals("Repeater")) {
            plant.setShotsPerAttack(2);
        }
    }

    // ==================== PLANTS ====================
    public static void loadPlants() {
        File file = new File(PLANTS_FILE);
        System.out.println("🔍 Looking for plants file at: " + file.getAbsolutePath());

        if (!file.exists()) {
            System.out.println("❌ Plants data file not found. Registering default plants.");
            registerDefaultPlants();
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isHeader = true;
            int count = 0;

            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                List<String> parts = parseCSVLine(line);
                if (parts.size() < 7) continue;

                String name = parts.get(0).trim();
                int sunCost = Integer.parseInt(parts.get(1).trim());
                int health = Integer.parseInt(parts.get(2).trim());
                int damage = Integer.parseInt(parts.get(3).trim());
                int cooldown = Integer.parseInt(parts.get(4).trim());
                String categoryStr = parts.get(5).trim();
                String tagsStr = parts.get(6).trim();

                // ========== پردازش Category (بدون DEFAULT) ==========
                PlantCategory category;
                try {
                    category = PlantCategory.valueOf(categoryStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    System.out.println("⚠️ Unknown category: " + categoryStr + " for " + name + ", using SHOOTER");
                    category = PlantCategory.SHOOTER; // ← مقدار پیش‌فرض معتبر
                }

                // ========== پردازش Tagها ==========
                List<PlantTag> tagList = new ArrayList<>();
                if (!tagsStr.isEmpty()) {
                    for (String t : tagsStr.split(",")) {
                        try {
                            tagList.add(PlantTag.valueOf(t.trim().toUpperCase()));
                        } catch (IllegalArgumentException e) {
                            System.out.println("⚠️ Unknown tag: " + t.trim() + " for " + name);
                        }
                    }
                }

                // ========== ساخت گیاه جدید ==========
                Plant plant = new Plant();
                plant.setName(name);
                plant.setSunCost(sunCost);
                plant.setMaxHealth(health);
                plant.setDamage(damage);
                plant.setCooldown(cooldown);
                plant.setCategory(category);
                plant.setTags(tagList);
                plant.setLevel(1);
                setPlantAnimations(plant);

                PlantFactory.registerPlant(name, plant);
                count++;
            }
            System.out.println("✅ Loaded " + count + " plants from file.");
        } catch (IOException e) {
            System.out.println("❌ Error loading plants: " + e.getMessage());
            registerDefaultPlants();
        } catch (NumberFormatException e) {
            System.out.println("❌ Number format error in plants.csv: " + e.getMessage());
            registerDefaultPlants();
        }
    }

    // ==================== ZOMBIES ====================
    public static void loadZombies() {
        File file = new File(ZOMBIES_FILE);
        if (!file.exists()) {
            System.out.println("Zombies data file not found. Using default zombies.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isHeader = true;
            int count = 0;

            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                List<String> parts = parseCSVLine(line);
                if (parts.size() < 6) continue;

                // ========== ترتیب صحیح مطابق با CSV شما ==========
                String name = parts.get(0).trim();                    // name
                int health = Integer.parseInt(parts.get(1).trim());   // health
                double speed = Double.parseDouble(parts.get(2).trim()); // speed
                int damage = Integer.parseInt(parts.get(3).trim());   // damage
                int waveCost = Integer.parseInt(parts.get(4).trim()); // waveCost
                String armorStr = parts.get(5).trim();                // armors

                Zombie zombie = ZombieFactory.createZombie(name);
                if (zombie != null) {
                    zombie.setMaxHealth((int)(health * 0.4f));
                    zombie.setDamage(damage);
                    zombie.setSpeed(speed);
                    zombie.setWaveCost(waveCost);

                    // ========== پردازش زره ==========
                    if (!armorStr.isEmpty() && !armorStr.equals("None")) {
                        // حذف نقل قول‌های اضافی
                        armorStr = armorStr.replace("\"", "");

                        // پردازش زره‌های جدا شده با کاما
                        for (String a : armorStr.split(",")) {
                            String[] typeHealth = a.split(":");
                            if (typeHealth.length == 2) {
                                try {
                                    ArmorType type = ArmorType.valueOf(typeHealth[0].trim().toUpperCase());
                                    int hp = Integer.parseInt(typeHealth[1].trim());
                                    zombie.addArmor(new Armor(type, hp));
                                } catch (Exception ignored) {}
                            }
                        }
                    }

                    ZombieFactory.registerZombie(name, zombie);
                    count++;
                }
            }
            System.out.println("✅ Loaded " + count + " zombies from file.");
        } catch (IOException e) {
            System.out.println("❌ Error loading zombies: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("❌ Number format error in zombies.csv: " + e.getMessage());
        }
    }
}