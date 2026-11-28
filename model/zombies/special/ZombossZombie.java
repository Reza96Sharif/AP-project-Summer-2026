package Ap.Sut.model.zombies.special;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.game.RocketEffect;
import Ap.Sut.model.tiles.Tile;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.ZombieFactory;
import com.badlogic.gdx.graphics.Texture;

import java.util.List;
import java.util.Random;

import static Ap.Sut.view.game.GamePlayView.*;

public class ZombossZombie extends Zombie {

    public enum State {
        INTRO, IDLE, WALK_UP, WALK_DOWN,
        STOMP_WALK_FORWARD, STOMP_ATTACK, STOMP_WALK_BACK,
        STUN_LOOP, STUN_END, ROCKET_LAUNCH, SPAWN,
        SPAWN_PORTAL_START, SPAWN_PORTAL_LOOP, SPAWN_PORTAL_END,
        DIE, DIE_IDLE, DIE_TALK, DIE_EXIT, PRE_INTRO, DONE
    }

    private State currentState = State.INTRO;
    private float stateTime = 0f;
    private static final float INTRO_DURATION = 2.0f;
    private static final float STUN_DURATION = 4.0f;
    private static final float ROCKET_DURATION = 2.0f;
    private static final float PORTAL_START_DURATION = 0.5f;
    private static final float PORTAL_LOOP_DURATION = 1.0f;
    private static final float PORTAL_END_DURATION = 0.5f;

    // حرکت stomp
    private int stompStartCol;
    private int nextStompColumn;
    private boolean stompAttackDone;
    private static final float STOMP_MOVE_SPEED = 1.5f;
    private static final float STOMP_ATTACK_DURATION = 0.3f;

    // تولید زامبی‌ها
    private int spawnImpRow;
    private int spawnImpCol;
    private String pendingSpawnType; // "ImpDragon" یا "Explorer"
    private int impDragonSpawnCount = 0;
    private static final int MAX_IMP_DRAGON_SPAWNS = 3;
    private int bonusSpawnCount = 0;
    private static final int MAX_BONUS_SPAWNS = 3;

    // جان
    private int currentSegment = 3;
    private float segmentMaxHealth;
    private float segmentHealth;
    private boolean isStunned = false;

    // دو سطر
    private int topRow;
    private int bottomRow;
    private int currentBaseRow = 2;
    private static final int ROWS = 5;
    private static final int COLS = 9;

    // توانایی‌ها
    private Random random = new Random();
    private Game gameRef;
    private int actionCooldown = 0;
    private static final int ACTION_INTERVAL = 40;

    private boolean deathFinished = false;

    // موشک
    private Texture rocketTexture;

    public ZombossZombie() {
        super("Zomboss", 3000, 0f, 100, 1000);
        this.pamPath = "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_ZOMBOSS/ZOMBIE_EGYPT_ZOMBOSS.PAM";
        this.walkAnimName = "walk_down";
        this.eatAnimName = "idle";
        this.dieAnimName = "die";
        this.segmentMaxHealth = 300;
        this.segmentHealth = segmentMaxHealth;
        this.topRow = 2;
        this.bottomRow = 3;
        this.lane = 2;
        this.stompStartCol = COLS - 1;
        this.nextStompColumn = COLS - 1;
        this.stompAttackDone = false;
        this.pendingSpawnType = "";
    }

    public void setGameRef(Game game) { this.gameRef = game; }
    public boolean isStunned() { return isStunned; }

    // ست کردن تکسچر موشک
    public void setRocketTexture(Texture rocketTexture) {
        this.rocketTexture = rocketTexture;
    }

    @Override
    public void onSpawn() {
        System.out.println("🤖 Zomboss has appeared!");
        currentState = State.INTRO;
        stateTime = 0;
        deathFinished = false;
    }

