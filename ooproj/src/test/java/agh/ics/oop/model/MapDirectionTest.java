package agh.ics.oop.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapDirectionTest {

    @Test
    void isNextMethodWorking(){
        //given
        MapDirection[] direcions={MapDirection.EAST,MapDirection.SOUTH,MapDirection.WEST};
        MapDirection currentdirection=MapDirection.NORTH;

        //then
        for (int i=0;i<3;i++){
            assertEquals(direcions[i],currentdirection.next());
            currentdirection=currentdirection.next();
        }
    }

    @Test
    void isPreviousMethodWorking(){
        //given
        MapDirection[] direcions={MapDirection.WEST,MapDirection.SOUTH,MapDirection.EAST};
        MapDirection currentdirection=MapDirection.NORTH;

        //then
        for (int i=0;i<3;i++){
            assertEquals(direcions[i],currentdirection.previous());
            currentdirection=currentdirection.previous();
        }
    }

}