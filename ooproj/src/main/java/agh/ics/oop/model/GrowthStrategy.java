package agh.ics.oop.model;

import agh.ics.oop.Vector2d;
import java.util.List;

public interface GrowthStrategy {
    List<Vector2d> getPreferredFields(RectangularMap map);
}