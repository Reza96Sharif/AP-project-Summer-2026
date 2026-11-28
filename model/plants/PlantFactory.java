package Ap.Sut.model.plants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class PlantFactory {

    private static final Map<String, Plant> plantPrototypes = new HashMap<>();

    static {
        initPrototypes();
    }

    private static void initPrototypes() {
        // Sunflower
        Plant sunflower = new Plant("Sunflower", 50, 300, 0, 5,
            PlantCategory.SUN_PRODUCER, Arrays.asList(PlantTag.SUN));
        sunflower.setIdleAnimName("sunflower_idle");
        sunflower.setShootAnimName("sunflower_idle");
        registerPlant("Sunflower", sunflower);

        // Peashooter
        Plant peashooter = new Plant("Peashooter", 100, 300, 20, 5,
            PlantCategory.SHOOTER, Arrays.asList(PlantTag.PEA));
        peashooter.setIdleAnimName("peashooter_idle");
        peashooter.setShootAnimName("peashooter_shout");
        registerPlant("Peashooter", peashooter);

        // WallNut
        Plant wallNut = new Plant("WallNut", 50, 4000, 0, 15,
            PlantCategory.WALL, new ArrayList<>());
        wallNut.setIdleAnimName("idle");
        wallNut.setShootAnimName("idle");
        registerPlant("WallNut", wallNut);

        // CherryBomb
        Plant cherryBomb = new Plant("CherryBomb", 150, 300, 1800, 30,
            PlantCategory.EXPLOSIVE, Arrays.asList(PlantTag.EXPLOSIVE));
        cherryBomb.setIdleAnimName("cherrybomb_idle");
        cherryBomb.setShootAnimName("cherrybomb_explode");
        registerPlant("CherryBomb", cherryBomb);

        // Repeater
        Plant repeater = new Plant("Repeater", 200, 300, 20, 5,
            PlantCategory.SHOOTER, Arrays.asList(PlantTag.PEA));
        repeater.setIdleAnimName("idle");
        repeater.setShootAnimName("attack");
        repeater.setShotsPerAttack(2);
        registerPlant("Repeater", repeater);

        // SnowPea
        Plant snowPea = new Plant("SnowPea", 175, 300, 20, 5,
            PlantCategory.SHOOTER, Arrays.asList(PlantTag.ICE));
        snowPea.setIdleAnimName("idle");
        snowPea.setShootAnimName("attack");
        registerPlant("SnowPea", snowPea);

        // ===== FirePea دیگر اینجا ثبت نمی‌شود، فقط از CSV می‌آید =====
    }

    public static void registerPlant(String name, Plant plant) {
        plantPrototypes.put(name, plant);
    }

    public static String[] getAllPlantNames() {
        return plantPrototypes.keySet().toArray(new String[0]);
    }

    public static Plant createPlant(String name, int level) {
        if (name == null) return null;

        String lookupName = name;
        if (name.equalsIgnoreCase("FirePeashooter")) {
            lookupName = "FirePea";
        } else if (name.equalsIgnoreCase("FirePea") && !plantPrototypes.containsKey("FirePea")) {
            lookupName = "FirePeashooter";
        }

        Plant prototype = plantPrototypes.get(lookupName);
        if (prototype == null) {
            System.out.println("⚠️ Plant definition not found in Factory: " + name);
            return null;
        }

        Plant copy;
        try {
            copy = prototype.getClass().getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            copy = new Plant();
        }

        copy.setName(prototype.getName());
        copy.setSunCost(prototype.getSunCost());
        copy.setMaxHealth(prototype.getMaxHealth() * 3);
        copy.setDamage(prototype.getDamage());
        copy.setCooldown(prototype.getCooldown());
        copy.setCategory(prototype.getCategory());

        if (prototype.getTags() != null) {
            copy.setTags(new ArrayList<>(prototype.getTags()));
        }

        copy.setIdleAnimName(prototype.getIdleAnimName());
        copy.setShootAnimName(prototype.getShootAnimName());
        copy.setShotsPerAttack(prototype.getShotsPerAttack());

        copy.setLevel(Math.max(level, 1));
        return copy;
    }

    public static Plant createPlant(String name) {
        return createPlant(name, 1);
    }

    public static Map<String, Plant> getPlantPrototypes() {
        return plantPrototypes;
    }
}