    @Override
    public void onTick() {
        if (gameRef == null) return;

        stateTime += 0.1f;

        switch (currentState) {
            case INTRO:
                if (stateTime >= INTRO_DURATION) {
                    currentState = State.IDLE;
                    stateTime = 0;
                    actionCooldown = 0;
                }
                break;

            case IDLE:
                actionCooldown++;
                if (actionCooldown >= ACTION_INTERVAL) {
                    actionCooldown = 0;
                    performRandomAction();
                }
                break;

            case STOMP_WALK_FORWARD:
                if (positionX > nextStompColumn) {
                    positionX -= STOMP_MOVE_SPEED * 0.1f;
                    if (positionX < nextStompColumn) positionX = nextStompColumn;
                } else {
                    currentState = State.STOMP_ATTACK;
                    stateTime = 0;
                    stompAttackDone = false;
                }
                break;

            case STOMP_ATTACK:
                if (!stompAttackDone) {
                    stompAttackDone = true;
                    stompPlantsAtColumn(nextStompColumn);
                }
                if (stateTime >= STOMP_ATTACK_DURATION) {
                    nextStompColumn--;
                    if (nextStompColumn < 0) {
                        currentState = State.STOMP_WALK_BACK;
                        stateTime = 0;
                    } else {
                        currentState = State.STOMP_WALK_FORWARD;
                        stateTime = 0;
                    }
                }
                break;

            case STOMP_WALK_BACK:
                if (positionX < stompStartCol) {
                    positionX += STOMP_MOVE_SPEED * 0.1f;
                    if (positionX > stompStartCol) positionX = stompStartCol;
                } else {
                    currentState = State.IDLE;
                    stateTime = 0;
                    actionCooldown = 0;
                }
                break;

            case SPAWN_PORTAL_START:
                if (stateTime >= PORTAL_START_DURATION) {
                    currentState = State.SPAWN_PORTAL_LOOP;
                    stateTime = 0;
                }
                break;
            case SPAWN_PORTAL_LOOP:
                if (stateTime >= PORTAL_LOOP_DURATION) {
                    spawnPendingZombie();
                    currentState = State.SPAWN_PORTAL_END;
                    stateTime = 0;
                }
                break;
            case SPAWN_PORTAL_END:
                if (stateTime >= PORTAL_END_DURATION) {
                    currentState = State.IDLE;
                    stateTime = 0;
                    actionCooldown = 0;
                }
                break;

            case STUN_LOOP:
                if (stateTime >= STUN_DURATION) {
                    currentState = State.STUN_END;
                    stateTime = 0;
                }
                break;
            case STUN_END:
                currentState = State.IDLE;
                stateTime = 0;
                isStunned = false;
                break;

            case ROCKET_LAUNCH:
                if (stateTime >= ROCKET_DURATION) {
                    launchRocket();
                    currentState = State.IDLE;
                    stateTime = 0;
                }
                break;

            case DIE:
                if (stateTime >= 1.0f) {
                    currentState = State.DIE_IDLE;
                    stateTime = 0;
                }
                break;
            case DIE_IDLE:
                if (stateTime >= 2.0f) {
                    currentState = State.DIE_TALK;
                    stateTime = 0;
                }
                break;
            case DIE_TALK:
                if (stateTime >= 3.0f) {
                    currentState = State.DIE_EXIT;
                    stateTime = 0;
                }
                break;
            case DIE_EXIT:
                if (stateTime >= 2.0f) {
                    currentState = State.PRE_INTRO;
                    stateTime = 0;
                }
                break;
            case PRE_INTRO:
                this.isAlive = false;
                deathFinished = true;
                currentState = State.DONE;
                break;
            default:
                break;
        }
    }

