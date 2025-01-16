package agh.ics.oop.model;

import agh.ics.oop.Vector2d;
import agh.ics.oop.model.util.MapVisualizer;
import java.util.*;

import static agh.ics.oop.model.Animal.reproduce;

public class RectangularMap implements WorldMap {
    private final List<MapChangeListener> observers = new ArrayList<>();
    private final Map<Vector2d, List<Animal>> animals = new HashMap<>();
    private final List<Animal> deadAnimals = new ArrayList<>();
    private final Map<Vector2d, AbstractPlant> plants = new HashMap<>();
    private final int width;
    private final int height;
    private final UUID uuid = UUID.randomUUID();
    private final MapVisualizer mapVisualizer;


    public RectangularMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.mapVisualizer = new MapVisualizer(this);
    }

    public void addObserver(MapChangeListener observer) {
        observers.add(observer);
    }

    public void removeObserver(MapChangeListener observer) {
        observers.remove(observer);
    }

    private void mapChanged(String message) {
        for (MapChangeListener observer : observers) {
            observer.mapChanged(this, message);
        }
    }

    @Override
    public void place(Animal animal) throws IncorrectPositionException {
        Vector2d position = animal.getPosition();
        if (canMoveTo(position)) {
            animals.putIfAbsent(position, new ArrayList<>());
            animals.get(position).add(animal);
            mapChanged("Zwierzę " + animal + " zostało postawione na pozycji: " + position);
        } else {
            throw new IncorrectPositionException(position);
        }
    }


    public void move(Animal animal) throws IncorrectPositionException {
        Vector2d oldPosition = animal.getPosition();

        // Wywołanie ruchu zwierzęcia
        animal.dailyMove(this);

        Vector2d newPosition = animal.getPosition();

        // Aktualizacja pozycji na mapie
        List<Animal> oldPositionAnimals = animals.get(oldPosition);
        if (oldPositionAnimals != null) {
            oldPositionAnimals.remove(animal);
            if (oldPositionAnimals.isEmpty()) {
                animals.remove(oldPosition);
            }
        }

        animals.putIfAbsent(newPosition, new ArrayList<>());
        animals.get(newPosition).add(animal);
        mapChanged("Animal moved from " + oldPosition + " to " + newPosition);
    }

    public void growPlants(int dailyGrowth, GrowthStrategy regularStrategy, GrowthStrategy richStrategy,int energyValue) {
        // Zwykłe rośliny
        List<Vector2d> regularFields = regularStrategy.getPreferredFields(this);
        for (int i = 0; i < dailyGrowth && !regularFields.isEmpty(); i++) {
            int index = (int) (Math.random() * regularFields.size());
            Vector2d position = regularFields.remove(index);
            plants.put(position, new RegularPlant(position, energyValue)); // Energia 10
            mapChanged("Regular plant grown at: " + position);
        }

        // Dorodne plony (jeśli strategia nie jest nullem)
        if (richStrategy != null) {
            List<Vector2d> richFields = richStrategy.getPreferredFields(this);
            int richGrowth = Math.max(1, dailyGrowth / 5); // 20% liczby zwykłych roślin
            for (int i = 0; i < richGrowth && !richFields.isEmpty(); i++) {
                int index = (int) (Math.random() * richFields.size());
                Vector2d position = richFields.remove(index);

                int areaSize = 2; // Rozmiar 2x2
                List<Vector2d> areaPositions = getPlantArea(position, areaSize);
                boolean canPlace = areaPositions.stream().allMatch(p -> !isOccupied(p));

                if (canPlace) {
                    RichPlant richPlant = new RichPlant(position,2*energyValue, areaSize);
                    for (Vector2d p : areaPositions) {
                        plants.put(p, richPlant);
                    }
                    mapChanged("Rich plant grown at: " + position);
                }
            }
        }
    }

    // Metoda pomocnicza do uzyskania pozycji zajmowanych przez dorodny plon
    private List<Vector2d> getPlantArea(Vector2d position, int areaSize) {
        List<Vector2d> area = new ArrayList<>();
        for (int y = position.y(); y < position.y() + areaSize; y++) {
            for (int x = position.x(); x < position.x() + areaSize; x++) {
                area.add(new Vector2d(x, y));
            }
        }
        return area;
    }

    @Override
    public boolean isOccupied(Vector2d position) {
        return animals.containsKey(position) || plants.containsKey(position);
    }

    @Override
    public WorldElement objectsAt(Vector2d position) {
        List<Animal> animalList = animals.get(position);
        if (animalList != null && !animalList.isEmpty()) {
            return animalList.get(0);
        }
        return plants.get(position);
    }

    @Override
    public Map<Vector2d, WorldElement> getElements() {
        Map<Vector2d, WorldElement> elements = new HashMap<>();
        elements.putAll(plants);
        animals.forEach((position, animalList) -> {
            if (!animalList.isEmpty()) {
                elements.put(position, animalList.get(0));
            }
        });
        return elements;
    }

    @Override
    public boolean canMoveTo(Vector2d position) {
        Boundary bounds = getCurrentBounds();

        // Pozycja w poziomie może zapętlić się (zawsze dozwolona)
        if (position.x() < bounds.lowerBound().x() || position.x() > bounds.upperBound().x()) {
            return false; // Zapętlenie poziome
        }

        // Pozycja w pionie musi być w granicach mapy
        return position.y() >= bounds.lowerBound().y() && position.y() <= bounds.upperBound().y();
    }

    @Override
    public Boundary getCurrentBounds() {
        return new Boundary(new Vector2d(0, 0), new Vector2d(width , height ));
    }

    @Override
    public UUID getId() {
        return uuid;
    }

    @Override
    public String toString() {
        Boundary boundary = getCurrentBounds();
        return mapVisualizer.draw(boundary.lowerBound(), boundary.upperBound());
    }

    public void removeDeadAnimals(Integer deathDay) {
        List<Vector2d> positionsToRemove = new ArrayList<>();

        for (Map.Entry<Vector2d, List<Animal>> entry : animals.entrySet()) {
            List<Animal> animalList = entry.getValue();
            animalList.removeIf(animal -> {
                if (animal.getEnergy() <= 0) {
                    deadAnimals.add(animal);
                    animal.setDeathDay(deathDay);
                    mapChanged("Animal died at position: " + animal.getPosition());
                    return true; // Zwierzę zostaje usunięte
                }
                return false;
            });

            // Jeśli lista zwierząt na pozycji jest pusta, usuń wpis z mapy
            if (animalList.isEmpty()) {
                positionsToRemove.add(entry.getKey());
            }
        }

        for (Vector2d position : positionsToRemove) {
            animals.remove(position);
        }
    }

    public void feedAnimals() {
        List<Vector2d> plantsToRemove = new ArrayList<>();

        for (Map.Entry<Vector2d, AbstractPlant> entry : plants.entrySet()) {
            Vector2d position = entry.getKey();
            AbstractPlant plant = entry.getValue();

            // Jeśli na polu są zwierzęta
            if (animals.containsKey(position)) {
                List<Animal> animalList = animals.get(position);

                // Znajdź zwierzę z największą energią
                Animal strongestAnimal = animalList.stream()
                        .max(Comparator.comparingInt(Animal::getEnergy))
                        .orElse(null);

                if (strongestAnimal != null) {
                    // Zwierzę zjada roślinę
                    strongestAnimal.changeEnergy(plant.getEnergyValue());
                    strongestAnimal.increasePlantsEaten();
                    mapChanged("Plant eaten at position: " + position);
                    plantsToRemove.add(position); // Roślina zostaje usunięta
                }
            }
        }

        for (Vector2d position : plantsToRemove) {
            plants.remove(position);
        }
    }

    public void reproduceAnimals(int readyToReproduceEnergy,int reproduceCost) throws IncorrectPositionException {
        List<Animal> newAnimals = new ArrayList<>();

        for (Map.Entry<Vector2d, List<Animal>> entry : animals.entrySet()) {
            Vector2d position = entry.getKey();
            List<Animal> animalList = entry.getValue();

            // Tylko zwierzęta na danym polu
            if (animalList.size() < 2) continue;

            // Znajdź dwa najsilniejsze zwierzęta
            animalList.sort(Comparator.comparingInt(Animal::getEnergy).reversed());
            Animal parent1 = animalList.get(0);
            Animal parent2 = animalList.get(1);

            // Sprawdź, czy oboje rodzice mają wystarczającą energię
            if (parent1.getEnergy() >= readyToReproduceEnergy && parent2.getEnergy() >= readyToReproduceEnergy) {
                // Wywołaj metodę reproduce w klasie Animal
                Animal child = reproduce(parent1, parent2, this,reproduceCost);
                parent1.changeEnergy(-reproduceCost);
                parent2.changeEnergy(-reproduceCost);
                // Dodaj dziecko do listy nowych zwierząt
                if (child != null) {
                    newAnimals.add(child);
                    mapChanged("Animal born at position: " + position);

                }
            }
        }

        // Dodaj nowe zwierzęta do mapy
        for (Animal child : newAnimals) {
            place(child);
        }
    }
    public Vector2d getRandomPosition() {
        Random random = new Random();
        int attempts = 0; // Licznik prób znalezienia pozycji
        int maxAttempts = width * height; // Maksymalna liczba prób

        while (attempts < maxAttempts) {
            int x = random.nextInt(width); // Losowy x
            int y = random.nextInt(height); // Losowy y
            Vector2d position = new Vector2d(x, y);

            if (!isOccupied(position)) {
                return position; // Znaleziono niezajętą pozycję
            }

            attempts++;
        }

        throw new IllegalStateException("No free positions available on the map.");
    }
    public int countAnimals() {
        return animals.values().stream()
                .mapToInt(List::size)
                .sum();
    }
    public Map<Vector2d, List<Animal>> getAnimals() {
        return animals;
    }
    public int getNumberOfPlants(){
        return plants.size();
    }

    public int getNumberOfFreeFields() {
        int totalFields = width * height;

        // Zajęte pola to suma pól zajętych przez zwierzęta i rośliny (uwzględniając unikalne pozycje)
        Set<Vector2d> occupiedPositions = new HashSet<>();
        occupiedPositions.addAll(animals.keySet());
        occupiedPositions.addAll(plants.keySet());

        return totalFields - occupiedPositions.size();
    }

    public List<Integer> getMostPopularGenotype() {
        Map<List<Integer>, Integer> genotypeCounts = new HashMap<>();

        for (List<Animal> animalList : animals.values()) {
            for (Animal animal : animalList) {
                List<Integer> genome = animal.getGenome();
                genotypeCounts.put(genome, genotypeCounts.getOrDefault(genome, 0) + 1);
            }
        }

        int maxCount = genotypeCounts.values().stream().max(Integer::compare).orElse(0);
        return genotypeCounts.entrySet().stream()
                .filter(entry -> entry.getValue() == maxCount)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(List.of());
    }

    public double getAverageEnergy() {
        int totalEnergy = animals.values().stream()
                .flatMap(List::stream)
                .mapToInt(Animal::getEnergy)
                .sum();
        int totalAnimals = countAnimals();
        return totalAnimals > 0 ? (double) totalEnergy / totalAnimals : 0.0;
    }

    public double getAverageLifespanForDeadAnimals() {
        int totalDays = deadAnimals.stream().mapToInt(Animal::getDaysLived).sum();
        int totalDead = deadAnimals.size();
        return totalDead > 0 ? (double) totalDays / totalDead : 0.0;
    }

    public double getAverageNumberOfChildren() {
        int totalChildren = animals.values().stream()
                .flatMap(List::stream)
                .mapToInt(Animal::getNumberOfChildren)
                .sum();
        int totalAnimals = countAnimals();
        return totalAnimals > 0 ? (double) totalChildren / totalAnimals : 0.0;
    }

    public List<Animal> getDeadAnimals() {
        return new ArrayList<>(deadAnimals); // Zwraca kopię listy martwych zwierząt
    }

}