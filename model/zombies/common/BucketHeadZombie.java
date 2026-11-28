package Ap.Sut.model.zombies.common;

import Ap.Sut.model.zombies.Armor;
import Ap.Sut.model.zombies.ArmorType;
import Ap.Sut.model.zombies.Zombie;
import java.util.HashMap;
import java.util.Map;

public class BucketHeadZombie extends Zombie {

    public BucketHeadZombie() {
        super("BucketHead", 100, 0.5, 10, 200);
        addArmor(new Armor(ArmorType.BUCKET, 1100));
        // ========== تنظیم مسیر PAM به بیسیک ==========
        this.pamPath = "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM";
    }

    @Override
    public void onSpawn() {
        System.out.println("BucketHeadZombie spawned with bucket!");
    }

    @Override
    public void onTick() {
        // Moves normally
    }

    @Override
    public void onAttack() {
        System.out.println("BucketHeadZombie attacking!");
    }

    @Override
    public void onDeath() {
        System.out.println("BucketHeadZombie died!");
    }

    // ========== ✅ اضافه کردن متد getPartsVisibility ==========
    @Override
    public Map<String, Boolean> getPartsVisibility() {
        Map<String, Boolean> parts = new HashMap<>();
        parts.put("zombie_armor_bucket_norm", true);
        parts.put("zombie_armor_bucket_damage_01", true);
        parts.put("zombie_armor_bucket_damage_02", true);
        return parts;
    }
}
