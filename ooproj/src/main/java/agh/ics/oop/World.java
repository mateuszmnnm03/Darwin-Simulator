package agh.ics.oop;

import agh.ics.oop.model.*;

import java.util.ArrayList;
import java.util.List;

import static agh.ics.oop.model.Animal.reproduce;


public class World {
    public static void main(String[] args) throws IncorrectPositionException {
        RectangularMap map = new RectangularMap(5, 5);
        Animal animal = new Animal(new Vector2d(5, 2), List.of(2,4,6), 6);
        map.place(animal);
        map.move(animal,MoveDirection.RIGHT);
        map.move(animal,MoveDirection.RIGHT);
        System.out.println("Initial: " + animal.getPosition() + ", " + animal.getOrientation());

        // Test zapętlenia poziomego
        map.move(animal, MoveDirection.FORWARD); // Przejście na (0, 2)
        System.out.println("After horizontal wrapping: " + animal.getPosition());


        // Ruch na północ (blokada pionowa)
        animal = new Animal(new Vector2d(2, 0), List.of(1,3,2),8);
        map.place(animal);
        map.move(animal, MoveDirection.BACKWARD); // Próba wyjścia poza mapę
        System.out.println("After vertical block: " + animal.getPosition() + ", " + animal.getOrientation());

        // Test dailyMove
        RectangularMap map2 = new RectangularMap(10,10);
        Animal animal1 = new Animal(new Vector2d(2, 2), List.of(1,3,2),80);
        map2.place(animal1);
        System.out.println("Initial: " + animal1.getPosition() + ", " + animal1.getOrientation() + ", start gene: " + animal1.getActiveGeneIndex() + ", energy: " + animal1.getEnergy());
        animal1.dailyMove(map2);
        animal1.dailyMove(map2);
        System.out.println("After 2 moves (NE, SE): " + animal1.getPosition() + ", " + animal1.getOrientation() + ", energy: " + animal1.getEnergy());

        // Test reproduce
        Animal animal2 = new Animal(new Vector2d(2, 2), List.of(1,3,2,5,7,2,1),80);
        map2.place(animal2);
        Animal animal3 = new Animal(new Vector2d(2, 2), List.of(2,2,1,4,4,6,6),80);
        map2.place(animal3);
        Animal child = reproduce(animal2, animal3, map2);
        System.out.println("After reproduce: " + child.getPosition() + ", " + child.getOrientation() + ", genome: " + child.getGenome());
        child.dailyMove(map2);
        System.out.println("After child move: " + child.getPosition() + ", " + child.getOrientation());
    }
    public static void run(List<MoveDirection> commands){
        String result;
        for (MoveDirection direction: commands){
            result=switch (direction){
                case FORWARD -> "Zwierzak idzie do przodu";
                case BACKWARD -> "Zwierzak idzie do tyłu";
                case RIGHT -> "Zwierzak skręca w prawo";
                case LEFT-> "Zwierzak skręca w lewo";
            };
            System.out.println(result);
        }

    }
}
