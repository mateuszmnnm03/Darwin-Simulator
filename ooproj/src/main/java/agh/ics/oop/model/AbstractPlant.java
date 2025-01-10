package agh.ics.oop.model;

import agh.ics.oop.Vector2d;

public abstract class AbstractPlant implements WorldElement {
    protected final Vector2d position;
    protected final int energyValue;

    public AbstractPlant(Vector2d position, int energyValue) {
        this.position = position;
        this.energyValue = energyValue;
    }

    public Vector2d getPosition() {
        return position;
    }

    public int getEnergyValue() {
        return energyValue;
    }

    @Override
    public String toString() {
        return "*";
    }
}