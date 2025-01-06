package agh.ics.oop.model;

public class ConsoleMapDisplay implements MapChangeListener{

    private int counter=1;

    @Override
    public void mapChanged(WorldMap worldMap, String message) {
        synchronized (System.out) {
            System.out.println();
            System.out.println(message);
            System.out.println("ID: " + worldMap.getId());
            System.out.println(worldMap.toString());
            System.out.println("Otrzymane aktualizacje do tej pory: %d".formatted(counter));
            counter++;
        }
    }

}
