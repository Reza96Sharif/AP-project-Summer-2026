package Ap.Sut.model.repository;

import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantFactory;

import java.util.*;

public class PlantRepository {

    private Map<String, Plant> plantData;

    public PlantRepository() {
        this.plantData = new HashMap<>();
        loadAllPlants();
    }

    private void loadAllPlants() {
        String[] plantNames = PlantFactory.getAllPlantNames();
        for (String name : plantNames) {
            Plant plant = PlantFactory.createPlant(name);
            if (plant != null) {
                plantData.put(name, plant);
            }
        }
    }

    public Plant getPlant(String name) {
        return plantData.get(name);
    }

    public List<Plant> getAllPlants() {
        return new ArrayList<>(plantData.values());
    }

    public List<String> getAllPlantNames() {
        return new ArrayList<>(plantData.keySet());
    }

    public boolean plantExists(String name) {
        return plantData.containsKey(name);
    }

    public int getPlantCount() {
        return plantData.size();
    }
}
