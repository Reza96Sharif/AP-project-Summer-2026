package Ap.Sut;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import Ap.Sut.entities.*;
import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class NutGame {
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Viewport viewport;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;

    private TextureBank textureBank;
    private PamPlayer pamPlayer;

    private Texture backgroundTexture;
    private Texture explodeONutIcon;
    private Texture bowlingNutIcon;
    private Texture giantNutIcon;
    private Texture selectTexture;
    private Texture explodeONutTexture;
    private Texture lawnmowerTexture;

    private ConveyorBelt conveyorBelt;
    private boolean isDraggingPlant = false;
    private PlantCard selectedPlantCard = null;

    private List<BowlingNut> activeNuts;
    private List<ZombieInstance> zombies;
    private List<PlantedPlant> plantedPlants;
    private List<ExplosionEffect> explosions;
    private List<Lawnmower> lawnmowers;
    private Random random = new Random();
    private float stateTime = 0;

    private int stage = 1;
    private int totalZombiesInStage = 10;
    private int spawnCount = 0;
    private int zombiesKilled = 0;
    private boolean isGameOver = false;
    private boolean isVictory = false;
    private float spawnTimer = 0;
    private float gameOverTimer = 0;

    public NutGame() {
    }

    public void create() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        viewport.apply();
        camera.position.set(Constants.WORLD_WIDTH / 2, Constants.WORLD_HEIGHT / 2, 0);
        camera.update();

        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont();

        textureBank = new TextureBank("768", Gdx.files.absolute(Constants.ASSETS_PATH));
        pamPlayer = new PamPlayer(textureBank, Gdx.files.absolute(Constants.ASSETS_PATH));

        backgroundTexture = new Texture(Gdx.files.absolute(Constants.ASSETS_PATH + "/center.png"));

        explodeONutTexture = new Texture(Gdx.files.absolute(Constants.EXPLODEONUT_PATH));
        explodeONutIcon = explodeONutTexture;
        bowlingNutIcon = new Texture(Gdx.files.absolute(Constants.WALLNUT_PATH));
        giantNutIcon = new Texture(Gdx.files.absolute(Constants.PRIMAL_WALLNUT_PATH));
        selectTexture = new Texture(Gdx.files.absolute(Constants.SELECT_PATH));
        lawnmowerTexture = new Texture(Gdx.files.absolute(Constants.LAWNMOWER_PATH));

        conveyorBelt = new ConveyorBelt(bowlingNutIcon, explodeONutIcon, giantNutIcon, pamPlayer);
        activeNuts = new ArrayList<>();
        zombies = new ArrayList<>();
        plantedPlants = new ArrayList<>();
        explosions = new ArrayList<>();

        lawnmowers = new ArrayList<>();
        for (int i = 0; i < Constants.ROWS; i++) {
            lawnmowers.add(new Lawnmower(lawnmowerTexture, i));
        }

        spawnZombie(2);
        spawnZombie(3);
        spawnCount = 2;
    }

    private void spawnZombie(int lane) {
        if (isGameOver || isVictory) return;
        ZombieInstance zombie = new ZombieInstance(random.nextBoolean(), lane, pamPlayer);
        zombies.add(zombie);
        spawnCount++;
    }

    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        stateTime += delta;

        if (!isGameOver && !isVictory) {
            // آپدیت گردوها
            for (int i = activeNuts.size() - 1; i >= 0; i--) {
                BowlingNut nut = activeNuts.get(i);
                nut.update(delta);
                if (!nut.isActive()) activeNuts.remove(i);
            }

            // آپدیت زامبی‌ها
            for (ZombieInstance z : zombies) {
                if (z.isDead) continue;
                if (z.isDying) {
                    z.updateDeath(delta);
                    continue;
                }
                boolean eating = false;
                for (PlantedPlant p : plantedPlants) {
                    if (p.isDead) continue;
                    if (p.row == z.lane) {
                        if (z.x <= p.x + 30 && z.x >= p.x - 30) {
                            eating = true;
                            p.takeDamage(50 * delta);
                            break;
                        }
                    }
                }
                z.update(delta, eating);
            }

            // فعال‌سازی ماشین چمن‌زن
            for (ZombieInstance z : zombies) {
                if (!z.isDead && !z.isDying && z.x - 40 <= Constants.LAWNMOWER_TRIGGER_X) {
                    for (Lawnmower lm : lawnmowers) {
                        if (lm.lane == z.lane && !lm.isMoving && lm.isActive) {
                            lm.startMoving();
                            break;
                        }
                    }
                }
            }

            // آپدیت و برخورد ماشین‌های چمن‌زن
            for (Lawnmower lm : lawnmowers) {
                lm.update(delta);
                if (lm.isActive && lm.isMoving) {
                    for (ZombieInstance z : zombies) {
                        if (!z.isDead && !z.isDying && z.lane == lm.lane && z.x < lm.x && Math.abs(z.x - lm.x) < 50) {
                            z.takeDamage(9999);
                        }
                    }
                }
            }

            // بررسی باخت
            for (ZombieInstance z : zombies) {
                if (!z.isDead && !z.isDying && z.x < Constants.GAME_OVER_X) {
                    isGameOver = true;
                    gameOverTimer = 0;
                }
            }
            zombies.removeIf(z -> z.isDead);

            // افکت‌ها
            for (int i = explosions.size() - 1; i >= 0; i--) {
                ExplosionEffect e = explosions.get(i);
                e.update(delta);
                if (e.isFinished()) explosions.remove(i);
            }

            // اسپاون خودکار
            spawnTimer += delta;
            if (spawnTimer > 3.0f && spawnCount < totalZombiesInStage) {
                spawnTimer = 0;
                spawnZombie(random.nextInt(Constants.ROWS));
            }

            // برخورد گردوها
            checkCollisions();

            // رفتن به مرحله بعد
            if (spawnCount >= totalZombiesInStage && zombies.isEmpty()) {
                if (stage == 1) {
                    stage = 2;
                    totalZombiesInStage = 15;
                    spawnCount = 0;
                    zombiesKilled = 0;
                    spawnTimer = 0;
                } else if (stage == 2) {
                    stage = 3;
                    totalZombiesInStage = 20;
                    spawnCount = 0;
                    zombiesKilled = 0;
                    spawnTimer = 0;
                } else if (stage == 3) {
                    isVictory = true;
                }
            }
        } else {
            if (isGameOver) gameOverTimer += delta;
        }

        // ========== رسم ==========
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        if (backgroundTexture != null) {
            batch.draw(backgroundTexture, 0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        }

        // خط قرمز
        batch.end();
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1, 0, 0, 0.5f);
        shapeRenderer.rect(Constants.PLANT_LIMIT_X, 86, 3, 481);
        shapeRenderer.end();
        batch.begin();

        // سلکت روی کارت
        if (isDraggingPlant && selectedPlantCard != null && selectedPlantCard.available) {
            batch.draw(selectTexture,
                selectedPlantCard.bounds.x,
                selectedPlantCard.bounds.y,
                selectedPlantCard.bounds.width,
                selectedPlantCard.bounds.height);
        }

        // ==========================================
        //  ترتیب رسم: ابتدا ماشین چمن‌زن، سپس گیاهان و گردوها، سپس زامبی‌ها
        // ==========================================

        // ۱. رسم ماشین‌های چمن‌زن
        for (Lawnmower lm : lawnmowers) lm.render(batch);

        // ۲. رسم گیاهان و گردوها
        for (PlantedPlant p : plantedPlants) p.render(batch);
        for (BowlingNut n : activeNuts) n.render(batch);

        // ۳. رسم زامبی‌ها به صورت لایه‌ای از بالا به پایین (ردیف ۰ به ۴)
        //     لاین‌های بالایی اول رسم می‌شن تا لاین‌های پایینی روی اون‌ها قرار بگیرن
        for (int lane = 0; lane < Constants.ROWS; lane++) {
            for (ZombieInstance z : zombies) {
                if (z.lane == lane && !z.isDead) {
                    z.render(batch);
                }
            }
        }
        for (ExplosionEffect e : explosions) e.render(batch);

        // ==========================================

        conveyorBelt.render(batch);

        font.draw(batch, "Stage: " + stage + " | Zombies Left: " + (totalZombiesInStage - spawnCount + zombies.size()), 20, Constants.WORLD_HEIGHT - 20);

        if (isVictory) {
            font.draw(batch, "YOU WIN! (All 3 Stages Completed)", Constants.WORLD_WIDTH / 2 - 120, Constants.WORLD_HEIGHT / 2 + 20);
            font.draw(batch, "Click to restart", Constants.WORLD_WIDTH / 2 - 60, Constants.WORLD_HEIGHT / 2 - 20);
        }
        if (isGameOver) {
            font.draw(batch, "GAME OVER", Constants.WORLD_WIDTH / 2 - 60, Constants.WORLD_HEIGHT / 2 + 20);
            font.draw(batch, "Click to restart", Constants.WORLD_WIDTH / 2 - 60, Constants.WORLD_HEIGHT / 2 - 20);
        }

        batch.end();
        handleInput();
    }

    private void checkCollisions() {
        for (int i = activeNuts.size() - 1; i >= 0; i--) {
            BowlingNut nut = activeNuts.get(i);
            if (!nut.isActive()) continue;

            for (ZombieInstance zombie : zombies) {
                if (zombie.isDead || zombie.isDying) continue;
                if (nut.lane == zombie.lane && Math.abs(nut.getX() - zombie.x) < 40) {
                    if (nut instanceof ExplodeONutNut) {
                        explosions.add(new ExplosionEffect(nut.getX(), nut.getY(), Constants.PLANT_EXPLOSION_PAM, pamPlayer));
                        int nutCol = TileUtils.getCol(nut.getX());
                        int nutRow = TileUtils.getRow(nut.getY() + 78);
                        if (nutCol >= 0 && nutCol < Constants.COLS && nutRow >= 0 && nutRow < Constants.ROWS) {
                            for (int c = Math.max(0, nutCol - 1); c <= Math.min(Constants.COLS - 1, nutCol + 1); c++) {
                                for (int r = Math.max(0, nutRow - 1); r <= Math.min(Constants.ROWS - 1, nutRow + 1); r++) {
                                    float tileX = TileUtils.getTileX(c);
                                    float tileW = TileUtils.getTileWidth(c);
                                    for (ZombieInstance z : zombies) {
                                        if (z.isDead || z.isDying) continue;
                                        if (z.lane == r && z.x >= tileX && z.x <= tileX + tileW) {
                                            z.takeDamage(1800);
                                        }
                                    }
                                }
                            }
                        }
                        nut.hitZombie();
                        break;
                    } else if (nut instanceof GiantNut) {
                        zombie.takeDamage(9999);
                    } else if (nut instanceof WallNutBowling) {
                        zombie.takeDamage(100);
                        ((WallNutBowling) nut).bounce();
                        break;
                    } else {
                        zombie.takeDamage(nut.getDamage());
                        nut.hitZombie();
                        break;
                    }
                }
            }
        }
        activeNuts.removeIf(n -> !n.isActive());
    }

    private void handleInput() {
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (isGameOver || isVictory) {
                stage = 1;
                totalZombiesInStage = 10;
                spawnCount = 0;
                zombiesKilled = 0;
                isGameOver = false;
                isVictory = false;
                spawnTimer = 0;
                activeNuts.clear();
                zombies.clear();
                plantedPlants.clear();
                explosions.clear();
                for (Lawnmower lm : lawnmowers) { lm.reset(); }
                spawnZombie(2);
                spawnZombie(3);
                spawnCount = 2;
                return;
            }

            float x = Gdx.input.getX();
            float y = Gdx.input.getY();

            PlantCard card = conveyorBelt.getCardAt(x, y, viewport);
            if (card != null && card.available) {
                isDraggingPlant = true;
                selectedPlantCard = card;
                return;
            }

            if (selectedPlantCard != null) {
                int[] tile = TileUtils.getTileFromClick(x, y, viewport);
                if (tile != null && tile[0] <= 2) {
                    int col = tile[0], row = tile[1];
                    BowlingNut nut = conveyorBelt.getNextNut(selectedPlantCard.name);
                    if (nut != null) {
                        nut.setLane(row);
                        nut.setPosition(TileUtils.getTileCenterX(col), TileUtils.getTileCenterY(row) - 78);
                        activeNuts.add(nut);
                        conveyorBelt.consumeCard(selectedPlantCard);
                    }
                    isDraggingPlant = false;
                    selectedPlantCard = null;
                } else {
                    isDraggingPlant = false;
                    selectedPlantCard = null;
                }
            }
        }

        if (!Gdx.input.isButtonPressed(Input.Buttons.LEFT) && isDraggingPlant && selectedPlantCard != null) {
            if (TileUtils.getTileFromClick(Gdx.input.getX(), Gdx.input.getY(), viewport) == null) {
                isDraggingPlant = false;
                selectedPlantCard = null;
            }
        }
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (explodeONutIcon != null) explodeONutIcon.dispose();
        if (bowlingNutIcon != null) bowlingNutIcon.dispose();
        if (giantNutIcon != null) giantNutIcon.dispose();
        if (selectTexture != null) selectTexture.dispose();
        if (explodeONutTexture != null) explodeONutTexture.dispose();
        if (lawnmowerTexture != null) lawnmowerTexture.dispose();
        if (textureBank != null) textureBank.dispose();
    }
}