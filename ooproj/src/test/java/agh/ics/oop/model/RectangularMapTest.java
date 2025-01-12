package agh.ics.oop.model;

import agh.ics.oop.OptionsParser;
import agh.ics.oop.Vector2d;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RectangularMapTest {
    private RectangularMap map;
    private Animal animal1;
    private Animal animal2;

    @BeforeEach
    void setUp() {
        map = new RectangularMap(10, 10); // 10x10 mapa
        animal1 = new Animal(new Vector2d(5, 6), List.of(1, 2, 3, 4), 20);
        animal2 = new Animal(new Vector2d(5, 5), List.of(4, 3, 2, 1), 15);
    }

    @Test
    void testPlaceAnimal() throws IncorrectPositionException {
        map.place(animal1);
        assertEquals(animal1, map.objectsAt(new Vector2d(2, 2)));
        assertTrue(map.isOccupied(new Vector2d(2, 2)));
    }


    @Test
    void testMoveAnimal() throws IncorrectPositionException {
        map.place(animal1);
        Vector2d oldPosition = animal1.getPosition();

        // Wykonaj ruch
        map.move(animal1);

        Vector2d newPosition = animal1.getPosition();

        // Sprawdź, że pozycja się zmieniła
        assertNotEquals(oldPosition, newPosition, "Zwierzę nie zmieniło pozycji po ruchu!");

        // Sprawdź, że nowa pozycja znajduje się w granicach mapy
        Boundary bounds = map.getCurrentBounds();
        assertTrue(
                newPosition.follows(bounds.lowerBound()) && newPosition.precedes(bounds.upperBound()),
                "Nowa pozycja zwierzęcia jest poza granicami mapy!"
        );
    }

    @Test
    void testRemoveDeadAnimals() throws IncorrectPositionException {
        animal1.setEnergy(0); // Zwierzę martwe
        map.place(animal1);
        map.removeDeadAnimals();
        assertFalse(map.isOccupied(new Vector2d(2, 2)));
    }

    @Test
    void testFeedAnimals() throws IncorrectPositionException {
        GrowthStrategy regularstrategy=new EquatorialGrowth();
        map.growPlants(10,regularstrategy,null); // Dodaj roślinę w (2,2)
        System.out.println(map.toString());
        map.place(animal1);
        map.feedAnimals();
        assertEquals(30, animal1.getEnergy()); // Energia zwierzęcia wzrosła o 10
        assertFalse(map.isOccupied(new Vector2d(2, 2))); // Roślina została zjedzona
    }

    @Test
    void testMapBounds() {
        Boundary bounds = map.getCurrentBounds();
        assertEquals(new Vector2d(0, 0), bounds.lowerBound());
        assertEquals(new Vector2d(10, 10), bounds.upperBound());
    }

    @Test
    void testReproduceAnimals() throws IncorrectPositionException {
        animal1.setEnergy(50);
        animal2.setEnergy(50);
        map.place(animal1);
        map.place(animal2);
        map.reproduceAnimals(30, 10);
        assertTrue(map.getElements().size() > 2); // Nowe zwierzę zostało dodane
    }

}