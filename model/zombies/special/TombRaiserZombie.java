package Ap.Sut.model.zombies.special;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.tiles.Tile;
import Ap.Sut.model.tiles.GraveTile;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class TombRaiserZombie extends Zombie {

    private enum BoneState { NONE, THROWING_1, THROWING_2 }
    private BoneState boneState = BoneState.NONE;
    private float throwTimer = 0;
    private static final float THROW_INTERVAL = 10.0f; // از 3.0f به 10.0f تغییر کرد
    private static final float THROW_ANIM_DURATION = 0.8f;

    private int targetRow1, targetCol1;
    private int targetRow2, targetCol2;
    private boolean bone1Landed = false;
    private boolean bone2Landed = false;
    private float boneVisualTimer = 0;
    private static final float BONE_VISUAL_DURATION = 0.8f; // کمی بیشتر برای دیده شدن استخوان

    private Game gameRef;
    private Random random = new Random();

    public TombRaiserZombie() {
        super("TombRaiser", 380, 0.185, 100, 300);
        this.gameRef = null;
        this.pamPath = "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_TOMBRAISER/ZOMBIE_EGYPT_TOMBRAISER.PAM";
        this.walkAnimName = "walk";
        this.eatAnimName = "eat";
        this.dieAnimName = "die";
        addDeathAnimation("die");
        addDeathAnimation("particles");
    }

    public void setGameRef(Game game) {
        this.gameRef = game;
    }

    @Override
    public void onSpawn() {
        System.out.println("🪦 TombRaiser Zombie spawned!");
    }

    @Override
    public void onTick() {
        if (!isAlive() || gameRef == null) return;

        switch (boneState) {
            case NONE:
                throwTimer += 0.1f;
                if (throwTimer >= THROW_INTERVAL) {
                    throwTimer = 0;
                    startThrowing();
                }
                break;
            case THROWING_1:
                throwTimer += 0.1f;
                if (throwTimer >= THROW_ANIM_DURATION) {
                    throwTimer = 0;
                    bone1Landed = true;
                    boneVisualTimer = 0;
                    boneState = BoneState.THROWING_2;
                    chooseTarget(2); // هدف دوم
                }
                break;
            case THROWING_2:
                throwTimer += 0.1f;
                if (throwTimer >= THROW_ANIM_DURATION) {
                    throwTimer = 0;
                    bone2Landed = true;
                    boneVisualTimer = 0;
                    boneState = BoneState.NONE;
                }
                break;
        }

        // تولید قبر برای استخوان اول
        if (bone1Landed) {
            boneVisualTimer += 0.1f;
            if (boneVisualTimer >= BONE_VISUAL_DURATION) {
                gameRef.createGraveAt(targetRow1, targetCol1);
                bone1Landed = false;
                boneVisualTimer = 0;
            }
        }
        // تولید قبر برای استخوان دوم
        if (bone2Landed) {
            boneVisualTimer += 0.1f;
            if (boneVisualTimer >= BONE_VISUAL_DURATION) {
                gameRef.createGraveAt(targetRow2, targetCol2);
                bone2Landed = false;
                boneVisualTimer = 0;
            }
        }
    }

    private void startThrowing() {
        boneState = BoneState.THROWING_1;
        throwTimer = 0;
        chooseTarget(1); // هدف اول
        System.out.println("🦴 TombRaiser is throwing bones!");
    }

    private void chooseTarget(int boneIndex) {
        int row, col;
        int attempts = 0;
        do {
            row = random.nextInt(5);
            col = random.nextInt(9);
            attempts++;
        } while (attempts < 20 && !gameRef.isTileEmpty(row, col));

        if (boneIndex == 1) {
            targetRow1 = row;
            targetCol1 = col;
        } else {
            targetRow2 = row;
            targetCol2 = col;
        }
    }

    @Override
    public void onAttack() {
        // حمله معمولی
    }

    @Override
    public void onDeath() {
        System.out.println("💀 TombRaiser Zombie died!");
    }

    @Override
    public String getCurrentAnimation(boolean isEating) {
        if (!isAlive()) return dieAnimName;
        if (boneState != BoneState.NONE) return "power";
        if (isEating) return eatAnimName;
        return walkAnimName;
    }

    public boolean isThrowing() { return boneState != BoneState.NONE; }
    public boolean hasBoneLanded(int boneIndex) {
        if (boneIndex == 1) return bone1Landed;
        else return bone2Landed;
    }
    public int getBoneRow(int boneIndex) {
        return (boneIndex == 1) ? targetRow1 : targetRow2;
    }
    public int getBoneCol(int boneIndex) {
        return (boneIndex == 1) ? targetCol1 : targetCol2;
    }
}