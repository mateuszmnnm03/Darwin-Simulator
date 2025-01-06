package agh.ics.oop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Vector2dTest {

    @Test
    void equalsObjectsCaseSameObjectsType(){
        //given
        Vector2d vector1=new Vector2d(1,1);
        Vector2d vector2=new Vector2d(1,1);

        //when
        boolean result = vector1.equals(vector2);

        //then
        assertTrue(result);
    }

    @Test
    void unequalsObjectsCaseSameObjectsType(){
        //given
        Vector2d vector1=new Vector2d(1,1);
        Vector2d vector2=new Vector2d(1,2);

        //when
        boolean result = vector1.equals(vector2);

        //then
        assertFalse(result);
    }

    @Test
    void unequalsObjectsCaseDifferentObjectTypes(){
        //given
        Vector2d vector1=new Vector2d(1,1);
        String napis="aaa";

        //when
        boolean result = vector1.equals(napis);

        //then
        assertFalse(result);
    }

    @Test
    void istoStringReturnsRightString(){
        //given
        Vector2d vector1=new Vector2d(1,1);

        //when
        String napis=vector1.toString();

        //then
        assertEquals("(1,1)",napis);
    }

    @Test
    void precedesMethodGreaterVectorAndEqualVector(){
        //given
        Vector2d vector1=new Vector2d(1,1);
        Vector2d vector2=new Vector2d(2,2);
        Vector2d vector3=new Vector2d(1,1);

        //when
        boolean resultGreater=vector1.precedes(vector2);
        boolean resultEqual=vector1.precedes(vector3);

        //then
        assertTrue(resultGreater);
        assertTrue(resultEqual);
    }

    @Test
    void precedesMethodLowerVector(){
        //given
        Vector2d vector1=new Vector2d(1,1);
        Vector2d vector2=new Vector2d(-22,-3);

        //when
        boolean resultLower=vector1.precedes(vector2);

        //then
        assertFalse(resultLower);
    }
    @Test
    void isfollowsMethodWorking(){
        //given
        Vector2d vector1=new Vector2d(1,1);
        Vector2d vector2=new Vector2d(2,2);
        Vector2d vector3=new Vector2d(-1,1);

        //when
        boolean resultGreater=vector1.follows(vector2);
        boolean resultLowerAndEqual=vector1.precedes(vector3);

        //then
        assertFalse(resultGreater);
        assertFalse(resultLowerAndEqual);
    }

    @Test
    void isupperRightMethodWorking(){
        //given
        Vector2d vector1=new Vector2d(3,1);
        Vector2d vector2=new Vector2d(-3,5);

        //when
        Vector2d vector3=vector1.upperRight(vector2);

        //then
        assertEquals(vector3.x(),3);
        assertEquals(vector3.y(),5);
    }

    @Test
    void islowerLeftMethodWorking(){
        //given
        Vector2d vector1=new Vector2d(3,1);
        Vector2d vector2=new Vector2d(-3,5);

        //when
        Vector2d vector3=vector1.lowerLeft(vector2);

        //then
        assertEquals(vector3.x(),-3);
        assertEquals(vector3.y(),1);
    }

    @Test
    void isaddMethodAddsTwoVectors(){
        //given
        Vector2d vector1=new Vector2d(3,1);
        Vector2d vector2=new Vector2d(-3,5);

        //when
        Vector2d vector3=vector1.add(vector2);

        //then
        assertEquals(vector3.x(),0);
        assertEquals(vector3.y(),6);
    }

    @Test
    void isSubstractMethodSubstractsTwoVectors(){
        //given
        Vector2d vector1=new Vector2d(3,1);
        Vector2d vector2=new Vector2d(-3,5);

        //when
        Vector2d vector3=vector1.subtract(vector2);

        //then
        assertEquals(vector3.x(),6);
        assertEquals(vector3.y(),-4);
    }
    @Test
    void isoppositeMethodGivesOppositeVector(){
        //given
        Vector2d vector1=new Vector2d(3,1);

        //when
        Vector2d vector3=vector1.opposite();

        //then
        assertEquals(vector3.x(),-3);
        assertEquals(vector3.y(),-1);
    }


}