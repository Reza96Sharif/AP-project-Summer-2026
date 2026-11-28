package Ap.Sut.vasebreaker;

public class VaseConstants {
    // ========== تعداد کوزه‌ها در هر مرحله ==========
    public static final int VASE_COUNT_STAGE_1 = 12;
    public static final int VASE_COUNT_STAGE_2 = 18;
    public static final int VASE_COUNT_STAGE_3 = 24;

    // ========== احتمالات محتوای کوزه‌های قهوه‌ای (علامت سوال) ==========
    // مجموع احتمالات باید ۱.۰ باشد
    public static final float BROWN_VASE_ZOMBIE_CHANCE = 0.5f;   // ۵۰٪ زامبی معمولی
    public static final float BROWN_VASE_SEED_CHANCE   = 0.4f;   // ۴۰٪ بذر گیاه
    public static final float BROWN_VASE_GARGANTUAR_CHANCE = 0.1f; // ۱۰٪ غول

    // ========== زمان ناپدید شدن Seed Packet روی زمین (ثانیه) ==========
    public static final float SEED_PACKET_LIFETIME = 5.0f;

    // ========== آسیب و جان زامبی‌ها ==========
    public static final float GARGANTUAR_HEALTH = 3600;
    public static final float GARGANTUAR_SPEED = 0.24f;
    public static final float GARGANTUAR_EAT_DPS = 1500;

    public static final float IMP_HEALTH = 190;
    public static final float IMP_SPEED = 0.22f;
    public static final float IMP_EAT_DPS = 100;

    // ========== ویژگی‌های Peashooter ==========
    public static final float PEASHOOTER_HEALTH = 300;
    public static final float PEASHOOTER_DAMAGE = 20;
    public static final float PEASHOOTER_ACTION_INTERVAL = 1.5f; // ثانیه
    public static final float PEASHOOTER_PLANTFOOD_DAMAGE = 40; // آسیب در حالت plant food

    // ========== پارامترهای انیمیشن ==========
    public static final float VASE_DROP_ANIMATION_DURATION = 1.0f; // مدت drop
    public static final float GARGANTUAR_THROW_ANIMATION_DURATION = 1.5f; // مدت پرتاب ایمپ

    // ========== مختصات پرتابه Peashooter (نسبت به مرکز گیاه) ==========
    public static final float PEA_OFFSET_X = 52;
    public static final float PEA_OFFSET_Y = 31;

    // ========== زمان شلیک حمله و plant food (ثانیه) ==========
    public static final float ATTACK_FRAME_TIME = 0.53f;
    public static final float PLANTFOOD_FRAME_TIME = 0.43f;
}