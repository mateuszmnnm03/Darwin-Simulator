package agh.ics.oop.model;

import agh.ics.oop.Vector2d;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Animal implements WorldElement {

    // Energia wymagana do rozmnażania
    // Energia przekazywana dziecku
    private static MutationOption mutationOption = MutationOption.PREDESTINED;
    private static int minMutations = 1;
    private static int maxMutations = 3;
    private static int nextId = 0;

    private  MapDirection orientation;
    private Vector2d position;
    private int energy;
    private List<Integer> genome;
    private int activeGeneIndex;
    private int id;

    private int daysLived=0; // Licznik dni życia
    private int numberOfChildren; // Liczba bezpośrednich dzieci
    private int numberOfDescendants;
    private final List<Animal> parents = new ArrayList<>();
    private int plantsEaten=0;// Liczba wszystkich potomków
    private Integer deathDay = null; // Dzień, w którym zwierzę zmarło (null, jeśli żyje)

    public Animal() {
        this(new Vector2d(2, 2), List.of(1,2,3,4), 10);
    }

    public static void setMutationOption(MutationOption mutationOption) {
        Animal.mutationOption = mutationOption;
    }

    public Animal(Vector2d position, List<Integer> genome, int energy) {
        this.id = nextId++;
        this.position = position;
        this.orientation = MapDirection.random();
        this.genome = genome;
        this.activeGeneIndex = new Random().nextInt(genome.size());
        this.energy = energy;
    }

    public MapDirection getOrientation() {
        return orientation;
    }

    public Vector2d getPosition() {
        return position;
    }

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    public List<Integer> getGenome() {
        return genome;
    }

    public int getActiveGeneIndex() {
        return activeGeneIndex;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {


        switch (orientation) {
            case NORTH:
                return "N";
            case NORTHEAST:
                return "NE";
            case EAST:
                return "E";
            case SOUTHEAST:
                return "SE";
            case SOUTH:
                return "S";
            case SOUTHWEST:
                return "SW";
            case WEST:
                return "W";
            case NORTHWEST:
                return "NW";
            default:
                return "?";
        }
    }
  
    public boolean isAt(Vector2d position2){
        return position.equals(position2);
    }

    protected void move(MoveDirection direction, WorldMap map) {
        Vector2d newPosition = position;

        switch (direction) {
            case RIGHT:
                this.orientation = orientation.next();
                return; // Skręt nie zmienia pozycji
            case LEFT:
                this.orientation = orientation.previous();
                return; // Skręt nie zmienia pozycji
            case FORWARD:
                newPosition = position.add(orientation.toUnitVector());
                break;
            case BACKWARD:
                newPosition = position.add(orientation.toUnitVector().opposite());
                break;
        }

        Boundary bounds = map.getCurrentBounds();

        // Zapętlenie poziome
        if (newPosition.x() < bounds.lowerBound().x()) {
            newPosition = new Vector2d(bounds.upperBound().x(), newPosition.y());
        } else if (newPosition.x() > bounds.upperBound().x()) {
            newPosition = new Vector2d(bounds.lowerBound().x(), newPosition.y());
        }

        // Blokada pionowa
        if (newPosition.y() < bounds.lowerBound().y() || newPosition.y() > bounds.upperBound().y()) {
            this.orientation = orientation.opposite();
            newPosition=new Vector2d(newPosition.x(),position.y());// Obrót o 180°
        }

        // Aktualizacja pozycji
        this.position = newPosition;
    }


    public void changeEnergy(int value) {
        this.energy += value;
    }


    public void dailyMove(WorldMap map) {

        int gene = genome.get(activeGeneIndex);
        for (int i = 0; i < gene; i++) {
            this.orientation = this.orientation.next();
        }

        move(MoveDirection.FORWARD, map);

        activeGeneIndex = (activeGeneIndex + 1) % genome.size();

        changeEnergy(-1);
        this.daysLived++;
    }

    public void eatPlant(int energyBoost) {
        changeEnergy(energyBoost);
    }

    public static List<Integer> inheritGenes(Animal parent1, Animal parent2) {
        Random random = new Random();

        // Genotypy rodziców
        List<Integer> genes1 = parent1.getGenome();
        List<Integer> genes2 = parent2.getGenome();

        // Proporcja energii
        int totalEnergy = parent1.getEnergy() + parent2.getEnergy();
        int parent1GenesCount = (int) ((parent1.getEnergy() / (double) totalEnergy) * genes1.size());
        int parent2GenesCount = genes1.size() - parent1GenesCount;

        // Losowa strona
        boolean parent1DominatesLeft = random.nextBoolean();

        // Krzyżowanie genów
        List<Integer> childGenome = new ArrayList<>();
        if (parent1DominatesLeft) {
            childGenome.addAll(genes1.subList(0, parent1GenesCount));
            childGenome.addAll(genes2.subList(parent1GenesCount, genes2.size()));
        } else {
            childGenome.addAll(genes2.subList(0, parent2GenesCount));
            childGenome.addAll(genes1.subList(parent2GenesCount, genes1.size()));
        }

        return childGenome;
    }


    public static Animal reproduce(Animal parent1, Animal parent2, WorldMap map,int reproduceEnergyCost) {
        int childEnergy = 2 * reproduceEnergyCost;

        List<Integer> childGenome = inheritGenes(parent1, parent2);

        if (mutationOption == MutationOption.GENES_SWITCH) {
            Random random = new Random();
            int index1 = random.nextInt(childGenome.size());
            int index2;
            do {
                index2 = random.nextInt(childGenome.size());
            } while (index1 == index2);

            int temp = childGenome.get(index1);
            childGenome.set(index1, childGenome.get(index2));
            childGenome.set(index2, temp);
        }

        if (mutationOption == MutationOption.FULLY_RANDOM) {
            Random random = new Random();
            int numMutations = random.nextInt(maxMutations - minMutations + 1) + minMutations;

            for (int i = 0; i < numMutations; i++) {
                int index = random.nextInt(childGenome.size());
                int newValue = random.nextInt(8);
                childGenome.set(index, newValue);
            }
        }
        Animal child=new Animal(parent1.getPosition(), childGenome, childEnergy);

        // Ustawianie przodków
        child.parents.add(parent1);
        child.parents.add(parent2);

        // Aktualizacja statystyk rodziców
        parent1.incrementNumberOfChildren();
        parent2.incrementNumberOfChildren();

        // Aktualizacja potomków dla przodków
        updateDescendants(parent1, 1);
        updateDescendants(parent2, 1);

        return child;
    }
    // Rekurencyjna metoda aktualizująca liczbę potomków dla przodków
    private static void updateDescendants(Animal ancestor, int count) {
        ancestor.incrementNumberOfDescendants(count);
        for (Animal parent : ancestor.getParents()) {
            updateDescendants(parent, count);
        }
    }

    //Statystyki
    // Metoda wywoływana każdego dnia

    public int getDaysLived() {
        return daysLived;
    }

    public int getNumberOfChildren() {
        return numberOfChildren;
    }

    public void incrementNumberOfChildren() {
        this.numberOfChildren++;
    }

    public int getNumberOfDescendants() {
        return numberOfDescendants;
    }

    public void incrementNumberOfDescendants(int count) {
        this.numberOfDescendants += count;
    }

    public List<Animal> getParents() {
        return parents;
    }

    public int getPlantsEaten() {
        return plantsEaten;
    }

    public void increasePlantsEaten() {
        this.plantsEaten++;
    }
    public Integer getDeathDay() {
        return deathDay;
    }

    public void setDeathDay(int day) {
        this.deathDay = day;
    }

    public void showStatistics() {
        System.out.println("Statystyki zwierzęcia:");
        System.out.println("Genom: " + genome);
        System.out.println("Aktywna część genomu: " + activeGeneIndex);
        System.out.println("Energia: " + energy);
        System.out.println("Zjedzone rośliny: " + plantsEaten);
        System.out.println("Liczba dzieci: " + numberOfChildren);
        System.out.println("Liczba potomków: " + numberOfDescendants);
        if (deathDay == null) {
            System.out.println("Liczba dni życia: " + daysLived + " (zwierzę nadal żyje)");
        } else {
            System.out.println("Zwierzę zmarło dnia: " + deathDay);
        }
    }

    public String getStatisticsString() {
        StringBuilder stats = new StringBuilder();
        stats.append("Statystyki zwierzęcia:\n");
        stats.append("Genom: ").append(genome).append("\n");
        stats.append("Aktywna część genomu: ").append(activeGeneIndex).append("\n");
        stats.append("Energia: ").append(energy).append("\n");
        stats.append("Zjedzone rośliny: ").append(plantsEaten).append("\n");
        stats.append("Liczba dzieci: ").append(numberOfChildren).append("\n");
        stats.append("Liczba potomków: ").append(numberOfDescendants).append("\n");

        if (deathDay == null) {
            stats.append("Liczba dni życia: ").append(daysLived).append(" (zwierzę nadal żyje)\n");
        } else {
            stats.append("Zwierzę zmarło dnia: ").append(deathDay).append("\n");
        }

        return stats.toString();
    }
}




