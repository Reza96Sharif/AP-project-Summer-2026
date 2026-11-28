package Ap.Sut.model.minigames;


 import Ap.Sut.model.minigames.IZombie.IZombieGame;
 import Ap.Sut.model.minigames.MiniGame;
import Ap.Sut.model.minigames.Vasebreaker.VasebreakerGame;
import Ap.Sut.model.minigames.WallnutBowling.BowlingGame;

import java.util.HashMap;
import java.util.Map;

public class MiniGameManager {

    private Map<String, MiniGame> miniGames;

    public MiniGameManager() {
        this.miniGames = new HashMap<>();
        initializeMiniGames();
    }

    private void initializeMiniGames() {
        MiniGame vasebreaker = new VasebreakerGame();
        vasebreaker.unlock();
        miniGames.put("Vasebreaker", vasebreaker);

        MiniGame bowling = new BowlingGame();
        bowling.unlock();
        miniGames.put("Bowling", bowling);

        MiniGame izombie = new IZombieGame();
        izombie.unlock();
        miniGames.put("IZombie", izombie);
    }

    public MiniGame getMiniGame(String name) {
        return miniGames.get(name);
    }

    public void startMiniGame(String name) {
        MiniGame game = miniGames.get(name);
        if (game == null) {
            System.out.println("Mini-game not found!");
            return;
        }
        if (!game.isUnlocked()) {
            System.out.println("Mini-game is locked!");
            return;
        }
        game.start();
    }

    public void updateMiniGame(String name) {
        MiniGame game = miniGames.get(name);
        if (game != null) {
            game.update();
        }
    }

    public String getMiniGameStatus(String name) {
        MiniGame game = miniGames.get(name);
        if (game == null) {
            return "Mini-game not found!";
        }
        return game.getStatus();
    }

    public Map<String, MiniGame> getMiniGames() { return miniGames; }
}
