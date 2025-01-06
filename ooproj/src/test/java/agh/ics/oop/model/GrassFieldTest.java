package agh.ics.oop.model;

import agh.ics.oop.OptionsParser;
import agh.ics.oop.Vector2d;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GrassFieldTest {
    @Test
    void arePlaceAndObjectAtMethodsValid() throws IncorrectPositionException {
        //given
        List<Animal> animals = new ArrayList<>();
        animals.add(new Animal(new Vector2d(1,1)));
        animals.add(new Animal(new Vector2d(2,2)));

        //when
        GrassField grassField = new GrassField(4);
        for (Animal animal : animals) {
           grassField.place(animal);
        }
        //then
        assertTrue(grassField.isOccupied(new Vector2d(2,2)));
        assertTrue(grassField.isOccupied(new Vector2d(1,1)));
    }

    @Test
    void areAnimalsMovingCorrectly() throws IncorrectPositionException {
        //given
        Animal animal1 = new Animal(new Vector2d(1,1));

        String[] directions={"f","f","r","f","f"};

        //when
        GrassField grassField = new GrassField(4);
        grassField.place(animal1);
        for (MoveDirection direction : OptionsParser.parser(directions)) {
            grassField.move(animal1, direction);
        }
        assertEquals(new Vector2d(3,3),animal1.getPosition());

    }

}