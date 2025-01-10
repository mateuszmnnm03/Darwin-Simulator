package agh.ics.oop.model;

import agh.ics.oop.Vector2d;
import java.util.ArrayList;
import java.util.List;

public class UniformGrowth implements GrowthStrategy {
    @Override
    public List<Vector2d> getPreferredFields(RectangularMap map) {
        List<Vector2d> preferredFields = new ArrayList<>();
        Boundary bounds = map.getCurrentBounds();

        for (int y = bounds.lowerBound().y(); y <= bounds.upperBound().y(); y++) {
            for (int x = bounds.lowerBound().x(); x <= bounds.upperBound().x(); x++) {
                Vector2d position = new Vector2d(x, y);
                if (!map.isOccupied(position)) {
                    preferredFields.add(position);
                }
            }
        }
        return preferredFields;
    }
}