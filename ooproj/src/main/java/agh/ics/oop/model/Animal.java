package agh.ics.oop.model;

import agh.ics.oop.Vector2d;
import agh.ics.oop.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Animal implements WorldElement {

    private  MapDirection orientation;
    private Vector2d position;
    private int energy;
    private List<Integer> genome;
    private int activeGeneIndex;
    private int maxEnergy;
    private int energyRequired; // energia wymagana do rozmnazania


    public Animal() {
        this(new Vector2d(2, 2));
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
        if (this.energy > maxEnergy) {
            this.energy = maxEnergy;
        }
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
        if (!parent1.canReproduce() || !parent2.canReproduce()) {
            return null;
        }

        int energyFromParent1 = parent1.getEnergy() / 4;
        int energyFromParent2 = parent2.getEnergy() / 4;

        parent1.changeEnergy(-energyFromParent1);
        parent2.changeEnergy(-energyFromParent2);

        int childEnergy = energyFromParent1 + energyFromParent2;

        List<Integer> childGenome = inheritGenes(parent1, parent2);

        return new Animal(parent1.getPosition(), childGenome, childEnergy);
    }

    public boolean canReproduce(){
        if (this.energy >= this.energyRequired){
            return true;
        }
        return false;
    }

}




