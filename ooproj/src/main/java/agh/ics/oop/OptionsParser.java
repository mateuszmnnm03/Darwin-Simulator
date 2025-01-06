package agh.ics.oop;

import agh.ics.oop.model.MoveDirection;

import java.util.ArrayList;
import java.util.List;

public class OptionsParser {
    public static List<MoveDirection> parser(List<String> directions){
        List<MoveDirection> validDirections = new ArrayList<>();
        MoveDirection result;
        for (String elem: directions){
           result=switch (elem){
               case "f" -> MoveDirection.FORWARD;
               case "b" -> MoveDirection.BACKWARD;
               case "r" -> MoveDirection.RIGHT;
               case "l" -> MoveDirection.LEFT;
               default -> throw new IllegalStateException(elem + " is not legal move specification") ;
           };
            if(result!=null) validDirections.add(result);
        }
        return validDirections;
    }
}
