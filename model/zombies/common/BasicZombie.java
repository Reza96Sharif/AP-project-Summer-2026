package Ap.Sut.model.zombies.common;

import Ap.Sut.model.zombies.Zombie;

public class BasicZombie extends Zombie {

    public BasicZombie() {
        super("BasicZombie", 100, 0.5, 10, 50);

        // مسیر و انیمیشن‌های اختصاصی این زامبی
        this.pamPath = "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM";
        this.walkAnimName = "walk";
        this.eatAnimName = "eat";
        this.dieAnimName = "die";

        // ========== ✅ اضافه کردن هر دو انیمیشن مرگ ==========
        addDeathAnimation("die");       // انیمیشن مرگ بدن
        addDeathAnimation("particles"); // انیمیشن ذرات/جلوه‌ها
    }

    @Override public void onSpawn() {}
    @Override public void onTick() {}
    @Override public void onAttack() {}
    @Override public void onDeath() {}
}
