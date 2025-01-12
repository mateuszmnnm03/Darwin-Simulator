package agh.ics.oop.model;

import agh.ics.oop.Vector2d;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Animal implements WorldElement {


    private static int energyRequired = 50;        // Energia wymagana do rozmnażania
    private static int reproduceEnergyCost = 25;// Energia przekazywana dziecku
    private static MutationOption mutationOption = MutationOption.GENES_SWITCH;
    private static int minMutations = 1;
    private static int maxMutations = 3;

    private  MapDirection orientation;
    private Vector2d position;
    private int energy;
    private List<Integer> genome;
    private int activeGeneIndex;


    public Animal() {
        this(new Vector2d(2, 2), List.of(1,2,3,4), 10);
    }

    public Animal(Vector2d position, List<Integer> genome, int energy) {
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

    @Override
    public String toString() {


        switch (orientation) {
            case NORTH:
                return "^";
            case NORTHEAST:
                return "↗";
            case EAST:
                return ">";
            case SOUTHEAST:
                return "↘";
            case SOUTH:
                return "v";
            case SOUTHWEST:
                return "↙";
            case WEST:
                return "<";
            case NORTHWEST:
                return "↖";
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

    public void changeDirectionToOpposite() {
        this.orientation = this.orientation.opposite(); // 4 kroki w prawo

    }

    public void changeEnergy(int value) {
        this.energy += value;
    }

    public boolean isAlive() {
        return this.energy > 0;
    }

    public void dailyMove(WorldMap map) {
        if (!isAlive()){
            return;
        }

        int gene = genome.get(activeGeneIndex);
        for (int i = 0; i < gene; i++) {
            this.orientation = this.orientation.next();
        }

        move(MoveDirection.FORWARD, map);

        activeGeneIndex = (activeGeneIndex + 1) % genome.size();

        changeEnergy(-1);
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


    public static Animal reproduce(Animal parent1, Animal parent2, WorldMap map) {
        if (parent1.canReproduce() || parent2.canReproduce()) {
            return null;
        }

        parent1.changeEnergy(-reproduceEnergyCost);
        parent2.changeEnergy(-reproduceEnergyCost);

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

        return new Animal(parent1.getPosition(), childGenome, childEnergy);
    }

    public boolean canReproduce(){
        if (this.energy >= energyRequired){
            return false;
        }
        return true;
    }

}




