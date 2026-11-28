package Ap.Sut.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static Ap.Sut.util.Constants.*;

public class ConveyorBelt {
    private List<PlantCard> cards;
    private Random random = new Random();
    private float beltX = 20, beltY = WORLD_HEIGHT - 80;
    private float cardWidth = 60, cardHeight = 60, spacing = 10;
    private Texture bowlingNutIcon, explodeONutIcon, giantNutIcon;
    private PamPlayer pamPlayer;

    public ConveyorBelt(Texture bowling, Texture explode, Texture giant, PamPlayer player) {
        this.bowlingNutIcon = bowling;
        this.explodeONutIcon = explode;
        this.giantNutIcon = giant;
        this.pamPlayer = player;
        cards = new ArrayList<>();
        for (int i = 0; i < 5; i++) cards.add(createRandomCard());
        updatePositions();
    }

    private PlantCard createRandomCard() {
        String[] types = {"BowlingNut", "ExplodeONut", "GiantNut"};
        String type = types[random.nextInt(types.length)];
        Texture icon = switch (type) {
            case "ExplodeONut" -> explodeONutIcon;
            case "GiantNut" -> giantNutIcon;
            default -> bowlingNutIcon;
        };
        return new PlantCard(type, icon);
    }

    private void updatePositions() {
        for (int i = 0; i < cards.size(); i++) {
            PlantCard c = cards.get(i);
            c.bounds.x = beltX + i * (cardWidth + spacing);
            c.bounds.y = beltY;
            c.bounds.width = cardWidth;
            c.bounds.height = cardHeight;
        }
    }

    public void render(SpriteBatch batch) {
        for (PlantCard c : cards) {
            if (c.available && c.icon != null) {
                batch.draw(c.icon, c.bounds.x, c.bounds.y, cardWidth, cardHeight);
            }
        }
    }

    public PlantCard getCardAt(float sx, float sy, Viewport vp) {
        Vector3 pos = new Vector3(sx, sy, 0);
        vp.unproject(pos);
        for (PlantCard c : cards) {
            if (c.available && c.bounds.contains(pos.x, pos.y)) return c;
        }
        return null;
    }

    public BowlingNut getNextNut(String type) {
        return switch (type) {
            case "ExplodeONut" -> new ExplodeONutNut(explodeONutIcon);
            case "GiantNut" -> new GiantNut(giantNutIcon);
            default -> new WallNutBowling(bowlingNutIcon, pamPlayer);
        };
    }

    public void consumeCard(PlantCard card) {
        if (card == null || !card.available) return;
        card.available = false;
        for (int i = 0; i < cards.size(); i++) {
            if (!cards.get(i).available) {
                PlantCard newCard = createRandomCard();
                cards.set(i, newCard);
                newCard.bounds.x = beltX + i * (cardWidth + spacing);
                newCard.bounds.y = beltY;
                newCard.bounds.width = cardWidth;
                newCard.bounds.height = cardHeight;
                break;
            }
        }
    }
}