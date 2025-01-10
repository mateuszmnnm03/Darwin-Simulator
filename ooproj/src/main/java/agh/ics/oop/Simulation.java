package agh.ics.oop;

import agh.ics.oop.model.*;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Simulation implements Runnable {
    private final List<MoveDirection> moves;
    private final List<Animal> animals = new ArrayList<>();
    private final WorldMap map;

    public Simulation(List<Vector2d> startingPositions, List<MoveDirection> moves, WorldMap map) {
        this.moves = moves;
        this.map = map;
        for (Vector2d position : startingPositions) {
            Animal animal = new Animal(position);
            try {
                map.place(animal);
                animals.add(animal);
            } catch (IncorrectPositionException e) {
                e.printStackTrace();
            }
        }
    }

    public void run() {
        int index = 0;

        for (MoveDirection move : moves) {
            try {

                map.move(animals.get(index), move);
                index = (index + 1) % animals.size();
                Thread.sleep(500);


            } catch (InterruptedException e) {
                System.err.println("Simulation interrupted: " + e.getMessage());
                Thread.currentThread().interrupt();
                break;
            } catch (IncorrectPositionException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public List<Animal> getAnimals() {
        return Collections.unmodifiableList(animals);
    }

    public List<MoveDirection> getMoves() {
        return moves;
    }
}
