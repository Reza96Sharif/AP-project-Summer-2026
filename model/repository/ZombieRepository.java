package Ap.Sut.model.repository;

  import Ap.Sut.model.zombies.Zombie;
  import Ap.Sut.model.zombies.ZombieFactory;

  import java.util.*;

public class ZombieRepository {

    private Map<String, Zombie> zombieData;

    public ZombieRepository() {
        this.zombieData = new HashMap<>();
        loadAllZombies();
    }

    private void loadAllZombies() {
        String[] zombieNames = ZombieFactory.getAllZombieNames();
        for (String name : zombieNames) {
            Zombie zombie = ZombieFactory.createZombie(name);
            if (zombie != null) {
                zombieData.put(name, zombie);
            }
        }
    }

    public Zombie getZombie(String name) {
        return zombieData.get(name);
    }

    public List<Zombie> getAllZombies() {
        return new ArrayList<>(zombieData.values());
    }

    public List<String> getAllZombieNames() {
        return new ArrayList<>(zombieData.keySet());
    }

    public boolean zombieExists(String name) {
        return zombieData.containsKey(name);
    }

    public int getZombieCount() {
        return zombieData.size();
    }
}
