package agh.ics.oop.model;

import agh.ics.oop.Vector2d;
import agh.ics.oop.model.util.MapVisualizer;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class RectangularMap extends AbstractWorldMap{

    private final int width;
    private final int height;
    private static final Vector2d LOWER_LEFT=new Vector2d(0,0);

    public RectangularMap(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    @Override
    public boolean canMoveTo(Vector2d position) {
        if (position.precedes(new Vector2d(width, height)) && position.follows(LOWER_LEFT)){

            return !this.isOccupied(position);
        }
        return false;
    }

    @Override
    public Boundary getCurrentBounds() {
        return new Boundary(LOWER_LEFT,new Vector2d(width,height));
    }
}
