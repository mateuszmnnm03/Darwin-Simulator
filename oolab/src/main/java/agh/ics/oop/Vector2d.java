package agh.ics.oop;

public record Vector2d(int x, int y) {
    @Override
    public String toString() {
        String position = "(%d,%d)";
        return String.format(position, x, y);
    }

    public boolean precedes(Vector2d other) {
        return (other.x() >= x && other.y() >= y);
    }

    public boolean follows(Vector2d other) {
        return (other.x() <= x && other.y() <= y);
    }

    public Vector2d add(Vector2d other) {
        Vector2d newVect = new Vector2d(other.x() + x, other.y() + y);
        return newVect;
    }

    public Vector2d subtract(Vector2d other) {
        Vector2d newVect = new Vector2d(x - other.x(), y - other.y());
        return newVect;
    }

    public Vector2d upperRight(Vector2d other) {
        int higherx;
        int highery;

        higherx = (x >= other.x()) ? x : other.x();
        highery = (y >= other.y()) ? y : other.y();

        Vector2d newVect = new Vector2d(higherx, highery);
        return newVect;
    }

    public Vector2d lowerLeft(Vector2d other) {
        int lowerx;
        int lowery;

        lowerx = (x <= other.x()) ? x : other.x();
        lowery = (y <= other.y()) ? y : other.y();

        Vector2d newVect = new Vector2d(lowerx, lowery);
        return newVect;
    }

    public Vector2d opposite() {
        Vector2d newVect = new Vector2d(-x, -y);
        return newVect;
    }


}
