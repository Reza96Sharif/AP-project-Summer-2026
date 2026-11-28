package Ap.Sut.model.zombies;

import Ap.Sut.model.zombies.common.*;
import Ap.Sut.model.zombies.special.*;

import java.util.*;

public class ZombieFactory {

    private static final Map<String, Zombie> zombiePrototypes = new HashMap<>();

    static {
        // ثبت زامبی‌های اولیه
        registerZombie("BasicZombie", new BasicZombie());
        registerZombie("ConeHead", new ConeHeadZombie());
        registerZombie("BucketHead", new BucketHeadZombie());
        registerZombie("Piano", new PianoZombie());
        registerZombie("Knight", new KnightZombie());
        registerZombie("BlockHead", new BlockHeadZombie());
        registerZombie("Gargantuar", new Gargantuar());
        registerZombie("Imp", new Imp());
        registerZombie("AllStar", new AllStarZombie());
        registerZombie("Arcade", new ArcadeZombie());
        registerZombie("Parasol", new ParasolZombie());
        registerZombie("Turquoise", new TurquoiseZombie());
        registerZombie("Prospector", new ProspectorZombie());
        registerZombie("Newspaper", new NewspaperZombie());
        registerZombie("BarrelRoller", new BarrelRollerZombie());
        registerZombie("Ra", new RaZombie());
        registerZombie("Explorer", new ExplorerZombie());
        registerZombie("Wizard", new WizardZombie());
        registerZombie("Hunter", new HunterZombie());
        registerZombie("TombRaiser", new TombRaiserZombie());
        registerZombie("Fisherman", new FishermanZombie());

        // ===== زامبی ایمپ اژدها (اضافه شد) =====
        registerZombie("ImpDragon", new ImpDragonZombie());
        registerZombie("ZombieDarkImpDragon", new ImpDragonZombie()); // نام مستعار
    }

    // متد عمومی برای ثبت زامبی (از DataLoader استفاده میشه)
    public static void registerZombie(String name, Zombie zombie) {
        zombiePrototypes.put(name, zombie);
    }

    public static Zombie createZombie(String name) {
        Zombie prototype = zombiePrototypes.get(name);
        if (prototype == null) {
            // اگر زامبی کلاس خاصی نداره، fallback می‌سازیم
            return new GenericFallbackZombie(name);
        }
        return createNewInstance(name);
    }

    private static Zombie createNewInstance(String name) {
        return switch (name) {
            case "BasicZombie" -> new BasicZombie();
            case "ConeHead" -> new ConeHeadZombie();
            case "BucketHead" -> new BucketHeadZombie();
            case "Prospector" -> new ProspectorZombie();
            case "Knight" -> new KnightZombie();
            case "BlockHead" -> new BlockHeadZombie();
            case "Gargantuar" -> new Gargantuar();
            case "Explorer" -> new ExplorerZombie();
            case "Piano" -> new PianoZombie();
            case "Imp" -> new Imp();
            case "AllStar" -> new AllStarZombie();
            case "TombRaiser" -> new TombRaiserZombie();
            case "Arcade" -> new ArcadeZombie();
            case "Parasol" -> new ParasolZombie();
            case "Turquoise" -> new TurquoiseZombie();
            case "Newspaper" -> new NewspaperZombie();
            case "BarrelRoller" -> new BarrelRollerZombie();
            case "Ra" -> new RaZombie();
            case "Wizard" -> new WizardZombie();
            case "Hunter" -> new HunterZombie();
            case "Fisherman" -> new FishermanZombie();

            // ===== زامبی ایمپ اژدها (اضافه شد) =====
            case "ImpDragon" -> new ImpDragonZombie();
            case "ZombieDarkImpDragon" -> new ImpDragonZombie();

            default -> new GenericFallbackZombie(name);
        };
    }

    public static String[] getAllZombieNames() {
        return zombiePrototypes.keySet().toArray(new String[0]);
    }

    public static int getZombieCount() {
        return zombiePrototypes.size();
    }

    // کلاس fallback داخلی
    private static class GenericFallbackZombie extends Zombie {
        public GenericFallbackZombie(String name) {
            super(name, 100, 0.5, 10, 100);
        }
        @Override public void onSpawn() { }
        @Override public void onTick() { }
        @Override public void onAttack() { }
        @Override public void onDeath() { }
    }
}