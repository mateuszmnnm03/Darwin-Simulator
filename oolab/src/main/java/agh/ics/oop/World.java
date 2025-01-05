package agh.ics.oop;

import agh.ics.oop.model.*;

import java.util.ArrayList;
import java.util.List;


public class World {
    public static void main(String[] args) {
        int mapSize = 0;
        Vector2d[] startingPositions = {new Vector2d(1, 1), new Vector2d(2, 1)};
        List<Simulation> simulations = new ArrayList<>();

        for (int i = 0; i < 1; i++) {
            GrassField map = new GrassField(mapSize);
            ConsoleMapDisplay observer = new ConsoleMapDisplay();
            map.addObserver(observer);
            simulations.add(new Simulation(
                    List.of(startingPositions),
                    OptionsParser.parser(List.of(args)),
                    map
            ));
        }

        SimulationEngine engine=new SimulationEngine(simulations);
        engine.runAsyncInThreadPool();
        try {
            engine.awaitSimulationsEnd();
        }catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Koniec działania programu");


    }
    public static void run(List<MoveDirection> commands){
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
