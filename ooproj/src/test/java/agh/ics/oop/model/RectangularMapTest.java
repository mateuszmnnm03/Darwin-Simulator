package agh.ics.oop.model;

import agh.ics.oop.OptionsParser;
import agh.ics.oop.Vector2d;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RectangularMapTest {
    @Test
    void arePlaceAndObjectAtMethodsValid() throws IncorrectPositionException {
        //given
        List<Animal> animals = new ArrayList<>();
        animals.add(new Animal(new Vector2d(1,1)));
        animals.add(new Animal(new Vector2d(2,2)));

        //when
        RectangularMap rectangularMap = new RectangularMap(3,3);
        for (Animal animal : animals) {
            rectangularMap.place(animal);
        }
        //then
        assertTrue(rectangularMap.isOccupied(new Vector2d(2,2)));
        assertTrue(rectangularMap.isOccupied(new Vector2d(1,1)));
    }

    @Test
    void areAnimalsMovingCorrectly() throws IncorrectPositionException {
        //given
        Animal animal1 = new Animal(new Vector2d(1,1));

        String[] directions={"f","f","r","f","f"};

        //when
        RectangularMap rectangularMap = new RectangularMap(5,5);
        rectangularMap.place(animal1);
        for (MoveDirection direction : OptionsParser.parser(directions)) {
            rectangularMap.move(animal1, direction);
        }
        assertEquals(new Vector2d(3,3),animal1.getPosition());

    }

}