package agh.ics.oop;

import agh.ics.oop.model.*;

import java.util.ArrayList;
import java.util.List;

import static agh.ics.oop.model.Animal.reproduce;


public class World {
    public static void main(String[] args) throws IncorrectPositionException {
        // Konfiguracja symulacji
        List<String> configuration = List.of(
                "height=10",
                "width=10",
                "initialPlants=5",
                "plantEnergy=10",
                "dailyPlantGrowth=4",
                "growthVariant=equatorial",
                "initialAnimals=10",
                "animalEnergy=50",
                "readyToReproduceEnergy=30",
                "reproductionCost=15",
                "minMutations=1",
                "maxMutations=3",
                "mutationVariant=switch",
                "genomeLength=5",
                "behaviorVariant=predestined",
                "maxDays=100"
        );
        // Tworzenie symulacji
        Simulation simulation = new Simulation(configuration);
        Thread simulationThread = new Thread(simulation);
        System.out.println(simulation.toString());
        simulationThread.start();
        try {
            simulationThread.join(); // Czekaj na zakończenie wątku
        } catch (InterruptedException e) {
            System.err.println("Main thread interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
        System.out.println(simulation.toString());
        simulation.displayStatistics();
        simulation.getRandomAnimalStatistic();
        System.out.println();
        simulation.getRandomDeadAnimalStatistics();

        System.out.println("Symulacja zakończona w World.main.");
    }
    public static void un(List<MoveDirection> commands){
        String result;
        for (MoveDirection direction: commands){
            result=switch (direction){
                case FORWARD -> "Zwierzak idzie do przodu";
                case BACKWARD -> "Zwierzak idzie do tyłu";
                case RIGHT -> "Zwierzak skręca w prawo";
                case LEFT-> "Zwierzak skręca w lewo";
            };
            System.out.println(result);
        }

    }
}
