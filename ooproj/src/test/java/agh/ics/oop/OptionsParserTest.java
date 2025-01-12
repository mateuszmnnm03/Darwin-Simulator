package agh.ics.oop;

import agh.ics.oop.model.MoveDirection;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OptionsParserTest {

    @Test
    void givesRightArrayGoodDirections(){
        //given
        String[] directions={"f","r","l","b"};

        //when
        MoveDirection[] directions1=OptionsParser.parser(List.of(directions)).toArray(new MoveDirection[0]);
        MoveDirection[] direction2={MoveDirection.FORWARD,MoveDirection.RIGHT,MoveDirection.LEFT,MoveDirection.BACKWARD};

        //then
        assertArrayEquals(directions1,direction2);
    }

    @Test
    void givesRightArrayBadDirections(){
        //given
        String[] directions={"f","r","k","l","b"};

        //when
        MoveDirection[] directions1= OptionsParser.parser(List.of(directions)).toArray(new MoveDirection[0]);
        MoveDirection[] direction2={MoveDirection.FORWARD,MoveDirection.RIGHT,MoveDirection.LEFT,MoveDirection.BACKWARD};

        //then
        assertArrayEquals(directions1,direction2);
    }
}

