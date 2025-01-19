package agh.ics.oop.model;

import agh.ics.oop.Vector2d;

public class RichPlant extends AbstractPlant {
    private final int areaSize;

    public RichPlant(Vector2d position, int energyValue, int areaSize) {
        super(position, energyValue);
        this.areaSize = areaSize;
    }

    public int getAreaSize() {
        return areaSize;
    }

    public int getEnergyValue() {
        return energyValue;
    }



    @Override
    public String toString() {
        return "R";
    }
}