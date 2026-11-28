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
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import Ap.Sut.entities.*;
import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class ZombieSideGame implements EffectAdder {
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Viewport viewport;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;

    private TextureBank textureBank;
    private PamPlayer pamPlayer;

    private Texture nightBackground;
    private Texture sunIcon;
    private Texture brainIcon;
    private Texture selectTexture;

    private Texture zombieDarkCard;
    private Texture zombieArmor1Card;
    private Texture zombieArmor2Card;
    private Texture zombieGargantuarCard;
    private Texture zombieImpCard;
    private Texture zombieAllStarCard;
    private Texture zombieNewspaperCard;
    private Texture zombiePianoCard;
    private Texture zombieEgyptBasicCard;
    private Texture zombieDarkArmor3Card;

    private int sunCount = 150;
    private List<Plant> plants;
    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;
    private List<SunProductionZombie> sunZombies;
    private List<ZombieModernAllStar> allStarZombies;
    private List<ZombieNewspaper> newspaperZombies;
    private List<ZombiePiano> pianoZombies;
    private List<ZombieEgyptBasic> egyptZombies;
    private List<ZombieDarkArmor3> darkArmor3Zombies;

    private List<Effect> effects;
    private List<Brain> brains;

    // ست برای زامبی‌هایی که مغز خورده‌اند (دیگر ضروری نیست، ولی نگه می‌داریم)
    private Set<Object> zombiesThatAteBrain = new HashSet<>();

    private Texture brainTexture;
    private int stage = 1;
    private boolean isVictory = false;
    private boolean isGameOver = false;

    private List<ZombieCard> zombieCards;
    private ZombieCard selectedCard = null;
    private boolean isDragging = false;

    private Random random = new Random();
    private float stateTime = 0;

    private float pianoLaneSwitchTimer = 0;
    private static final float PIANO_LANE_SWITCH_INTERVAL = 3.0f;

    private static class ZombieCard {
        String name;
        Texture icon;
        int cost;
        float rechargeTime;
        float rechargeTimer;
        boolean available;
        Rectangle bounds;

        ZombieCard(String name, Texture icon, int cost, float rechargeTime) {
            this.name = name;
            this.icon = icon;
            this.cost = cost;
            this.rechargeTime = rechargeTime;
            this.rechargeTimer = 0;
            this.available = true;
            this.bounds = new Rectangle();
        }
    }

    public static class Brain {
        public float x, y;
        public boolean eaten;
        public Brain(float x, float y) {
            this.x = x;
            this.y = y;
            this.eaten = false;
        }
    }

    public ZombieSideGame() {}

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

        nightBackground = new Texture(Gdx.files.absolute(Constants.NIGHT_BACKGROUND));
        sunIcon = new Texture(Gdx.files.absolute(Constants.SUN_ICON));
        brainTexture = new Texture(Gdx.files.absolute(Constants.BRAIN_ICON));
        selectTexture = new Texture(Gdx.files.absolute(Constants.SELECT_PATH));

        zombieDarkCard = new Texture(Gdx.files.absolute(Constants.ZOMBIE_DARK_CARD));
        zombieArmor1Card = new Texture(Gdx.files.absolute(Constants.ZOMBIE_ARMOR1_CARD));
        zombieArmor2Card = new Texture(Gdx.files.absolute(Constants.ZOMBIE_ARMOR2_CARD));
        zombieGargantuarCard = new Texture(Gdx.files.absolute(Constants.ZOMBIE_GARGANTUAR_CARD));
        zombieImpCard = new Texture(Gdx.files.absolute(Constants.ZOMBIE_IMP_CARD));

        zombieAllStarCard = new Texture(Gdx.files.absolute(Constants.ASSETS_PATH + "/Exports/modern_allstar.png"));
        zombieNewspaperCard = new Texture(Gdx.files.absolute(Constants.ASSETS_PATH + "/Exports/modern_newspaper.png"));
        zombiePianoCard = new Texture(Gdx.files.absolute(Constants.ASSETS_PATH + "/Exports/piano.png"));
        zombieEgyptBasicCard = new Texture(Gdx.files.absolute(Constants.ASSETS_PATH + "/Exports/mummy_armor4.png"));
        zombieDarkArmor3Card = new Texture(Gdx.files.absolute(Constants.ASSETS_PATH + "/Exports/dark_armor3.png"));

        plants = new ArrayList<>();
        basicZombies = new ArrayList<>();
        gargantuars = new ArrayList<>();
        imps = new ArrayList<>();
        sunZombies = new ArrayList<>();
        allStarZombies = new ArrayList<>();
        newspaperZombies = new ArrayList<>();
        pianoZombies = new ArrayList<>();
        egyptZombies = new ArrayList<>();
        darkArmor3Zombies = new ArrayList<>();
        effects = new ArrayList<>();
        brains = new ArrayList<>();

        // لیست کارت‌ها در setupStage ساخته می‌شود
        setupStage();
    }

    // ===== متد جدید برای ساخت کارت‌های هر مرحله =====
    private List<ZombieCard> createZombieCardsForStage(int stage) {
        List<ZombieCard> cards = new ArrayList<>();
        if (stage == 1) {
            cards.add(new ZombieCard("Zombie", zombieDarkCard, 50, 5));
            cards.add(new ZombieCard("ConeZombie", zombieArmor1Card, 75, 7));
            cards.add(new ZombieCard("BucketZombie", zombieArmor2Card, 100, 10));
            cards.add(new ZombieCard("Imp", zombieImpCard, 25, 3));
            cards.add(new ZombieCard("AllStar", zombieAllStarCard, 125, 12));
        } else if (stage == 2) {
            cards.add(new ZombieCard("Newspaper", zombieNewspaperCard, 75, 8));
            cards.add(new ZombieCard("Piano", zombiePianoCard, 200, 25));
            cards.add(new ZombieCard("EgyptBasic", zombieEgyptBasicCard, 50, 6));
            cards.add(new ZombieCard("DarkArmor3", zombieDarkArmor3Card, 100, 10));
            cards.add(new ZombieCard("Gargantuar", zombieGargantuarCard, 150, 20));
        } else {
            cards.add(new ZombieCard("Zombie", zombieDarkCard, 50, 5));
            cards.add(new ZombieCard("BucketZombie", zombieArmor2Card, 100, 10));
            cards.add(new ZombieCard("Newspaper", zombieNewspaperCard, 75, 8));
            cards.add(new ZombieCard("AllStar", zombieAllStarCard, 125, 12));
            cards.add(new ZombieCard("Piano", zombiePianoCard, 200, 25));
        }
        return cards;
    }

    private void setupStage() {
        plants.clear();
        basicZombies.clear();
        gargantuars.clear();
        imps.clear();
        sunZombies.clear();
        allStarZombies.clear();
        newspaperZombies.clear();
        pianoZombies.clear();
        egyptZombies.clear();
        darkArmor3Zombies.clear();
        effects.clear();
        brains.clear();
        zombiesThatAteBrain.clear();

        // مغزها: از بالا به پایین (لاین 0 = 535، لاین 1 = 432، لاین 2 = 334، لاین 3 = 239، لاین 4 = 155)
        float[] brainY = {535, 432, 334, 239, 155};
        for (int i = 0; i < 5; i++) {
            brains.add(new Brain(204, brainY[i]));
        }

        int minPlants = 2 + stage;
        int maxPlants = 3 + stage;
        for (int row = 0; row < Constants.ROWS; row++) {
            int numPlants = random.nextInt(maxPlants - minPlants + 1) + minPlants;
            List<Integer> cols = new ArrayList<>();
            for (int c = 0; c < 6; c++) cols.add(c);
            Collections.shuffle(cols, random);
            for (int i = 0; i < numPlants; i++) {
                int col = cols.get(i);
                int plantType = random.nextInt(6);
                Plant plant = null;
                if (plantType == 0) plant = new PeashooterPlant(col, row, pamPlayer, this);
                else if (plantType == 1) plant = new SnowPeaPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                else if (plantType == 2) plant = new ThreepeaterPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                else if (plantType == 3) plant = new SplitpeaPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                else if (plantType == 4) plant = new RepeaterPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                else plant = new RotorutabagaPlant(col, row, pamPlayer, this, basicZombies, gargantuars, imps);
                plants.add(plant);
            }
        }

        for (int i = 0; i < Constants.ROWS; i++) {
            SunProductionZombie sz = new SunProductionZombie(i, pamPlayer);
            sz.setPosition(Constants.WORLD_WIDTH + 100, TileUtils.getTileCenterY(i) - 45);
            sunZombies.add(sz);
        }

        List<Integer> zombieTypes = new ArrayList<>();
        for (int i = 0; i < 5; i++) zombieTypes.add(i);
        Collections.shuffle(zombieTypes, random);
        for (int i = 0; i < 5; i++) {
            int lane = random.nextInt(Constants.ROWS);
            int type = zombieTypes.get(i);
            switch (type) {
                case 0:
                    ZombieModernAllStar z1 = new ZombieModernAllStar(lane, pamPlayer);
                    z1.setPosition(TileUtils.getTileCenterX(8), TileUtils.getTileCenterY(lane) - 45);
                    allStarZombies.add(z1);
                    break;
                case 1:
                    ZombieNewspaper z2 = new ZombieNewspaper(lane, pamPlayer);
                    z2.setPosition(TileUtils.getTileCenterX(8), TileUtils.getTileCenterY(lane) - 45);
                    newspaperZombies.add(z2);
                    break;
                case 2:
                    ZombiePiano z3 = new ZombiePiano(lane, pamPlayer);
                    z3.setPosition(TileUtils.getTileCenterX(8), TileUtils.getTileCenterY(lane) - 68.5f);
                    pianoZombies.add(z3);
                    break;
                case 3:
                    ZombieEgyptBasic z4 = new ZombieEgyptBasic(lane, pamPlayer);
                    z4.setPosition(TileUtils.getTileCenterX(8), TileUtils.getTileCenterY(lane) - 45);
                    egyptZombies.add(z4);
                    break;
                case 4:
                    ZombieDarkArmor3 z5 = new ZombieDarkArmor3(lane, pamPlayer);
                    z5.setPosition(TileUtils.getTileCenterX(8), TileUtils.getTileCenterY(lane) - 45);
                    darkArmor3Zombies.add(z5);
                    break;
            }
        }

        isVictory = false;
        isGameOver = false;
        sunCount = Constants.STARTING_SUN;

        // ===== تنظیم کارت‌های مرحله =====
        zombieCards = createZombieCardsForStage(stage);
        for (ZombieCard card : zombieCards) {
            card.available = true;
            card.rechargeTimer = 0;
        }
    }

    public class SunProductionZombie extends BucketZombie {
        private float productionTimer = 0;
        private float productionRate = 15;
        private float baseRate = 5;
        private float timeElapsed = 0;

        public SunProductionZombie(int lane, PamPlayer pamPlayer) {
            super(lane, pamPlayer);
        }

        public void setPosition(float x, float y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public void update(float delta, boolean eating) {
            if (isDead) return;
            if (isDying) {
                deathTimer += delta;
                if (deathTimer > 0.5f) isDead = true;
                return;
            }
            super.update(delta, eating);
            timeElapsed += delta;
            productionTimer += delta;
            float currentRate = (baseRate + (timeElapsed / 30f) * productionRate) / 2.2f;
            if (productionTimer >= currentRate) {
                productionTimer = 0;
                sunCount += 25;
            }
        }
    }

    @Override
    public void addEffect(float x, float y, String pamPath, String clipName) {
        effects.add(new Effect(x, y, pamPath, clipName, pamPlayer));
    }

    @Override
    public void addEffect(float x, float y, String pamPath) {
        addEffect(x, y, pamPath, "animation");
    }

    private int getEntityRow(Object obj) {
        if (obj instanceof Plant) return ((Plant) obj).getRow();
        if (obj instanceof ZombieInstance) return ((ZombieInstance) obj).lane;
        if (obj instanceof GargantuarZombie) return ((GargantuarZombie) obj).lane;
        if (obj instanceof ImpZombie) return ((ImpZombie) obj).lane;
        if (obj instanceof SunProductionZombie) return ((SunProductionZombie) obj).lane;
        if (obj instanceof ZombieModernAllStar) return ((ZombieModernAllStar) obj).lane;
        if (obj instanceof ZombieNewspaper) return ((ZombieNewspaper) obj).lane;
        if (obj instanceof ZombiePiano) return ((ZombiePiano) obj).lane;
        if (obj instanceof ZombieEgyptBasic) return ((ZombieEgyptBasic) obj).lane;
        if (obj instanceof ZombieDarkArmor3) return ((ZombieDarkArmor3) obj).lane;
        return 0;
    }

    private void renderEntity(Object obj, SpriteBatch batch) {
        if (obj instanceof Plant) ((Plant) obj).render(batch);
        else if (obj instanceof ZombieInstance) {
            ZombieInstance z = (ZombieInstance) obj;
            if (z.isDying && z.deathTimer > 0.4f) return;
            z.render(batch);
        }
        else if (obj instanceof GargantuarZombie) {
            GargantuarZombie g = (GargantuarZombie) obj;
            if (g.isDying && g.deathTimer > 0.4f) return;
            g.render(batch);
        }
        else if (obj instanceof ImpZombie) {
            ImpZombie imp = (ImpZombie) obj;
            if (imp.isDying && imp.deathTimer > 0.4f) return;
            imp.render(batch);
        }
        else if (obj instanceof SunProductionZombie) {
            SunProductionZombie sz = (SunProductionZombie) obj;
            if (sz.isDying && sz.deathTimer > 0.4f) return;
            sz.render(batch);
        }
        else if (obj instanceof ZombieModernAllStar) {
            ZombieModernAllStar z = (ZombieModernAllStar) obj;
            if (z.isDying && z.deathTimer > 0.4f) return;
            z.render(batch);
        }
        else if (obj instanceof ZombieNewspaper) {
            ZombieNewspaper z = (ZombieNewspaper) obj;
            if (z.isDying && z.deathTimer > 0.4f) return;
            z.render(batch);
        }
        else if (obj instanceof ZombiePiano) {
            ZombiePiano z = (ZombiePiano) obj;
            if (z.isDying && z.deathTimer > 0.4f) return;
            z.render(batch);
        }
        else if (obj instanceof ZombieEgyptBasic) {
            ZombieEgyptBasic z = (ZombieEgyptBasic) obj;
            if (z.isDying && z.deathTimer > 0.4f) return;
            z.render(batch);
        }
        else if (obj instanceof ZombieDarkArmor3) {
            ZombieDarkArmor3 z = (ZombieDarkArmor3) obj;
            if (z.isDying && z.deathTimer > 0.4f) return;
            z.render(batch);
        }
    }

    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        stateTime += delta;
        update(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        if (nightBackground != null) batch.draw(nightBackground, 0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        batch.end();

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1, 0, 0, 0.5f);
        shapeRenderer.rect(Constants.ZOMBIE_SIDE_RED_LINE_X, 86, 3, 481);
        shapeRenderer.end();

        // ===== هایلایت سطر زیر موس =====
       
            // اگر موس بیرون از شبکه بود، نزدیک‌ترین سطر را انتخاب کن
            // ===== هایلایت سطر زیر موس (با شیفت ۱۰۰ پیکسلی به پایین) =====
            Vector3 mouseWorld = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(mouseWorld);
            int hoveredRow = -1;
            for (int row = 0; row < Constants.ROWS; row++) {
                float rowTop = TileUtils.getTileY(row) - 100; // شیفت به پایین
                float rowBottom = rowTop - Constants.TILE_H;
                if (mouseWorld.y <= rowTop + 10 && mouseWorld.y >= rowBottom - 10) {
                    hoveredRow = row;
                    break;
                }
            }
            if (hoveredRow >= 0 && hoveredRow < Constants.ROWS) {
                float rowY = TileUtils.getTileY(hoveredRow) - 100; // شیفت به پایین
                float rowHeight = Constants.TILE_H;
                float rectX = Constants.START_X;
                float rectWidth = Constants.WORLD_WIDTH - Constants.START_X;
                shapeRenderer.setProjectionMatrix(camera.combined);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
                shapeRenderer.setColor(1, 1, 1, 0.2f);
                shapeRenderer.rect(rectX, rowY - rowHeight, rectWidth, rowHeight);
                shapeRenderer.end();
            }
        // ===== پایان هایلایت =====

        batch.begin();
        for (Brain brain : brains) {
            if (!brain.eaten) batch.draw(brainTexture, brain.x - 20, brain.y - 20, 40, 40);
        }
        batch.end();

        batch.begin();
        List<Object> entities = new ArrayList<>();
        entities.addAll(plants);
        entities.addAll(basicZombies);
        entities.addAll(gargantuars);
        entities.addAll(imps);
        entities.addAll(sunZombies);
        entities.addAll(allStarZombies);
        entities.addAll(newspaperZombies);
        entities.addAll(pianoZombies);
        entities.addAll(egyptZombies);
        entities.addAll(darkArmor3Zombies);
        Collections.sort(entities, Comparator.comparingInt(this::getEntityRow));
        for (Object entity : entities) renderEntity(entity, batch);
        for (Effect e : effects) e.render(batch);
        batch.end();

        batch.begin();
        batch.draw(sunIcon, 20, Constants.WORLD_HEIGHT - 70, 50, 50);
        font.draw(batch, String.valueOf(sunCount), 80, Constants.WORLD_HEIGHT - 35);
        float cardX = 600;
        float cardY = Constants.WORLD_HEIGHT - 90;
        for (ZombieCard card : zombieCards) {
            batch.draw(card.icon, cardX, cardY, 60, 60);
            font.draw(batch, String.valueOf(card.cost), cardX, cardY + 65);
            if (!card.available) font.draw(batch, "Recharge: " + (int)card.rechargeTimer + "s", cardX, cardY - 10);
            card.bounds.set(cardX, cardY, 60, 60);
            cardX += 70;
        }
        if (isDragging && selectedCard != null) {
            batch.draw(selectTexture, selectedCard.bounds.x, selectedCard.bounds.y, selectedCard.bounds.width, selectedCard.bounds.height);
            Vector3 mousePos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(mousePos);
            batch.draw(selectedCard.icon, mousePos.x - 30, mousePos.y - 30, 60, 60);
        }
        font.draw(batch, "Stage: " + stage, 20, Constants.WORLD_HEIGHT - 20);
        if (isVictory) {
            font.draw(batch, "YOU WIN!", Constants.WORLD_WIDTH / 2 - 50, Constants.WORLD_HEIGHT / 2 + 20);
            font.draw(batch, "Click to continue", Constants.WORLD_WIDTH / 2 - 80, Constants.WORLD_HEIGHT / 2 - 20);
        }
        if (isGameOver) {
            font.draw(batch, "GAME OVER", Constants.WORLD_WIDTH / 2 - 60, Constants.WORLD_HEIGHT / 2 + 20);
            font.draw(batch, "Click to restart", Constants.WORLD_WIDTH / 2 - 60, Constants.WORLD_HEIGHT / 2 - 20);
        }
        batch.end();
        handleInput();
    }

    private void update(float delta) {
        if (isVictory || isGameOver) return;

        // ===== آپدیت زامبی‌های معمولی =====
        for (ZombieInstance z : basicZombies) {
            if (z.isDead || z.isDying) continue;
            boolean eating = false;
            // خوردن گیاه
            for (Plant p : plants) {
                if (p.isDead()) continue;
                if (p.getRow() == z.lane && Math.abs(z.x - TileUtils.getTileCenterX(p.getCol())) < 30) {
                    eating = true;
                    p.takeDamage(50 * delta);
                    break;
                }
            }
            // توقف در x=204 (همه زامبی‌ها)
            if (!z.isStopped && z.x <= 204 + 20) {
                z.isStopped = true;
                eating = true;
                // اگر مغز این لاین هنوز موجود است، بخورد
                for (int i = 0; i < brains.size(); i++) {
                    Brain brain = brains.get(i);
                    if (!brain.eaten && i == z.lane && Math.abs(z.x - brain.x) < 30) {
                        brain.eaten = true;
                        zombiesThatAteBrain.add(z);
                        break;
                    }
                }
            }
            z.update(delta, eating);
        }

        // ===== آپدیت غول‌ها =====
        for (GargantuarZombie g : gargantuars) {
            if (g.isDead || g.isDying) continue;
            boolean eating = false;
            for (Plant p : plants) {
                if (p.isDead()) continue;
                if (p.getRow() == g.lane && Math.abs(g.x - TileUtils.getTileCenterX(p.getCol())) < 30) {
                    eating = true;
                    p.takeDamage(1500 * delta);
                    break;
                }
            }
            if (!g.isStopped && g.x <= 204 + 20) {
                g.isStopped = true;
                eating = true;
                for (int i = 0; i < brains.size(); i++) {
                    Brain brain = brains.get(i);
                    if (!brain.eaten && i == g.lane && Math.abs(g.x - brain.x) < 30) {
                        brain.eaten = true;
                        zombiesThatAteBrain.add(g);
                        break;
                    }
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

        // ===== آپدیت ایمپ‌ها =====
        for (ImpZombie imp : imps) {
            if (imp.isDead || imp.isDying) continue;
            boolean eating = false;
            for (Plant p : plants) {
                if (p.isDead()) continue;
                if (p.getRow() == imp.lane && Math.abs(imp.x - TileUtils.getTileCenterX(p.getCol())) < 30) {
                    eating = true;
                    p.takeDamage(100 * delta);
                    break;
                }
            }
            if (!imp.isStopped && imp.x <= 204 + 20) {
                imp.isStopped = true;
                eating = true;
                for (int i = 0; i < brains.size(); i++) {
                    Brain brain = brains.get(i);
                    if (!brain.eaten && i == imp.lane && Math.abs(imp.x - brain.x) < 30) {
                        brain.eaten = true;
                        zombiesThatAteBrain.add(imp);
                        break;
                    }
                }
            }
            imp.update(delta, eating);
        }

        // ===== آپدیت زامبی‌های خورشیدساز =====
        for (SunProductionZombie sz : sunZombies) {
            if (sz.isDead) continue;
            boolean eating = false;
            for (Plant p : plants) {
                if (p.isDead()) continue;
                if (p.getRow() == sz.lane && Math.abs(sz.x - TileUtils.getTileCenterX(p.getCol())) < 30) {
                    eating = true;
                    p.takeDamage(50 * delta);
                    break;
                }
            }
            if (!sz.isStopped && sz.x <= 204 + 20) {
                sz.isStopped = true;
                eating = true;
                for (int i = 0; i < brains.size(); i++) {
                    Brain brain = brains.get(i);
                    if (!brain.eaten && i == sz.lane && Math.abs(sz.x - brain.x) < 30) {
                        brain.eaten = true;
                        zombiesThatAteBrain.add(sz);
                        break;
                    }
                }
            }
            sz.update(delta, eating);
        }

        // ===== آپدیت زامبی‌های جدید =====
        for (ZombieModernAllStar z : allStarZombies) {
            if (z.isDead || z.isDying) continue;
            boolean eating = false;
            for (Plant p : plants) {
                if (p.isDead()) continue;
                if (p.getRow() == z.lane && Math.abs(z.x - TileUtils.getTileCenterX(p.getCol())) < 30) {
                    eating = true;
                    p.takeDamage(100 * delta);
                    break;
                }
            }
            if (!z.isStopped && z.x <= 204 + 20) {
                z.isStopped = true;
                eating = true;
                for (int i = 0; i < brains.size(); i++) {
                    Brain brain = brains.get(i);
                    if (!brain.eaten && i == z.lane && Math.abs(z.x - brain.x) < 30) {
                        brain.eaten = true;
                        zombiesThatAteBrain.add(z);
                        break;
                    }
                }
            }
            z.update(delta, eating);
        }
        for (ZombieNewspaper z : newspaperZombies) {
            if (z.isDead || z.isDying) continue;
            boolean eating = false;
            for (Plant p : plants) {
                if (p.isDead()) continue;
                if (p.getRow() == z.lane && Math.abs(z.x - TileUtils.getTileCenterX(p.getCol())) < 30) {
                    eating = true;
                    p.takeDamage(200 * delta);
                    break;
                }
            }
            if (!z.isStopped && z.x <= 204 + 20) {
                z.isStopped = true;
                eating = true;
                for (int i = 0; i < brains.size(); i++) {
                    Brain brain = brains.get(i);
                    if (!brain.eaten && i == z.lane && Math.abs(z.x - brain.x) < 30) {
                        brain.eaten = true;
                        zombiesThatAteBrain.add(z);
                        break;
                    }
                }
            }
            z.update(delta, eating);
        }
        for (ZombiePiano z : pianoZombies) {
            if (z.isDead || z.isDying) continue;
            boolean eating = false;
            for (Plant p : plants) {
                if (p.isDead()) continue;
                if (p.getRow() == z.lane && Math.abs(z.x - TileUtils.getTileCenterX(p.getCol())) < 30) {
                    eating = true;
                    p.takeDamage(4000 * delta);
                    break;
                }
            }
            if (!z.isStopped && z.x <= 204 + 20) {
                z.isStopped = true;
                eating = true;
                for (int i = 0; i < brains.size(); i++) {
                    Brain brain = brains.get(i);
                    if (!brain.eaten && i == z.lane && Math.abs(z.x - brain.x) < 30) {
                        brain.eaten = true;
                        zombiesThatAteBrain.add(z);
                        break;
                    }
                }
            }
            z.update(delta, eating);
        }
        for (ZombieEgyptBasic z : egyptZombies) {
            if (z.isDead || z.isDying) continue;
            boolean eating = false;
            for (Plant p : plants) {
                if (p.isDead()) continue;
                if (p.getRow() == z.lane && Math.abs(z.x - TileUtils.getTileCenterX(p.getCol())) < 30) {
                    eating = true;
                    p.takeDamage(100 * delta);
                    break;
                }
            }
            if (!z.isStopped && z.x <= 204 + 20) {
                z.isStopped = true;
                eating = true;
                for (int i = 0; i < brains.size(); i++) {
                    Brain brain = brains.get(i);
                    if (!brain.eaten && i == z.lane && Math.abs(z.x - brain.x) < 30) {
                        brain.eaten = true;
                        zombiesThatAteBrain.add(z);
                        break;
                    }
                }
            }
            z.update(delta, eating);
        }
        for (ZombieDarkArmor3 z : darkArmor3Zombies) {
            if (z.isDead || z.isDying) continue;
            boolean eating = false;
            for (Plant p : plants) {
                if (p.isDead()) continue;
                if (p.getRow() == z.lane && Math.abs(z.x - TileUtils.getTileCenterX(p.getCol())) < 30) {
                    eating = true;
                    p.takeDamage(100 * delta);
                    break;
                }
            }
            if (!z.isStopped && z.x <= 204 + 20) {
                z.isStopped = true;
                eating = true;
                for (int i = 0; i < brains.size(); i++) {
                    Brain brain = brains.get(i);
                    if (!brain.eaten && i == z.lane && Math.abs(z.x - brain.x) < 30) {
                        brain.eaten = true;
                        zombiesThatAteBrain.add(z);
                        break;
                    }
                }
            }
            z.update(delta, eating);
        }

        // ===== قابلیت جابه‌جایی لاین توسط پیانو =====
        boolean anyPianoPlaying = false;
        for (ZombiePiano z : pianoZombies) {
            if (!z.isPianoDestroyed() && !z.isDead && !z.isDying) {
                anyPianoPlaying = true;
                break;
            }
        }
        if (anyPianoPlaying) {
            pianoLaneSwitchTimer += delta;
            if (pianoLaneSwitchTimer >= PIANO_LANE_SWITCH_INTERVAL) {
                pianoLaneSwitchTimer = 0;
                List<Object> allZombies = new ArrayList<>();
                allZombies.addAll(basicZombies);
                allZombies.addAll(gargantuars);
                allZombies.addAll(imps);
                allZombies.addAll(sunZombies);
                allZombies.addAll(allStarZombies);
                allZombies.addAll(newspaperZombies);
                allZombies.addAll(egyptZombies);
                allZombies.addAll(darkArmor3Zombies);
                if (!allZombies.isEmpty()) {
                    Object zombie = allZombies.get(random.nextInt(allZombies.size()));
                    int currentLane = getEntityRow(zombie);
                    int newLane = currentLane + (random.nextBoolean() ? 1 : -1);
                    newLane = Math.max(0, Math.min(Constants.ROWS - 1, newLane));
                    if (zombie instanceof ZombieInstance) {
                        ZombieInstance z = (ZombieInstance) zombie;
                        z.lane = newLane;
                        z.y = TileUtils.getTileCenterY(newLane) - 45;
                    } else if (zombie instanceof GargantuarZombie) {
                        GargantuarZombie g = (GargantuarZombie) zombie;
                        g.lane = newLane;
                        g.y = TileUtils.getTileCenterY(newLane) - 48.5f;
                    } else if (zombie instanceof ImpZombie) {
                        ImpZombie imp = (ImpZombie) zombie;
                        imp.lane = newLane;
                        imp.y = TileUtils.getTileCenterY(newLane) - 45;
                    } else if (zombie instanceof SunProductionZombie) {
                        SunProductionZombie sz = (SunProductionZombie) zombie;
                        sz.lane = newLane;
                        sz.y = TileUtils.getTileCenterY(newLane) - 45;
                    } else if (zombie instanceof ZombieModernAllStar) {
                        ZombieModernAllStar z = (ZombieModernAllStar) zombie;
                        z.lane = newLane;
                        z.y = TileUtils.getTileCenterY(newLane) - 45;
                    } else if (zombie instanceof ZombieNewspaper) {
                        ZombieNewspaper z = (ZombieNewspaper) zombie;
                        z.lane = newLane;
                        z.y = TileUtils.getTileCenterY(newLane) - 45;
                    } else if (zombie instanceof ZombieEgyptBasic) {
                        ZombieEgyptBasic z = (ZombieEgyptBasic) zombie;
                        z.lane = newLane;
                        z.y = TileUtils.getTileCenterY(newLane) - 45;
                    } else if (zombie instanceof ZombieDarkArmor3) {
                        ZombieDarkArmor3 z = (ZombieDarkArmor3) zombie;
                        z.lane = newLane;
                        z.y = TileUtils.getTileCenterY(newLane) - 45;
                    }
                }
            }
        } else {
            pianoLaneSwitchTimer = 0;
        }

        // ===== آپدیت زامبی‌های در حال مرگ =====
        for (ZombieInstance z : basicZombies) if (z.isDying) { z.updateDeath(delta); if (z.deathTimer > 0.5f) z.isDead = true; }
        for (GargantuarZombie g : gargantuars) if (g.isDying) { g.updateDeath(delta); if (g.deathTimer > 0.5f) g.isDead = true; }
        for (ImpZombie imp : imps) if (imp.isDying) { imp.updateDeath(delta); if (imp.deathTimer > 0.5f) imp.isDead = true; }
        for (SunProductionZombie sz : sunZombies) if (sz.isDying) { sz.updateDeath(delta); if (sz.deathTimer > 0.5f) sz.isDead = true; }
        for (ZombieModernAllStar z : allStarZombies) if (z.isDying) { z.updateDeath(delta); if (z.deathTimer > 0.5f) z.isDead = true; }
        for (ZombieNewspaper z : newspaperZombies) if (z.isDying) { z.updateDeath(delta); if (z.deathTimer > 0.5f) z.isDead = true; }
        for (ZombiePiano z : pianoZombies) if (z.isDying) { z.updateDeath(delta); if (z.deathTimer > 0.5f) z.isDead = true; }
        for (ZombieEgyptBasic z : egyptZombies) if (z.isDying) { z.updateDeath(delta); if (z.deathTimer > 0.5f) z.isDead = true; }
        for (ZombieDarkArmor3 z : darkArmor3Zombies) if (z.isDying) { z.updateDeath(delta); if (z.deathTimer > 0.5f) z.isDead = true; }

        // ===== حذف زامبی‌های مرده =====
        basicZombies.removeIf(z -> z.isDead);
        gargantuars.removeIf(g -> g.isDead);
        imps.removeIf(imp -> imp.isDead);
        sunZombies.removeIf(sz -> sz.isDead);
        allStarZombies.removeIf(z -> z.isDead);
        newspaperZombies.removeIf(z -> z.isDead);
        pianoZombies.removeIf(z -> z.isDead);
        egyptZombies.removeIf(z -> z.isDead);
        darkArmor3Zombies.removeIf(z -> z.isDead);

        // ===== آپدیت گیاهان =====
        for (Plant p : plants) {
            if (p.isDead()) continue;
            p.update(delta);
            List<Object> targets = new ArrayList<>();
            targets.addAll(basicZombies);
            targets.addAll(gargantuars);
            targets.addAll(imps);
            targets.addAll(sunZombies);
            targets.addAll(allStarZombies);
            targets.addAll(newspaperZombies);
            targets.addAll(pianoZombies);
            targets.addAll(egyptZombies);
            targets.addAll(darkArmor3Zombies);
            if (!targets.isEmpty()) p.shoot(targets, pamPlayer);
        }

        // ===== آپدیت افکت‌ها =====
        for (int i = effects.size() - 1; i >= 0; i--) {
            Effect e = effects.get(i);
            e.update(delta);
            if (e.isFinished()) effects.remove(i);
        }

        // ===== آپدیت شارژ کارت‌ها =====
        for (ZombieCard card : zombieCards) {
            if (!card.available) {
                card.rechargeTimer -= delta;
                if (card.rechargeTimer <= 0) { card.available = true; card.rechargeTimer = 0; }
            }
        }

        // ===== بررسی برد =====
        boolean allBrainsEaten = true;
        for (Brain brain : brains) if (!brain.eaten) { allBrainsEaten = false; break; }
        if (allBrainsEaten) {
            if (stage == 3) {
                isVictory = true;
            } else {
                stage++;
                setupStage();
                return;
            }
        }

        // ===== بررسی باخت (اصلاح‌شده) =====
        boolean anyActiveZombie = false;

        // بررسی همه لیست‌های زامبی
        for (ZombieInstance z : basicZombies) {
            if (!z.isDead && !z.isDying && !z.isStopped) { anyActiveZombie = true; break; }
        }
        if (!anyActiveZombie) {
            for (GargantuarZombie g : gargantuars) {
                if (!g.isDead && !g.isDying && !g.isStopped) { anyActiveZombie = true; break; }
            }
        }
        if (!anyActiveZombie) {
            for (ImpZombie imp : imps) {
                if (!imp.isDead && !imp.isDying && !imp.isStopped) { anyActiveZombie = true; break; }
            }
        }
        if (!anyActiveZombie) {
            for (SunProductionZombie sz : sunZombies) {
                if (!sz.isDead && !sz.isDying && !sz.isStopped) { anyActiveZombie = true; break; }
            }
        }
        if (!anyActiveZombie) {
            for (ZombieModernAllStar z : allStarZombies) {
                if (!z.isDead && !z.isDying && !z.isStopped) { anyActiveZombie = true; break; }
            }
        }
        if (!anyActiveZombie) {
            for (ZombieNewspaper z : newspaperZombies) {
                if (!z.isDead && !z.isDying && !z.isStopped) { anyActiveZombie = true; break; }
            }
        }
        if (!anyActiveZombie) {
            for (ZombiePiano z : pianoZombies) {
                if (!z.isDead && !z.isDying && !z.isStopped) { anyActiveZombie = true; break; }
            }
        }
        if (!anyActiveZombie) {
            for (ZombieEgyptBasic z : egyptZombies) {
                if (!z.isDead && !z.isDying && !z.isStopped) { anyActiveZombie = true; break; }
            }
        }
        if (!anyActiveZombie) {
            for (ZombieDarkArmor3 z : darkArmor3Zombies) {
                if (!z.isDead && !z.isDying && !z.isStopped) { anyActiveZombie = true; break; }
            }
        }

        if (!anyActiveZombie && sunCount <= 0) {
            isGameOver = true;
        }
    }

    private void handleInput() {
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            float x = Gdx.input.getX();
            float y = Gdx.input.getY();

            if (isVictory || isGameOver) {
                if (isVictory && stage == 3) {
                    stage = 1;
                    setupStage();
                } else if (isGameOver) {
                    stage = 1;
                    setupStage();
                }
                return;
            }

            Vector3 mousePos = new Vector3(x, y, 0);
            viewport.unproject(mousePos);
            float worldX = mousePos.x;
            float worldY = mousePos.y;

            for (ZombieCard card : zombieCards) {
                if (card.available && card.bounds.contains(worldX, worldY)) {
                    selectedCard = card;
                    isDragging = true;
                    return;
                }
            }

            if (isDragging && selectedCard != null) {
                int[] tile = TileUtils.getTileFromClickNoOffset(x, y, viewport);
                // فقط ستون‌های ۶، ۷ و ۸ (سه ستون سمت راست خط قرمز)
                if (tile != null && tile[0] >= 6 && tile[0] <= 8) {
                    int row = tile[1];
                    if (sunCount >= selectedCard.cost) {
                        sunCount -= selectedCard.cost;

                        switch (selectedCard.name) {
                            case "Zombie":
                                ZombieInstance z = new ZombieInstance(false, row, pamPlayer);
                                z.x = TileUtils.getTileCenterX(tile[0]);
                                z.y = TileUtils.getTileCenterY(row) - 45;
                                basicZombies.add(z);
                                break;
                            case "ConeZombie":
                                ZombieInstance z2 = new ZombieInstance(true, row, pamPlayer);
                                z2.x = TileUtils.getTileCenterX(tile[0]);
                                z2.y = TileUtils.getTileCenterY(row) - 45;
                                basicZombies.add(z2);
                                break;
                            case "BucketZombie":
                                BucketZombie z3 = new BucketZombie(row, pamPlayer);
                                z3.x = TileUtils.getTileCenterX(tile[0]);
                                z3.y = TileUtils.getTileCenterY(row) - 45;
                                basicZombies.add(z3);
                                break;
                            case "Gargantuar":
                                GargantuarZombie g = new GargantuarZombie(row, pamPlayer);
                                g.x = TileUtils.getTileCenterX(tile[0]);
                                g.y = TileUtils.getTileCenterY(row) - 48.5f;
                                gargantuars.add(g);
                                break;
                            case "Imp":
                                ImpZombie imp = new ImpZombie(row, pamPlayer);
                                imp.setPosition(TileUtils.getTileCenterX(tile[0]), TileUtils.getTileCenterY(row) - 45);
                                imps.add(imp);
                                break;
                            case "AllStar":
                                ZombieModernAllStar z4 = new ZombieModernAllStar(row, pamPlayer);
                                z4.setPosition(TileUtils.getTileCenterX(tile[0]), TileUtils.getTileCenterY(row) - 45);
                                allStarZombies.add(z4);
                                break;
                            case "Newspaper":
                                ZombieNewspaper z5 = new ZombieNewspaper(row, pamPlayer);
                                z5.setPosition(TileUtils.getTileCenterX(tile[0]), TileUtils.getTileCenterY(row) - 45);
                                newspaperZombies.add(z5);
                                break;
                            case "Piano":
                                ZombiePiano z6 = new ZombiePiano(row, pamPlayer);
                                z6.setPosition(TileUtils.getTileCenterX(tile[0]), TileUtils.getTileCenterY(row) - 68.5f);
                                pianoZombies.add(z6);
                                break;
                            case "EgyptBasic":
                                ZombieEgyptBasic z7 = new ZombieEgyptBasic(row, pamPlayer);
                                z7.setPosition(TileUtils.getTileCenterX(tile[0]), TileUtils.getTileCenterY(row) - 45);
                                egyptZombies.add(z7);
                                break;
                            case "DarkArmor3":
                                ZombieDarkArmor3 z8 = new ZombieDarkArmor3(row, pamPlayer);
                                z8.setPosition(TileUtils.getTileCenterX(tile[0]), TileUtils.getTileCenterY(row) - 45);
                                darkArmor3Zombies.add(z8);
                                break;
                        }

                        selectedCard.available = false;
                        selectedCard.rechargeTimer = selectedCard.rechargeTime;
                        selectedCard = null;
                        isDragging = false;
                    }
                } else {
                    isDragging = false;
                    selectedCard = null;
                }
            }
        }
    }

    public void resize(int width, int height) { viewport.update(width, height, true); }

    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
        if (nightBackground != null) nightBackground.dispose();
        if (sunIcon != null) sunIcon.dispose();
        if (brainTexture != null) brainTexture.dispose();
        if (selectTexture != null) selectTexture.dispose();
        if (zombieDarkCard != null) zombieDarkCard.dispose();
        if (zombieArmor1Card != null) zombieArmor1Card.dispose();
        if (zombieArmor2Card != null) zombieArmor2Card.dispose();
        if (zombieGargantuarCard != null) zombieGargantuarCard.dispose();
        if (zombieImpCard != null) zombieImpCard.dispose();
        if (zombieAllStarCard != null) zombieAllStarCard.dispose();
        if (zombieNewspaperCard != null) zombieNewspaperCard.dispose();
        if (zombiePianoCard != null) zombiePianoCard.dispose();
        if (zombieEgyptBasicCard != null) zombieEgyptBasicCard.dispose();
        if (zombieDarkArmor3Card != null) zombieDarkArmor3Card.dispose();
        if (textureBank != null) textureBank.dispose();
    }
}