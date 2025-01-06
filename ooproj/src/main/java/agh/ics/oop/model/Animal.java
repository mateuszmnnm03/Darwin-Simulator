package agh.ics.oop.model;

import agh.ics.oop.Vector2d;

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

    protected void move(MoveDirection direction, MoveValidator validator) {
        Vector2d newPosition = position;

        switch (direction) {
            case RIGHT:
                this.orientation = orientation.next();
                break;
            case LEFT:
                this.orientation = orientation.previous();
                break;
            case FORWARD:
                newPosition = position.add(orientation.toUnitVector());
                break;
            case BACKWARD:
                newPosition = position.add(orientation.toUnitVector().opposite());
                break;
        }


        if (validator.canMoveTo(newPosition)) {
            this.position = newPosition;
        }
    }
}

