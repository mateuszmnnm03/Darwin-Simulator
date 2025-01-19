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
        // Mapa: obiekt rośliny -> lista wszystkich współrzędnych, na których ta roślina występuje
        Map<AbstractPlant, List<Vector2d>> groupedPositions = new HashMap<>();

        // Grupujemy wszystkie pola w zależności od tego, jaka roślina je zajmuje
        for (Map.Entry<Vector2d, AbstractPlant> entry : plants.entrySet()) {
            Vector2d position = entry.getKey();
            AbstractPlant plant = entry.getValue();
            groupedPositions.computeIfAbsent(plant, k -> new ArrayList<>()).add(position);
        }

        // Zbierzemy do tej listy wszystkie pola, które należy usunąć (zjedzone rośliny)
        Set<Vector2d> positionsToRemove = new HashSet<>();

        // Dla każdej rośliny (klucz = obiekt rośliny, wartość = lista wszystkich jej pól)
        for (Map.Entry<AbstractPlant, List<Vector2d>> entry : groupedPositions.entrySet()) {
            AbstractPlant plant = entry.getKey();
            List<Vector2d> plantPositions = entry.getValue();

            if (plant instanceof RichPlant richPlant) {
                // Zbieramy wszystkie zwierzęta z całego obszaru (2x2) tej rośliny
                List<Animal> animalsInArea = new ArrayList<>();
                for (Vector2d pos : plantPositions) {
                    List<Animal> tileAnimals = animals.get(pos);
                    if (tileAnimals != null) {
                        animalsInArea.addAll(tileAnimals);
                    }
                }

                // Jeżeli w obszarze są jakieś zwierzęta, to wyłaniamy zwycięzcę wg reguł (energia→wiek→dzieci→losowo)
                if (!animalsInArea.isEmpty()) {
                    Animal winner = resolveConflict(animalsInArea);
                    if (winner != null) {
                        // Zwycięzca zjada RichPlant (i zyskuje jego energię)
                        winner.changeEnergy(richPlant.getEnergyValue());
                        winner.increasePlantsEaten();
                        mapChanged("Rich plant eaten around " + richPlant.getPosition());

                        // Usuwamy z mapy wszystkie pola należące do tej instancji RichPlant
                        positionsToRemove.addAll(plantPositions);
                    }
                }
            } else {
                // Obsługa zwykłej rośliny (np. RegularPlant):
                // Zwykle występuje na pojedynczym polu, ale iterujemy przez wszelkie w razie innych implementacji
                for (Vector2d pos : plantPositions) {
                    List<Animal> tileAnimals = animals.get(pos);
                    if (tileAnimals != null && !tileAnimals.isEmpty()) {
                        // Wybieramy zwycięzcę wg reguł (energia→wiek→dzieci→losowo)
                        Animal winner = resolveConflict(tileAnimals);
                        if (winner != null) {
                            winner.changeEnergy(plant.getEnergyValue());
                            winner.increasePlantsEaten();
                            mapChanged("Regular plant eaten at: " + pos);
                            positionsToRemove.add(pos);
                        }
                    }
                }
            }
        }

        // Na końcu usuwamy wszystkie rośliny, które zostały zjedzone
        for (Vector2d pos : positionsToRemove) {
            plants.remove(pos);
        }
    }

    public void reproduceAnimals(int readyToReproduceEnergy, int reproduceCost) throws IncorrectPositionException {
        List<Animal> newAnimals = new ArrayList<>();

        for (Map.Entry<Vector2d, List<Animal>> entry : animals.entrySet()) {
            Vector2d position = entry.getKey();
            List<Animal> animalList = entry.getValue();

            if (animalList.size() < 2) {
                // Za mało zwierząt do rozrodu
                continue;
            }

            // Tworzymy kopię listy, aby móc usunąć pierwszego wybranego rodzica:
            List<Animal> copy = new ArrayList<>(animalList);

            // 1. Wybieramy rodzica nr 1 (energia→wiek→dzieci→losowo)
            Animal parent1 = resolveConflict(copy);
            if (parent1 == null) continue;  // Brak kandydata

            // Usuwamy go z kopii, by nie konkurował ze sobą samym
            copy.remove(parent1);

            // 2. Wybieramy rodzica nr 2
            Animal parent2 = resolveConflict(copy);
            if (parent2 == null) continue;  // Brak drugiego kandydata

            // 3. Sprawdzamy, czy oboje mają wystarczającą energię do rozrodu
            if (parent1.getEnergy() >= readyToReproduceEnergy && parent2.getEnergy() >= readyToReproduceEnergy) {
                // Tworzymy dziecko (metoda reproduce w klasie Animal)
                Animal child = reproduce(parent1, parent2, this, reproduceCost);
                // Obniżamy energię rodziców
                parent1.changeEnergy(-reproduceCost);
                parent2.changeEnergy(-reproduceCost);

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

    private Animal resolveConflict(List<Animal> candidates) {
        if (candidates.isEmpty()) {
            return null;
        }
        // 1. Wybierz zwierzęta o maksymalnej energii
        int maxEnergy = candidates.stream().mapToInt(Animal::getEnergy).max().orElse(Integer.MIN_VALUE);
        List<Animal> filtered = new ArrayList<>();
        for (Animal a : candidates) {
            if (a.getEnergy() == maxEnergy) {
                filtered.add(a);
            }
        }
        if (filtered.size() == 1) {
            return filtered.get(0);
        }

        // 2. Wybierz z nich zwierzęta o największej liczbie dni życia
        int maxDays = filtered.stream().mapToInt(Animal::getDaysLived).max().orElse(Integer.MIN_VALUE);
        List<Animal> filteredByDays = new ArrayList<>();
        for (Animal a : filtered) {
            if (a.getDaysLived() == maxDays) {
                filteredByDays.add(a);
            }
        }
        if (filteredByDays.size() == 1) {
            return filteredByDays.get(0);
        }

        // 3. Wybierz z nich zwierzęta o największej liczbie dzieci
        int maxChildren = filteredByDays.stream().mapToInt(Animal::getNumberOfChildren).max().orElse(Integer.MIN_VALUE);
        List<Animal> filteredByChildren = new ArrayList<>();
        for (Animal a : filteredByDays) {
            if (a.getNumberOfChildren() == maxChildren) {
                filteredByChildren.add(a);
            }
        }
        if (filteredByChildren.size() == 1) {
            return filteredByChildren.get(0);
        }

        // 4. Jeśli wciąż jest remis, wybierz losowo
        Random random = new Random();
        return filteredByChildren.get(random.nextInt(filteredByChildren.size()));
    }

}