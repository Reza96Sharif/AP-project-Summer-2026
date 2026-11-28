package Ap.Sut.view.animation;

import Ap.Sut.model.game.Game; // ← اضافه شد
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import pvz.libpvz.textures.TextureBank;

import java.util.ArrayList;
import java.util.List;

public class ConveyorBeltRenderer {
    private static final float CARD_WIDTH = 65f;
    private static final float CARD_HEIGHT = 85f;
    private static final float PADDING = 8f;
    private static final float ANIMATION_SPEED = 150f;

    private List<ConveyorCard> cards;
    private float beltX, beltY, beltWidth;
    private String selectedPlant = null;
    private Game game; // ← تغییر نام از gameRef به game برای جلوگیری از تداخل

    public ConveyorBeltRenderer(float x, float y, float width, Game game) {
        this.beltX = x;
        this.beltY = y;
        this.beltWidth = width;
        this.cards = new ArrayList<>();
        this.game = game; // ← ذخیره مرجع Game
    }

    public void updateCards(List<String> plantNames, TextureBank textureBank) {
        cards.removeIf(card -> !plantNames.contains(card.plantName));

        for (String name : plantNames) {
            boolean exists = cards.stream().anyMatch(c -> c.plantName.equals(name));
            if (!exists) {
                ConveyorCard newCard = new ConveyorCard(name, beltX + beltWidth + 50f, beltY + 8f);
                newCard.targetX = beltX + beltWidth - (cards.size() * (CARD_WIDTH + PADDING)) - CARD_WIDTH;
                cards.add(newCard);
            }
        }

        int index = 0;
        for (ConveyorCard card : cards) {
            card.targetX = beltX + beltWidth - ((index + 1) * (CARD_WIDTH + PADDING));
            index++;
        }
    }

    public void update(float delta) {
        for (ConveyorCard card : cards) {
            card.x = MathUtils.lerp(card.x, card.targetX, delta * 5f);
        }
    }

    public void draw(SpriteBatch batch, TextureBank textureBank) {
        TextureRegion highlight = textureBank.region("IMAGE_UI_PACKETS_SELECT");
        for (ConveyorCard card : cards) {
            // ============================================================
            // ✅ هایلایت انتخاب
            // ============================================================
            if (card.plantName.equals(selectedPlant) && highlight != null) {
                batch.draw(highlight, card.x - 2f, card.y - 2f, CARD_WIDTH + 4f, CARD_HEIGHT + 4f);
            }

            // ============================================================
            // ✅ هایلایت طلایی برای بوست (اگر گیاه بوست شده باشد)
            // ============================================================
            boolean isBoosted = false;
            if (game != null) {
                isBoosted = game.isPlantBoosted(card.plantName);
            }
            if (isBoosted) {
                batch.setColor(1f, 0.84f, 0f, 0.3f);
                if (highlight != null) {
                    batch.draw(highlight, card.x - 2f, card.y - 2f, CARD_WIDTH + 4f, CARD_HEIGHT + 4f);
                }
                batch.setColor(1f, 1f, 1f, 1f);
            }

            // ============================================================
            // ✅ خود کارت
            // ============================================================
            TextureRegion plantRegion = textureBank.region("IMAGE_UI_PACKETS_" + card.plantName.toUpperCase());
            if (plantRegion != null) {
                batch.draw(plantRegion, card.x, card.y, CARD_WIDTH, CARD_HEIGHT);
            }

            // ============================================================
            // ✅ آیکون ستاره برای بوست (اختیاری)
            // ============================================================
            if (isBoosted) {
                // یک ستاره کوچک روی کارت بکش (با فونت یا تصویر)
                // اینجا می‌توانید یک TextureRegion ستاره بکشید
            }
        }
    }

    // ========== متدهای عمومی ==========
    public void setSelectedPlant(String plantName) {
        this.selectedPlant = plantName;
    }

    public List<ConveyorCard> getCards() {
        return cards;
    }

    public static class ConveyorCard {
        public String plantName;
        public float x, y;
        public float targetX;

        public ConveyorCard(String plantName, float x, float y) {
            this.plantName = plantName;
            this.x = x;
            this.y = y;
            this.targetX = x;
        }
    }
}
