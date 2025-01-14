package agh.ics.oop.model;

import agh.ics.oop.Vector2d;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class EquatorialGrowth implements GrowthStrategy {
    @Override
    public List<Vector2d> getPreferredFields(RectangularMap map) {
        List<Vector2d> preferredFields = new ArrayList<>();
        List<Vector2d> nonPreferredFields = new ArrayList<>();
        Boundary bounds = map.getCurrentBounds();
        int width = bounds.upperBound().x() - bounds.lowerBound().x() + 1;
        int height = bounds.upperBound().y() - bounds.lowerBound().y() + 1;

        int equatorStart = bounds.lowerBound().y() + height / 3;
        int equatorEnd = bounds.lowerBound().y() + (2 * height) / 3;

        for (int y = bounds.lowerBound().y(); y <= bounds.upperBound().y(); y++) {
            for (int x = bounds.lowerBound().x(); x <= bounds.upperBound().x(); x++) {
                Vector2d position = new Vector2d(x, y);
                if (!map.isOccupied(position)) {
                    if (y >= equatorStart && y <= equatorEnd) {
                        preferredFields.add(position); // Równik
                    } else {
                        nonPreferredFields.add(position); // Reszta
                    }
                }
            }
        }

        // Połącz listy z uwzględnieniem proporcji
        List<Vector2d> result = new ArrayList<>();
        Random random = new Random();

        for (int i = 0; i < preferredFields.size() * 4 / 5; i++) { // 80% równik
            if (!preferredFields.isEmpty()) {
                int index = random.nextInt(preferredFields.size());
                result.add(preferredFields.remove(index));
            }
        }

        for (int i = 0; i < nonPreferredFields.size() * 1 / 5; i++) { // 20% reszta
            if (!nonPreferredFields.isEmpty()) {
                int index = random.nextInt(nonPreferredFields.size());
                result.add(nonPreferredFields.remove(index));
            }
        }

        return result;
    }
}