package agh.ics.oop;
//do oceny
import agh.ics.oop.model.*;
import agh.ics.oop.presenter.SimulationPresenter;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Simulation implements Runnable {


    private final RectangularMap map;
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

    private SimulationPresenter presenter;

    public void setPresenter(SimulationPresenter presenter) {
        this.presenter = presenter;
    }

    private boolean isPaused = false;
    public void setPaused(boolean paused) {
        this.isPaused = paused;
    }


    public RectangularMap getMap() {
        return map;
    }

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

        //Wariant mutacji
        String mutationVariant = params.getOrDefault("mutationVariant", "predestined");
        switch (mutationVariant) {
            case "predestined" -> Animal.setMutationOption(MutationOption.PREDESTINED);
            case "random" -> Animal.setMutationOption(MutationOption.FULLY_RANDOM);
            case "switch" -> Animal.setMutationOption(MutationOption.GENES_SWITCH);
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
            if (!isPaused) {
                simulateDay();  // Jeśli nie jest pauza, wykonaj dzień
            } else {
                try {
                    Thread.sleep(500);  // Czekaj, gdy wstrzymane
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            currentDay++;  // Zwiększ licznik dni
            try {
                Thread.sleep(1500);  // Opóźnienie między dniami
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("Symulacja zakończona.");

        String stats = getStatistics();
        if (presenter != null) {
            presenter.showStatistics(stats);
        }
    }


    private void simulateDay() {
        map.removeDeadAnimals(currentDay);

        Map<Vector2d, List<Animal>> animals = map.getAnimals();
        List<Animal> allAnimals = new ArrayList<>();
        animals.values().forEach(allAnimals::addAll); // Skopiuj wszystkie zwierzęta do nowej listy
        for (Animal animal : allAnimals) {
            try {
                map.move(animal); // Ruch zwierzęcia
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

    public void displayStatistics() {
        System.out.println("Statystyki symulacji:");
        System.out.println("Liczba wszystkich zwierząt: " + map.countAnimals());
        System.out.println("Liczba wszystkich roślin: " + map.getNumberOfPlants());
        System.out.println("Liczba wolnych pól: " + map.getNumberOfFreeFields());
        System.out.println("Najpopularniejszy genotyp: " + map.getMostPopularGenotype());
        System.out.println(String.format("Średni poziom energii żyjących zwierząt: %.2f", map.getAverageEnergy()));
        System.out.println(String.format("Średnia długość życia martwych zwierząt: %.2f", map.getAverageLifespanForDeadAnimals()));
        System.out.println(String.format("Średnia liczba dzieci dla żyjących zwierząt: %.2f", map.getAverageNumberOfChildren()));
    }
    public String getStatistics() {
        StringBuilder stats = new StringBuilder();
        stats.append("Dzień: ").append(this.currentDay).append("\n");
        stats.append("Liczba wszystkich zwierząt: ").append(map.countAnimals()).append("\n");
        stats.append("Liczba wszystkich roślin: ").append(map.getNumberOfPlants()).append("\n");
        stats.append("Liczba wolnych pól: ").append(map.getNumberOfFreeFields()).append("\n");
        stats.append("Najpopularniejszy genotyp: ").append(map.getMostPopularGenotype()).append("\n");
        stats.append(String.format("Średni poziom energii żyjących zwierząt: %.2f", map.getAverageEnergy())).append("\n");
        stats.append(String.format("Średnia długość życia martwych zwierząt: %.2f", map.getAverageLifespanForDeadAnimals())).append("\n");
        stats.append(String.format("Średnia liczba dzieci dla żyjących zwierząt: %.2f", map.getAverageNumberOfChildren())).append("\n");

        return stats.toString();
    }

    public String getStatisticsCSV() {
        int day = currentDay; // przykładowa zmienna przechowująca numer dnia
        int animalsCount = map.countAnimals(); // metoda zwracająca liczbę zwierząt
        int plantsCount = map.getNumberOfPlants(); // metoda zwracająca liczbę roślin
        double avgAnimalEnergy = map.getAverageEnergy(); // średnia energia zwierząt
        double avgChildrenNum = map.getAverageNumberOfChildren();
        return String.format("%d\n%d\n%d\n%.2f\n%.2f", day, animalsCount, plantsCount, avgAnimalEnergy, avgChildrenNum);
    }

    public void getRandomAnimalStatistic() {
        // Pobieranie wszystkich zwierząt na mapie
        Map<Vector2d, List<Animal>> animalsMap = map.getAnimals();
        List<Animal> allAnimals = new ArrayList<>();
        animalsMap.values().forEach(allAnimals::addAll);

        // Sprawdzenie, czy są jakiekolwiek zwierzęta
        if (allAnimals.isEmpty()) {
            System.out.println("Na mapie nie ma żadnych zwierząt.");
            return;
        }

        // Losowanie zwierzęcia
        Random random = new Random();
        Animal randomAnimal = allAnimals.get(random.nextInt(allAnimals.size()));

        // Wyświetlenie statystyk wybranego zwierzęcia
        System.out.println("Statystyki losowego zwierzęcia:");
        randomAnimal.showStatistics();
    }

    public void getRandomDeadAnimalStatistics() {
        // Pobranie listy martwych zwierząt
        List<Animal> deadAnimals = map.getDeadAnimals();

        // Sprawdzenie, czy lista martwych zwierząt jest pusta
        if (deadAnimals.isEmpty()) {
            System.out.println("Nie znaleziono martwych zwierząt.");
            return;
        }

        // Wybór losowego martwego zwierzaka
        Random random = new Random();
        Animal selectedAnimal = deadAnimals.get(random.nextInt(deadAnimals.size()));
        selectedAnimal.showStatistics();
    }


    @Override
    public String toString() {
        return map.toString() + "\nLiczba zwierząt na mapie: " + map.countAnimals();
    }

}