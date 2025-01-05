package agh.ics.oop.model;

import agh.ics.oop.Vector2d;

public enum MapDirection {
    SOUTH,
    WEST,
    NORTH,
    EAST;

    @Override
    public String toString() {
        return switch (this){
            case EAST -> "Wschód";
            case WEST -> "Zachód";
            case NORTH -> "Północ";
            case SOUTH -> "Południe";
        };
    }
    public MapDirection next(){
        return switch (this){
            case SOUTH -> WEST;
            case NORTH -> EAST;
            case WEST -> NORTH;
            case EAST -> SOUTH;
        };
    }
    public MapDirection previous(){
        return switch (this){
            case SOUTH -> EAST;
            case WEST -> SOUTH;
            case NORTH -> WEST;
            case EAST -> NORTH;
        };
    }
    public Vector2d toUnitVector(){
        return switch (this){
            case SOUTH -> new Vector2d(0,-1);
            case WEST -> new Vector2d(-1,0);
            case NORTH -> new Vector2d(0,1);
            case EAST -> new Vector2d(1,0);
        };
    }
}

