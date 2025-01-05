package agh.ics.oop.model;

import agh.ics.oop.Vector2d;

import java.util.*;

public class RandomPositionGenerator implements Iterable<Vector2d> {
    private final int maxWidth;
    private final int maxHeight;
    private final int grassCount;
    private final List<Vector2d> positions;

    public RandomPositionGenerator(int maxWidth, int maxHeight, int grassCount) {
        this.maxWidth = maxWidth;
        this.maxHeight = maxHeight;
        this.grassCount = grassCount;
        this.positions = generateRandomPositions();
    }

    private List<Vector2d> generateRandomPositions() {

        List<Vector2d> possiblePositions = new LinkedList<>();

        int totalPositions = maxWidth * maxHeight;

        for (int x = 0; x < maxWidth; x++) {
            for (int y = 0; y < maxHeight; y++) {
                possiblePositions.add(new Vector2d(x, y));
            }
        }

        Collections.shuffle(possiblePositions, new Random());

        return possiblePositions.subList(0, grassCount);
    }

    @Override
    public Iterator<Vector2d> iterator() {
        return positions.iterator();
    }
}
