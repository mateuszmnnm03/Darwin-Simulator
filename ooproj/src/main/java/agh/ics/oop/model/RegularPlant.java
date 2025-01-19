package agh.ics.oop.model;

import agh.ics.oop.Vector2d;

public class RegularPlant extends AbstractPlant {
    public RegularPlant(Vector2d position, int energyValue) {
        super(position, energyValue);
    }

    @Override
    public String toString() {
        return "*";
    }

    public int getEnergyValue() {
        return energyValue;
    }
}