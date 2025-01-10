package agh.ics.oop.model;

import agh.ics.oop.Vector2d;
import agh.ics.oop.World;

public class Animal implements WorldElement {

    private  MapDirection orientation;
    private Vector2d position;


    public Animal() {
        this(new Vector2d(2, 2));
    }

    public Animal(Vector2d position) {
        this.position = position;
        this.orientation = MapDirection.NORTH;
    }

    public MapDirection getOrientation() {
        return orientation;
    }

    public Vector2d getPosition() {
        return position;
    }

    @Override
    public String toString() {


        switch (orientation) {
            case NORTH:
                return "^";
            case EAST:
                return ">";
            case SOUTH:
                return "v";
            case WEST:
                return "<";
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
}




