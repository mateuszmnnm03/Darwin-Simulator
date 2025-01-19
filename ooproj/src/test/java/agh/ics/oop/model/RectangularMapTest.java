package agh.ics.oop.model;

import agh.ics.oop.Vector2d;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

public class RectangularMapTest {

    @Test
    public void testPlaceAnimal() throws IncorrectPositionException {
        // Tworzymy mapę 10x10
        RectangularMap map = new RectangularMap(10, 10);

        // Tworzymy zwierzę i umieszczamy je na mapie
        Animal animal = new Animal(new Vector2d(2, 2), List.of(0,1,2,3,4,5,6,7), 10);
        map.place(animal);

        // Sprawdzamy, czy faktycznie zostało dodane
        Assertions.assertEquals(1, map.countAnimals(), "Na mapie powinno być 1 zwierzę");
        Assertions.assertTrue(map.getAnimals().containsKey(new Vector2d(2, 2)),
                "Pozycja (2,2) powinna zawierać zwierzę");
        Assertions.assertTrue(map.getAnimals().get(new Vector2d(2,2)).contains(animal),
                "Lista zwierząt na (2,2) powinna zawierać naszego zwierzaka");
    }


    @Test
    public void testReproduceAnimals() throws IncorrectPositionException {
        // Mapa
        RectangularMap map = new RectangularMap(5, 5);

        // Dwa zwierzaki w jednej pozycji
        Animal parent1 = new Animal(new Vector2d(2, 2), List.of(0,1,2,3,4,5,6,7), 10);
        Animal parent2 = new Animal(new Vector2d(2, 2), List.of(0,1,2,3,4,5,6,7), 12);
        map.place(parent1);
        map.place(parent2);

        // Warunek energii do rozrodu to 8, koszt rozrodu to 4
        map.reproduceAnimals(8, 4);

        // Po rozrodzie powinno przybyć 1 dziecko
        // i zmienić się energia rodziców
        int totalAnimals = map.countAnimals();
        Assertions.assertEquals(3, totalAnimals,
                "Na mapie powinny być teraz 3 zwierzęta (rodzice + dziecko)");

        // Po rozrodzie każdy rodzic traci 4 energii
        Assertions.assertEquals(6, parent1.getEnergy(), "Pierwszy rodzic powinien mieć 6 energii");
        Assertions.assertEquals(8, parent2.getEnergy(), "Drugi rodzic powinien mieć 8 energii");
    }

    @Test
    public void testRemoveDeadAnimals() throws IncorrectPositionException {
        // Mapa
        RectangularMap map = new RectangularMap(5, 5);

        Animal animal1 = new Animal(new Vector2d(2, 2), List.of(0,1), 0); // Już martwe na starcie
        Animal animal2 = new Animal(new Vector2d(2, 2), List.of(0,1), 5);
        map.place(animal1);
        map.place(animal2);

        // Usuniemy martwe zwierzęta - day=1
        map.removeDeadAnimals(1);

        // Zwierzę o energii 0 powinno zniknąć
        Assertions.assertEquals(1, map.countAnimals(),
                "Powinno zostać tylko 1 żywe zwierzę");
        Assertions.assertEquals(1, map.getDeadAnimals().size(),
                "Powinna być zapisana 1 martwa sztuka w deadAnimals");
    }
}