package Ap.Sut.vasebreaker;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import pvz.libpvz.pam.PamPlayer;

public class LineEffect {
    private float startX, y;          // گوشه‌ی چپ و ارتفاع مرکز
    private float width, height;      // ابعاد نهایی
    private String pamPath;
    private String clipName;          // کلیپ اول (مثلاً plantfood_on یا idle)
    private String clipOffName;       // کلیپ دوم (برای افکت یخ)
    private float stateTime = 0;
    private boolean finished = false;
    private PamPlayer pamPlayer;
    private boolean isTwoPhase;       // آیا دو فاز دارد؟ (یخ: بله، آتش: خیر)

    private static final float ON_DURATION = 0.5f;
    private static final float OFF_DURATION = 1.0f;

    // سازنده برای افکت یخ (دو فاز)
    public LineEffect(float startX, float y, float width, float height, String pamPath, PamPlayer pamPlayer) {
        this(startX, y, width, height, pamPath, pamPlayer, "plantfood_on", "plantfood_off", true);
    }

    // سازنده برای افکت‌های تک‌فاز (مثل آتش)
    public LineEffect(float startX, float y, float width, float height, String pamPath, PamPlayer pamPlayer,
                      String clipName, String clipOffName) {
        this(startX, y, width, height, pamPath, pamPlayer, clipName, clipOffName, false);
    }

    // سازنده اصلی خصوصی
    private LineEffect(float startX, float y, float width, float height, String pamPath, PamPlayer pamPlayer,
                       String clipName, String clipOffName, boolean isTwoPhase) {
        this.startX = startX;
        this.y = y;
        this.width = width;
        this.height = height;
        this.pamPath = pamPath;
        this.pamPlayer = pamPlayer;
        this.clipName = clipName;
        this.clipOffName = clipOffName;
        this.isTwoPhase = isTwoPhase;

        try {
            pamPlayer.loadSync(pamPath);
        } catch (Exception e) {
            System.err.println("⚠️ خطا در لود LineEffect: " + pamPath);
            this.finished = true;
        }
    }

    public void update(float delta) {
        if (finished) return;
        stateTime += delta;

        if (isTwoPhase) {
            if (stateTime >= ON_DURATION + OFF_DURATION) {
                finished = true;
            }
        } else {
            // برای افکت تک‌فاز (آتش) بعد از ۱ ثانیه تمام می‌شود
            if (stateTime >= 1.0f) {
                finished = true;
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (finished || width <= 0 || height <= 0) return;

        String clip = clipName;
        if (isTwoPhase && stateTime >= ON_DURATION) {
            clip = clipOffName;
        }

        // ابعاد اصلی فرضی تکسچر (برای محاسبه اسکیل)
        float originalWidth = 80f;
        float originalHeight = 80f;
        float scaleX = width / originalWidth;
        float scaleY = height / originalHeight;

        // ذخیره ماتریس اصلی
        Matrix4 originalMatrix = batch.getTransformMatrix().cpy();

        // انتقال به گوشه‌ی پایین-چپ و اعمال اسکیل
        float bottomX = startX;
        float bottomY = y - height / 2f;
        batch.getTransformMatrix()
                .idt()
                .translate(bottomX, bottomY, 0)
                .scale(scaleX, scaleY, 1f);
        batch.setTransformMatrix(batch.getTransformMatrix());

        // رسم انیمیشن در مختصات (0,0) نسبت به مبدأ جدید
        pamPlayer.draw(batch, pamPath, clip, stateTime, 0, 0, true, null);

        // بازیابی ماتریس اصلی
        batch.setTransformMatrix(originalMatrix);
    }

    public boolean isFinished() {
        return finished;
    }
}