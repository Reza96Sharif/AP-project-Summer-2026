package Ap.Sut.vasebreaker;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import Ap.Sut.entities.*;
import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class VaseBreakerGame implements EffectAdder {
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Viewport viewport;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;

    private TextureBank textureBank;
    private PamPlayer pamPlayer;

    private Texture backgroundTexture;
    private Texture plantFoodIcon;
    private Texture seedPeashooterIcon;
    private Texture seedRepeaterIcon;
    private Texture seedThreepeaterIcon;
    private Texture seedSnowPeaIcon;
    private Texture seedRotorutabagaIcon;
    private Texture seedSplitpeaIcon;
    private Texture seedCitronIcon;
    private Texture seedBowlingBulbIcon;
    private Texture seedCactusIcon;
    private Texture seedFirePeashooterIcon;
    private Texture seedMegagatlingIcon; // آیکون جدید

    private List<Vase> vases;
    private List<SeedPacket> seedPackets;
    private List<Plant> plants;
    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;

    private List<Effect> effects;

    private Random random = new Random();
    private float stateTime = 0;

    private int stage = 1;
    private int totalVases = 0;
    private int brokenVases = 0;
    private boolean isGameOver = false;
    private boolean isVictory = false;
    private float spawnTimer = 0;

    private PlantFoodManager plantFoodManager;
    private int plantFoodCount = 10;
    private Rectangle cheatButtonRect;

    private SeedPacket pickedSeed = null;
    private boolean isDraggingSeed = false;
    private float seedPickupTimer = 0;

    public VaseBreakerGame() {}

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
        plantFoodIcon = new Texture(Gdx.files.absolute(Constants.PLANTFOOD_ICON));

        seedPeashooterIcon = new Texture(Gdx.files.absolute(Constants.SEED_PEASHOOTER));
        seedRepeaterIcon = new Texture(Gdx.files.absolute(Constants.REPEATER_SEED_ICON));
        seedThreepeaterIcon = new Texture(Gdx.files.absolute(Constants.THREEPEATER_SEED_ICON));
        seedSnowPeaIcon = new Texture(Gdx.files.absolute(Constants.SNOWPEA_SEED_ICON));
        seedRotorutabagaIcon = new Texture(Gdx.files.absolute(Constants.ROTORUTABAGA_SEED_ICON));
        seedSplitpeaIcon = new Texture(Gdx.files.absolute(Constants.SPLITPEA_SEED_ICON));
        seedCitronIcon = new Texture(Gdx.files.absolute(Constants.CITRON_SEED_ICON));
        seedBowlingBulbIcon = new Texture(Gdx.files.absolute(Constants.BOWLINGBULB_SEED_ICON));
        seedCactusIcon = new Texture(Gdx.files.absolute(Constants.CACTUS_SEED_ICON));
        seedFirePeashooterIcon = new Texture(Gdx.files.absolute(Constants.FIREPEASHOOTER_SEED_ICON));
        seedMegagatlingIcon = new Texture(Gdx.files.absolute(Constants.MEGAGATLING_SEED_ICON)); // آیکون جدید

        vases = new ArrayList<>();
        seedPackets = new ArrayList<>();
        plants = new ArrayList<>();
        basicZombies = new ArrayList<>();
        gargantuars = new ArrayList<>();
        imps = new ArrayList<>();
        effects = new ArrayList<>();

        plantFoodManager = new PlantFoodManager(plantFoodIcon);
        cheatButtonRect = new Rectangle(Constants.WORLD_WIDTH - 120, 10, 40, 40);

        startStage(1);
    }

    @Override
    public void addEffect(float x, float y, String pamPath, String clipName) {
        effects.add(new Effect(x, y, pamPath, clipName, pamPlayer));
    }

    @Override
    public void addEffect(float x, float y, String pamPath) {
        addEffect(x, y, pamPath, "animation");
    }

    private boolean hasPlantAt(int col, int row) {
        for (Plant p : plants) {
            if (!p.isDead() && p.getCol() == col && p.getRow() == row) {
                return true;
            }
        }
        return false;
    }

    private void startStage(int stageNumber) {
        this.stage = stageNumber;
        vases.clear(); seedPackets.clear(); plants.clear();
        basicZombies.clear(); gargantuars.clear(); imps.clear();
        effects.clear();

        int vaseCount = stageNumber * 6 + 6;
        totalVases = vaseCount; brokenVases = 0;
        isGameOver = false; isVictory = false;

        List<int[]> availableTiles = new ArrayList<>();
        for (int col = Constants.VASE_START_COL; col <= Constants.VASE_END_COL; col++) {
            for (int row = 0; row < Constants.ROWS; row++) {
                availableTiles.add(new int[]{col, row});
            }
        }
        for (int i = 0; i < vaseCount; i++) {
            int idx = random.nextInt(availableTiles.size());
            int[] pos = availableTiles.remove(idx);
            int col = pos[0], row = pos[1];
            Vase vase = new Vase(col, row, pamPlayer);
            vases.add(vase);
        }

        plantFoodManager.reset();
    }

    private int getEntityRow(Object obj) {
        if (obj instanceof Vase) return ((Vase) obj).getRow();
        if (obj instanceof SeedPacket) return ((SeedPacket) obj).getRow();
        if (obj instanceof Plant) return ((Plant) obj).getRow();
        if (obj instanceof ZombieInstance) return ((ZombieInstance) obj).lane;
        if (obj instanceof GargantuarZombie) return ((GargantuarZombie) obj).lane;
        if (obj instanceof ImpZombie) return ((ImpZombie) obj).lane;
        return 0;
    }

    private void renderEntity(Object obj, SpriteBatch batch) {
        if (obj instanceof Vase) ((Vase) obj).render(batch);
        else if (obj instanceof SeedPacket) ((SeedPacket) obj).render(batch);
        else if (obj instanceof Plant) ((Plant) obj).render(batch);
        else if (obj instanceof ZombieInstance) ((ZombieInstance) obj).render(batch);
        else if (obj instanceof GargantuarZombie) ((GargantuarZombie) obj).render(batch);
        else if (obj instanceof ImpZombie) ((ImpZombie) obj).render(batch);
    }

    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        stateTime += delta;
        update(delta);

        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        if (backgroundTexture != null) {
            batch.draw(backgroundTexture, 0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        }

        List<Object> combinedEntities = new ArrayList<>();
        combinedEntities.addAll(vases);
        combinedEntities.addAll(seedPackets);
        combinedEntities.addAll(plants);
        combinedEntities.addAll(basicZombies);
        combinedEntities.addAll(gargantuars);
        combinedEntities.addAll(imps);

        Collections.sort(combinedEntities, Comparator.comparingInt(this::getEntityRow));

        for (Object entity : combinedEntities) {
            renderEntity(entity, batch);
        }

        for (Effect e : effects) e.render(batch);

        plantFoodManager.render(batch);

        batch.end();
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1, 1, 1, 0.5f);
        shapeRenderer.rect(cheatButtonRect.x, cheatButtonRect.y, cheatButtonRect.width, cheatButtonRect.height);
        shapeRenderer.end();
        batch.begin();
        font.draw(batch, "+", cheatButtonRect.x + 12, cheatButtonRect.y + 28);
        font.draw(batch, "x " + plantFoodCount, cheatButtonRect.x - 45, cheatButtonRect.y + 28);

        if (plantFoodManager.isActive()) {
            float mouseX = Gdx.input.getX();
            float mouseY = Gdx.input.getY();
            plantFoodManager.renderCursor(batch, mouseX, mouseY, viewport);
        }

        if (isDraggingSeed && pickedSeed != null) {
            Vector3 worldPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(worldPos);
            batch.draw(pickedSeed.getIcon(),
                    worldPos.x - pickedSeed.getIcon().getWidth()/2f,
                    worldPos.y - pickedSeed.getIcon().getHeight()/2f);
        }

        font.draw(batch, "Stage: " + stage + " | Vases Left: " + (totalVases - brokenVases), 20, Constants.WORLD_HEIGHT - 20);

        if (isVictory) {
            font.draw(batch, "YOU WIN! (Stage " + stage + " Completed)", Constants.WORLD_WIDTH/2 - 100, Constants.WORLD_HEIGHT/2 + 20);
            font.draw(batch, "Click to continue", Constants.WORLD_WIDTH/2 - 80, Constants.WORLD_HEIGHT/2 - 20);
        }
        if (isGameOver) {
            font.draw(batch, "GAME OVER", Constants.WORLD_WIDTH/2 - 60, Constants.WORLD_HEIGHT/2 + 20);
            font.draw(batch, "Click to restart", Constants.WORLD_WIDTH/2 - 60, Constants.WORLD_HEIGHT/2 - 20);
        }

        batch.end();
        handleInput();
    }

    private void update(float delta) {
        if (isGameOver || isVictory) return;

        for (Vase v : vases) v.update(delta);
        for (int i = seedPackets.size() - 1; i >= 0; i--) {
            SeedPacket sp = seedPackets.get(i);
            sp.update(delta);
            if (sp.shouldDisappear()) seedPackets.remove(i);
        }

        if (isDraggingSeed && pickedSeed != null) {
            seedPickupTimer += delta;
            if (seedPickupTimer > 10.0f) {
                pickedSeed = null; isDraggingSeed = false; seedPickupTimer = 0;
            }
        }

        for (int i = effects.size() - 1; i >= 0; i--) {
            Effect e = effects.get(i);
            e.update(delta);
            if (e.isFinished()) effects.remove(i);
        }

        // ===== آپدیت زامبی‌های معمولی =====
        for (ZombieInstance z : basicZombies) {
            if (z.isDead) continue;
            if (z.isDying) { z.updateDeath(delta); continue; }
            boolean eating = false;
            for (Plant p : plants) {
                if (p.isDead()) continue;
                if (p.getRow() == z.lane && Math.abs(z.x - TileUtils.getTileCenterX(p.getCol())) < 30) {
                    eating = true;
                    p.takeDamage(50 * delta);
                    break;
                }
            }
            z.update(delta, eating);
        }
        basicZombies.removeIf(z -> z.isDead);

        // ===== آپدیت غول‌ها =====
        for (GargantuarZombie g : gargantuars) {
            if (g.isDead) continue;
            if (g.isDying) { g.updateDeath(delta); continue; }
            boolean eating = false;
            for (Plant p : plants) {
                if (p.isDead()) continue;
                if (p.getRow() == g.lane && Math.abs(g.x - TileUtils.getTileCenterX(p.getCol())) < 30) {
                    eating = true;
                    p.takeDamage(1500 * delta);
                    break;
                }
            }
            g.update(delta, eating);
            if (g.shouldThrowImp()) {
                g.throwImp();
                ImpZombie imp = new ImpZombie(g.lane, pamPlayer);
                imp.setPosition(TileUtils.getTileCenterX(3), TileUtils.getTileCenterY(g.lane) - 45f);
                imps.add(imp);
            }
        }
        gargantuars.removeIf(g -> g.isDead);

        // ===== آپدیت ایمپ‌ها =====
        for (ImpZombie imp : imps) {
            if (imp.isDead) continue;
            if (imp.isDying) { imp.updateDeath(delta); continue; }
            boolean eating = false;
            for (Plant p : plants) {
                if (p.isDead()) continue;
                if (p.getRow() == imp.lane && Math.abs(imp.x - TileUtils.getTileCenterX(p.getCol())) < 30) {
                    eating = true;
                    p.takeDamage(100 * delta);
                    break;
                }
            }
            imp.update(delta, eating);
        }
        imps.removeIf(imp -> imp.isDead);

        // ===== شلیک گیاهان =====
        List<ZombieInstance> aliveBasicZombies = new ArrayList<>();
        List<GargantuarZombie> aliveGargantuars = new ArrayList<>();
        List<ImpZombie> aliveImps = new ArrayList<>();

        for (ZombieInstance z : basicZombies) if (!z.isDead && !z.isDying) aliveBasicZombies.add(z);
        for (GargantuarZombie g : gargantuars) if (!g.isDead && !g.isDying) aliveGargantuars.add(g);
        for (ImpZombie imp : imps) if (!imp.isDead && !imp.isDying) aliveImps.add(imp);

        for (Plant p : plants) {
            if (p.isDead()) continue;
            p.update(delta);
            // گیاهانی که خودشان شلیک می‌کنند
            if (p instanceof BowlingBulbPlant || p instanceof CactusPlant || p instanceof CitronPlant ||
                    p instanceof FirePeashooterPlant || p instanceof MegagatlingPlant) {
                // این گیاه‌ها خودشان هدف‌گیری می‌کنند
            } else {
                List<Object> targets = new ArrayList<>();
                targets.addAll(aliveBasicZombies);
                targets.addAll(aliveGargantuars);
                targets.addAll(aliveImps);
                if (!targets.isEmpty()) p.shoot(targets, pamPlayer);
            }
        }

        // بررسی باخت
        for (ZombieInstance z : basicZombies) if (!z.isDead && !z.isDying && z.x < Constants.GAME_OVER_X) { isGameOver = true; return; }
        for (GargantuarZombie g : gargantuars) if (!g.isDead && !g.isDying && g.x < Constants.GAME_OVER_X) { isGameOver = true; return; }
        for (ImpZombie imp : imps) if (!imp.isDead && !imp.isDying && imp.x < Constants.GAME_OVER_X) { isGameOver = true; return; }

        if (brokenVases >= totalVases && basicZombies.isEmpty() && gargantuars.isEmpty() && imps.isEmpty()) {
            if (stage == 3) isVictory = true;
            else startStage(stage + 1);
        }
    }

    private void handleInput() {
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            float x = Gdx.input.getX();
            float y = Gdx.input.getY();

            Vector3 worldPos = new Vector3(x, y, 0);
            viewport.unproject(worldPos);

            if (cheatButtonRect.contains(worldPos.x, worldPos.y)) {
                plantFoodCount += 10;
                return;
            }

            if (plantFoodManager.isActive()) {
                if (plantFoodCount > 0) {
                    for (Plant p : plants) {
                        if (p.isDead()) continue;
                        float tileX = TileUtils.getTileX(p.getCol());
                        float tileY = TileUtils.getTileY(p.getRow());
                        float tileW = TileUtils.getTileWidth(p.getCol());
                        float tileH = Constants.TILE_H;
                        if (worldPos.x >= tileX && worldPos.x <= tileX + tileW &&
                                worldPos.y <= tileY && worldPos.y >= tileY - tileH) {

                            List<Object> targets = new ArrayList<>();
                            for (ZombieInstance z : basicZombies) if (!z.isDead && !z.isDying && z.lane == p.getRow()) targets.add(z);
                            for (GargantuarZombie g : gargantuars) if (!g.isDead && !g.isDying && g.lane == p.getRow()) targets.add(g);
                            for (ImpZombie imp : imps) if (!imp.isDead && !imp.isDying && imp.lane == p.getRow()) targets.add(imp);

                            p.applyPlantFood(targets, pamPlayer);
                            plantFoodCount--;
                            plantFoodManager.deactivate();
                            return;
                        }
                    }
                }
                plantFoodManager.deactivate();
                return;
            }

            if (isDraggingSeed && pickedSeed != null) {
                int[] tile = TileUtils.getTileFromClickNoOffset(x, y, viewport);
                if (tile != null && tile[0] <= 2 && !hasPlantAt(tile[0], tile[1])) {
                    int col = tile[0], row = tile[1];
                    Plant plant = null;
                    String type = pickedSeed.getPlantType();
                    if ("Peashooter".equals(type)) {
                        plant = new PeashooterPlant(col, row, pamPlayer, this);
                    } else if ("Repeater".equals(type)) {
                        plant = new RepeaterPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                    } else if ("Threepeater".equals(type)) {
                        plant = new ThreepeaterPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                    } else if ("SnowPea".equals(type)) {
                        plant = new SnowPeaPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                    } else if ("Rotorutabaga".equals(type)) {
                        plant = new RotorutabagaPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                    } else if ("Splitpea".equals(type)) {
                        plant = new SplitpeaPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                    } else if ("Citron".equals(type)) {
                        plant = new CitronPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                    } else if ("BowlingBulb".equals(type)) {
                        plant = new BowlingBulbPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                    } else if ("Cactus".equals(type)) {
                        plant = new CactusPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                    } else if ("FirePeashooter".equals(type)) {
                        plant = new FirePeashooterPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                    } else if ("Megagatling".equals(type)) {
                        plant = new MegagatlingPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                    }
                    if (plant != null) {
                        plants.add(plant);
                        pickedSeed = null; isDraggingSeed = false; seedPickupTimer = 0;
                        return;
                    }
                } else {
                    return;
                }
            }

            for (Vase v : vases) {
                if (v.isBroken()) continue;
                if (v.containsPoint(x, y, viewport)) {
                    v.breakVase(); brokenVases++;
                    VaseContent content = v.getContent();
                    if (content == VaseContent.SEED_PACKET) {
                        String[] plantTypes = {"Peashooter", "Repeater", "Threepeater", "SnowPea", "Rotorutabaga", "Splitpea", "Citron", "BowlingBulb", "Cactus", "FirePeashooter", "Megagatling"};
                        String plantType = plantTypes[random.nextInt(plantTypes.length)];
                        Texture icon;
                        switch (plantType) {
                            case "Peashooter": icon = seedPeashooterIcon; break;
                            case "Repeater": icon = seedRepeaterIcon; break;
                            case "Threepeater": icon = seedThreepeaterIcon; break;
                            case "SnowPea": icon = seedSnowPeaIcon; break;
                            case "Rotorutabaga": icon = seedRotorutabagaIcon; break;
                            case "Splitpea": icon = seedSplitpeaIcon; break;
                            case "Citron": icon = seedCitronIcon; break;
                            case "BowlingBulb": icon = seedBowlingBulbIcon; break;
                            case "Cactus": icon = seedCactusIcon; break;
                            case "FirePeashooter": icon = seedFirePeashooterIcon; break;
                            default: icon = seedMegagatlingIcon; break;
                        }
                        SeedPacket sp = new SeedPacket(v.getCol(), v.getRow(), icon, pamPlayer, plantType);
                        seedPackets.add(sp);
                    } else if (content == VaseContent.ZOMBIE) {
                        ZombieInstance z = new ZombieInstance(random.nextBoolean(), v.getRow(), pamPlayer);
                        z.x = TileUtils.getTileCenterX(v.getCol());
                        z.y = TileUtils.getTileCenterY(v.getRow()) - 48.5f;
                        basicZombies.add(z);
                    } else if (content == VaseContent.GARGANTUAR) {
                        GargantuarZombie g = new GargantuarZombie(v.getRow(), pamPlayer);
                        g.x = TileUtils.getTileCenterX(v.getCol());
                        g.y = TileUtils.getTileCenterY(v.getRow()) - 48.5f;
                        gargantuars.add(g);
                    }
                    break;
                }
            }

            for (SeedPacket sp : seedPackets) {
                if (sp.containsPoint(x, y, viewport)) {
                    pickedSeed = sp; isDraggingSeed = true; seedPickupTimer = 0;
                    seedPackets.remove(sp);
                    break;
                }
            }

            if (plantFoodManager.isButtonClicked(x, y, viewport)) {
                if (plantFoodCount > 0) plantFoodManager.toggle();
            }
        }
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public void dispose() {
        batch.dispose(); shapeRenderer.dispose(); font.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (plantFoodIcon != null) plantFoodIcon.dispose();
        if (seedPeashooterIcon != null) seedPeashooterIcon.dispose();
        if (seedRepeaterIcon != null) seedRepeaterIcon.dispose();
        if (seedThreepeaterIcon != null) seedThreepeaterIcon.dispose();
        if (seedSnowPeaIcon != null) seedSnowPeaIcon.dispose();
        if (seedRotorutabagaIcon != null) seedRotorutabagaIcon.dispose();
        if (seedSplitpeaIcon != null) seedSplitpeaIcon.dispose();
        if (seedCitronIcon != null) seedCitronIcon.dispose();
        if (seedBowlingBulbIcon != null) seedBowlingBulbIcon.dispose();
        if (seedCactusIcon != null) seedCactusIcon.dispose();
        if (seedFirePeashooterIcon != null) seedFirePeashooterIcon.dispose();
        if (seedMegagatlingIcon != null) seedMegagatlingIcon.dispose();
        if (textureBank != null) textureBank.dispose();
        if (plantFoodManager != null) plantFoodManager.dispose();
    }
}