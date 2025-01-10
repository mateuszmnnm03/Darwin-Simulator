package agh.ics.oop.model;

import agh.ics.oop.Vector2d;
import java.util.ArrayList;
import java.util.List;

public class EquatorialGrowth implements GrowthStrategy {
    @Override
    public List<Vector2d> getPreferredFields(RectangularMap map) {
        List<Vector2d> preferredFields = new ArrayList<>();
        Boundary bounds = map.getCurrentBounds();
        int width = bounds.upperBound().x() - bounds.lowerBound().x() + 1;
        int height = bounds.upperBound().y() - bounds.lowerBound().y() + 1;

        int equatorStart = bounds.lowerBound().y() + height / 3;
        int equatorEnd = bounds.lowerBound().y() + (2 * height) / 3;

        for (int y = equatorStart; y <= equatorEnd; y++) {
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