    private void stompPlantsAtColumn(int col) {
        if (col < 0 || col >= COLS) return;
        System.out.println("💥 Stomp at column " + col);

        for (int r : new int[]{topRow, bottomRow}) {
            Tile tile = gameRef.getGrid()[r][col];
            if (tile != null && tile.getPlant() != null && tile.getPlant().isAlive()) {
                tile.getPlant().takeDamage(9999);
                gameRef.getGrid()[r][col].setPlant(null);
                System.out.println("💥 Stomped plant at (" + col + ", " + r + ")");
            }
        }

        for (Zombie z : gameRef.getActiveZombies()) {
            if (!z.isAlive()) continue;
            int lane = z.getLane();
            if (lane == topRow || lane == bottomRow) {
                int zombieCol = (int) Math.floor(z.getPositionX());
                if (zombieCol == col) {
                    z.takeDamage(9999);
                    System.out.println("💥 Zomboss stomped zombie " + z.getName() + " at column " + col);
                }
            }
        }
    }

    // ===== شروع پورتال برای ایمپ (فقط بعد از موشک) =====
    private void startPortalSpawnImp(int row, int col) {
        if (impDragonSpawnCount >= MAX_IMP_DRAGON_SPAWNS) {
            System.out.println("⛔ Max ImpDragon spawns reached!");
            return;
        }
        int spawnCol = (int) Math.floor(positionX) - 1;
        if (spawnCol < 1) spawnCol = 1;
        this.spawnImpRow = row;
        this.spawnImpCol = spawnCol;
        this.pendingSpawnType = "ImpDragon";
        this.currentState = State.SPAWN_PORTAL_START;
        this.stateTime = 0;
        System.out.println("🌀 Portal opens to spawn ImpDragon at (" + spawnCol + ", " + row + ")");
    }

    // ===== شروع پورتال برای اکسپلورر (از طریق اکشن‌ها) =====
    private void startPortalSpawnExplorer() {
        if (bonusSpawnCount >= MAX_BONUS_SPAWNS) {
            System.out.println("⛔ Max Explorer spawns reached!");
            return;
        }
        int lane = random.nextInt(ROWS);
        int col = (int) Math.floor(positionX) - 1;
        if (col < 1) col = 1;
        this.spawnImpRow = lane;
        this.spawnImpCol = col;
        this.pendingSpawnType = "Explorer";
        this.currentState = State.SPAWN_PORTAL_START;
        this.stateTime = 0;
        System.out.println("🌀 Portal opens to spawn Explorer at (" + col + ", " + lane + ")");
    }

    // ===== اجرای نهایی اسپاون (بعد از پورتال) =====
    private void spawnPendingZombie() {
        if (pendingSpawnType.equals("ImpDragon")) {
            ImpDragonZombie imp = new ImpDragonZombie();
            imp.setPosition(spawnImpCol, spawnImpRow);
            gameRef.addActiveZombie(imp);
            impDragonSpawnCount++;
            System.out.println("🐉 ImpDragon spawned! Count: " + impDragonSpawnCount);
        } else if (pendingSpawnType.equals("Explorer")) {
            ExplorerZombie explorer = new ExplorerZombie();
            explorer.setPosition(spawnImpCol, spawnImpRow);
            gameRef.addActiveZombie(explorer);
            bonusSpawnCount++;
            System.out.println("🧟 Explorer spawned! Count: " + bonusSpawnCount);
        }
        pendingSpawnType = "";
    }

    private void performRandomAction() {
        int action = random.nextInt(6);
        switch (action) {
            case 0:
                currentState = State.ROCKET_LAUNCH;
                stateTime = 0;
                break;
            case 1:
                stompStartCol = (int) Math.floor(positionX);
                nextStompColumn = stompStartCol;
                currentState = State.STOMP_WALK_FORWARD;
                stateTime = 0;
                stompAttackDone = false;
                break;
            case 2:
                if (bonusSpawnCount < MAX_BONUS_SPAWNS) {
                    startPortalSpawnExplorer();
                } else {
                    moveRows();
                }
                break;
            case 3:
                moveRows();
                break;
            case 4:
                if (bonusSpawnCount < MAX_BONUS_SPAWNS) {
                    startPortalSpawnExplorer();
                } else {
                    moveRows();
                }
                break;
            case 5:
                // بدون تولید (می‌تواند یک اکشن دیگر باشد)
                break;
        }
    }

