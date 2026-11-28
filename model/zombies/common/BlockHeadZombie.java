package Ap.Sut.model.zombies.common;


import Ap.Sut.model.zombies.Armor;
import Ap.Sut.model.zombies.ArmorType;
import Ap.Sut.model.zombies.Zombie;

import java.util.HashMap;
import java.util.Map;

public class BlockHeadZombie extends Zombie {

    public BlockHeadZombie() {
        super("BlockHead", 100, 0.4, 10, 300);
        addArmor(new Armor(ArmorType.BLOCK, 2200));
    }

    @Override
    public void onSpawn() {
        System.out.println("BlockHeadZombie spawned with block!");
    }

    @Override
    public void onTick() {
        // Moves slowly
    }

    @Override
    public void onAttack() {
        System.out.println("BlockHeadZombie attacking!");
    }

    @Override
    public void onDeath() {
        System.out.println("BlockHeadZombie died!");

    }
    // در کلاس BucketHeadZombie
    @Override
    public Map<String, Boolean> getPartsVisibility() {
        Map<String, Boolean> parts = new HashMap<>();
        parts.put("zombie_armor_bucket_norm", true);
        parts.put("zombie_armor_bucket_damage_01", true);
        parts.put("zombie_armor_bucket_damage_02", true);
        return parts;
    }
}
