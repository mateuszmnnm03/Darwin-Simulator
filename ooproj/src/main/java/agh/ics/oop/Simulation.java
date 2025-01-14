package agh.ics.oop;

import agh.ics.oop.model.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Simulation implements Runnable {
    private final RectangularMap map;
    private final List<Animal> animals = new ArrayList<>();
    private GrowthStrategy regularStrategy;
    private GrowthStrategy richStrategy;
    private int dailyPlantGrowth;
    private int genomeLength;
    private int initialAnimalEnergy;
    private int readyToReproduceEnergy;
    private int reproductionCost;
    private int plantEnergy;
    private int currentDay = 0;
    private final int maxDays; // Maksymalna liczba dni symulacji

    public Simulation(List<String> configuration) {
        // 1. Parsowanie konfiguracji do mapy
        Map<String, String> params = parseConfiguration(configuration);

        // 2. Przypisanie wartości z mapy
        int height = Integer.parseInt(params.getOrDefault("height", "20"));
        int width = Integer.parseInt(params.getOrDefault("width", "30"));
        int initialPlants = Integer.parseInt(params.getOrDefault("initialPlants", "50"));
        this.plantEnergy = Integer.parseInt(params.getOrDefault("plantEnergy", "10"));
        this.dailyPlantGrowth = Integer.parseInt(params.getOrDefault("dailyPlantGrowth", "5"));
        this.genomeLength = Integer.parseInt(params.getOrDefault("genomeLength", "5"));
        this.initialAnimalEnergy = Integer.parseInt(params.getOrDefault("animalEnergy", "100"));
        this.readyToReproduceEnergy = Integer.parseInt(params.getOrDefault("readyToReproduceEnergy", "50"));
        this.reproductionCost = Integer.parseInt(params.getOrDefault("reproductionCost", "20"));
        this.maxDays = Integer.parseInt(params.getOrDefault("maxDays", "10"));

        // Wariant wzrostu roślin
        String growthVariant = params.getOrDefault("growthVariant", "equatorial");
        switch (growthVariant) {
            case "equatorial" -> {
                this.regularStrategy = new EquatorialGrowth();
                this.richStrategy = null;
            }
            case "rich" -> {
                this.regularStrategy = new UniformGrowth();
                this.richStrategy = new RichHarvestGrowth();
            }
            default -> throw new IllegalArgumentException("Unknown growth variant: " + growthVariant);
        }

        // 3. Utworzenie mapy
        this.map = new RectangularMap(width, height);

        // 4. Hodowanie początkowych roślin
        map.growPlants(initialPlants, regularStrategy, richStrategy,plantEnergy);

        // 5. Rozmieszczanie początkowych zwierząt
        int initialAnimals = Integer.parseInt(params.getOrDefault("initialAnimals", "10"));
        for (int i = 0; i < initialAnimals; i++) {
            try {
                List<Integer> genome = generateRandomGenome(genomeLength);
                Animal animal = new Animal(map.getRandomPosition(), genome,initialAnimalEnergy);
                map.place(animal);
                animals.add(animal);
            } catch (IncorrectPositionException e) {
                e.printStackTrace();
            }
        }
    }

    private Map<String, String> parseConfiguration(List<String> configuration) {
        Map<String, String> params = new HashMap<>();
        for (String param : configuration) {
            String[] parts = param.split("=");
            if (parts.length == 2) {
                params.put(parts[0].trim(), parts[1].trim());
            }
        }
        return params;
    }

    private List<Integer> generateRandomGenome(int length) {
        List<Integer> genome = new ArrayList<>();
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            genome.add(random.nextInt(8)); // Liczby od 0 do 7
        }
        return genome;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted() && currentDay < maxDays) {
            simulateDay();
            currentDay++; // Zwiększ licznik dni
        }
        System.out.println("Symulacja zakończona.");
    }


    private void simulateDay() {
        map.removeDeadAnimals();
        for (Animal animal : animals) {
            try {
                map.move(animal);
            } catch (IncorrectPositionException e) {
                System.err.println("Animal movement failed: " + e.getMessage());
            }
        }
        map.feedAnimals();
        try {
            map.reproduceAnimals(readyToReproduceEnergy, reproductionCost);
        } catch (IncorrectPositionException e) {
            System.err.println("Animal reproduction failed: " + e.getMessage());
        }
        map.growPlants(dailyPlantGrowth, regularStrategy, richStrategy,plantEnergy);
    }

    @Override
    public String toString() {
        return map.toString() + "\nLiczba zwierząt na mapie: " + map.countAnimals();

    }

    public List<Animal> getAnimals() {
        return List.copyOf(animals);
    }
}