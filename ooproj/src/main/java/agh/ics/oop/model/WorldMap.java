package agh.ics.oop.model;

import agh.ics.oop.Vector2d;

import java.util.Map;
import java.util.UUID;

public interface WorldMap {
    /**
     * Place a animal on the map.
     *
     * @param animal The animal to place on the map.
     */
    void place(Animal animal) throws IncorrectPositionException;

    /**
     * Moves an animal (if it is present on the map) according to specified direction.
     * If the move is not possible, this method has no effect.
     */
    void move(Animal animal, MoveDirection direction) throws IncorrectPositionException;

    /**
     * Return true if given position on the map is occupied. Should not be
     * confused with canMove since there might be empty positions where the animal
     * cannot move.
     *
     * @param position Position to check.
     * @return True if the position is occupied.
     */
    boolean isOccupied(Vector2d position);

    /**
     * Return an animal at a given position.
     *
     * @param position The position of the animal.
     * @return animal or null if the position is not occupied.
     */
    WorldElement objectsAt(Vector2d position);

    Map<Vector2d, WorldElement> getElements();

    boolean canMoveTo(Vector2d position);

    Boundary getCurrentBounds();

    UUID getId();
}
