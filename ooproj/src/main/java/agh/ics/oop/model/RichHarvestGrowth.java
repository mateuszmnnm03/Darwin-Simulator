package agh.ics.oop.model;

import agh.ics.oop.Vector2d;
import java.util.ArrayList;
import java.util.List;

public class RichHarvestGrowth implements GrowthStrategy {
    @Override
    public List<Vector2d> getPreferredFields(RectangularMap map) {
        Boundary bounds = map.getCurrentBounds();
        int areaWidth = (bounds.upperBound().x() - bounds.lowerBound().x() + 1) / 5; // 20% szerokości
        int areaHeight = (bounds.upperBound().y() - bounds.lowerBound().y() + 1) / 5; // 20% wysokości

        Vector2d lowerCorner = new Vector2d(
                bounds.lowerBound().x() + (bounds.upperBound().x() - bounds.lowerBound().x()) / 2 - areaWidth / 2,
                bounds.lowerBound().y() + (bounds.upperBound().y() - bounds.lowerBound().y()) / 2 - areaHeight / 2
        );
        Vector2d upperCorner = new Vector2d(
                lowerCorner.x() + areaWidth - 1,
                lowerCorner.y() + areaHeight - 1
        );

        List<Vector2d> preferredFields = new ArrayList<>();
        for (int y = lowerCorner.y(); y <= upperCorner.y(); y++) {
            for (int x = lowerCorner.x(); x <= upperCorner.x(); x++) {
                Vector2d position = new Vector2d(x, y);
                if (!map.isOccupied(position)) {
                    preferredFields.add(position);
                }
            }
        }
        return preferredFields;
    }
}