package agh.ics.oop;

import agh.ics.oop.model.*;

import java.util.ArrayList;
import java.util.List;


public class World {
    public static void main(String[] args) throws IncorrectPositionException {
        RectangularMap map = new RectangularMap(5, 5);
        Animal animal = new Animal(new Vector2d(5, 2));
        map.place(animal);
        map.move(animal,MoveDirection.RIGHT);
        map.move(animal,MoveDirection.RIGHT);
        System.out.println("Initial: " + animal.getPosition() + ", " + animal.getOrientation());

        // Test zapętlenia poziomego
        map.move(animal, MoveDirection.FORWARD); // Przejście na (0, 2)
        System.out.println("After horizontal wrapping: " + animal.getPosition());


        // Ruch na północ (blokada pionowa)
        animal = new Animal(new Vector2d(2, 0));
        map.place(animal);
        map.move(animal, MoveDirection.BACKWARD); // Próba wyjścia poza mapę
        System.out.println("After vertical block: " + animal.getPosition() + ", " + animal.getOrientation());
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