    // متد جدید launchRocket
    private void launchRocket() {
        List<Plant> plants = gameRef.getPlants();
        if (plants.isEmpty()) return;
        Plant target = plants.get(random.nextInt(plants.size()));
        int targetRow = target.getY();
        int targetCol = target.getX();

        // موقعیت هدف در دنیا
        float targetWorldX = GRID_START_X + (targetCol * CELL_WIDTH) + CELL_WIDTH/2;
        float targetWorldY = GRID_START_Y + (targetRow * CELL_HEIGHT) + CELL_HEIGHT/2;

        // موقعیت شروع (بالای صفحه)
        float startWorldX = targetWorldX;
        float startWorldY = VIRTUAL_HEIGHT + 100f;

        // ساخت موشک
        RocketEffect rocket = new RocketEffect(startWorldX, startWorldY, targetWorldX, targetWorldY, rocketTexture);
        gameRef.addRocket(rocket);

        System.out.println("🚀 Rocket launched at (" + targetCol + ", " + targetRow + ")!");
    }

    private void moveRows() {
        int newBase = currentBaseRow + (random.nextBoolean() ? 1 : -1);
        newBase = Math.max(0, Math.min(ROWS - 2, newBase));
        if (newBase != currentBaseRow) {
            currentBaseRow = newBase;
            topRow = currentBaseRow;
            bottomRow = currentBaseRow + 1;
            System.out.println("🔄 Moved to rows " + topRow + " and " + bottomRow);
        }
    }

    @Override
    public void takeDamage(int damage) {
        if (currentState == State.DIE || currentState == State.DIE_IDLE ||
                currentState == State.DIE_TALK || currentState == State.DIE_EXIT ||
                currentState == State.PRE_INTRO || currentState == State.DONE) {
            return;
        }
        if (!isAlive()) return;
        segmentHealth -= damage;
        if (segmentHealth <= 0) {
            currentSegment--;
            if (currentSegment > 0) {
                isStunned = true;
                currentState = State.STUN_LOOP;
                stateTime = 0;
                segmentHealth = segmentMaxHealth;
                System.out.println("💫 Stunned! Segment remaining: " + currentSegment);
            } else {
                currentState = State.DIE;
                stateTime = 0;
                System.out.println("💀 Defeated!");
            }
        }
    }

    @Override
    public void onAttack() {}
    @Override
    public void onDeath() {}

    @Override
    public String getCurrentAnimation(boolean isEating) {
        switch (currentState) {
            case INTRO: return "intro";
            case IDLE: return "idle";
            case WALK_UP: return "walk_up";
            case WALK_DOWN: return "walk_down";
            case STOMP_WALK_FORWARD: return "walk_forward";
            case STOMP_ATTACK: return "stomp";
            case STOMP_WALK_BACK: return "walk_backwards";
            case STUN_LOOP: return "stun_loop";
            case STUN_END: return "stun_end";
            case ROCKET_LAUNCH: return "rocket_launch";
            case SPAWN_PORTAL_START: return "zombie_portal_start";
            case SPAWN_PORTAL_LOOP: return "zombie_portal_loop";
            case SPAWN_PORTAL_END: return "zombie_portal_end";
            case DIE: return "die";
            case DIE_IDLE: return "die_idle";
            case DIE_TALK: return "die_talk";
            case DIE_EXIT: return "die_exit";
            case PRE_INTRO: return "Pre_Intro";
            default: return "idle";
        }
    }

    @Override
    public boolean isDeathAnimationFinished() {
        return deathFinished;
    }

    public State getCurrentState() { return currentState; }
    public int getCurrentSegment() { return currentSegment; }
    public int getSegmentMaxHealth() { return (int) segmentMaxHealth; }
    public int getSegmentHealth() { return (int) segmentHealth; }
    public int getTopRow() { return topRow; }
    public int getBottomRow() { return bottomRow; }
}