package agh.ics.oop.model;

import agh.ics.oop.Vector2d;
import agh.ics.oop.model.util.MapVisualizer;

import java.util.*;

public class AbstractWorldMap implements WorldMap,MoveValidator {
    private final List<MapChangeListener> observers = new ArrayList<>();
    protected final Map<Vector2d, WorldElement> animals =  new HashMap<>();
    protected MapVisualizer mapVisualizer;
    private final UUID uuid;

    public AbstractWorldMap() {
        this.uuid = UUID.randomUUID();
        this.mapVisualizer=new MapVisualizer(this);
    }

    public void addObserver(MapChangeListener observer) {
        observers.add(observer);
    }
    public void removeObserver(MapChangeListener observer) {
        observers.remove(observer);
    }

    public void mapChanged(String message){
        for (MapChangeListener observer : observers) {
            observer.mapChanged(this, message);
        }
    }

    @Override
    public void place(Animal animal) throws IncorrectPositionException {
        if (canMoveTo(animal.getPosition())) {
            animals.put(animal.getPosition(), animal);
            mapChanged("Zwierzę "+ animal +" zostało postawione na pozycji: "+animal.getPosition());
        }
        else {
            throw new IncorrectPositionException(animal.getPosition());
        }
    }

    @Override
    public void move(Animal animal, MoveDirection direction) {
        if (Objects.equals(objectAt(animal.getPosition()), animal)) {

            animals.remove(animal.getPosition());

            animal.move(direction, this);

            animals.put(animal.getPosition(), animal);

            mapChanged("Zwierzę "+ animal +" przesunęło się na pozycje: "+animal.getPosition());

        }
    }

    @Override
    public boolean isOccupied(Vector2d position) {
        return objectAt(position) != null;
    }

    @Override
    public WorldElement objectAt(Vector2d position) {
        return animals.get(position);
    }

    @Override
    public Map<Vector2d, WorldElement> getElements() {
        return animals;
    }

    @Override
    public boolean canMoveTo(Vector2d position) {
        return false;
    }
    @Override
    public Boundary getCurrentBounds() {
        return null;
    }

    @Override
    public UUID getId() {
        return uuid;
    }

    @Override
    public String toString() {
        Boundary boundary=getCurrentBounds();

        return mapVisualizer.draw(boundary.lowerBound(), boundary.upperBound());
    }
}
