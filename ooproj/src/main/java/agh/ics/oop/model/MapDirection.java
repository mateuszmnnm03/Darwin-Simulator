package agh.ics.oop.model;

import agh.ics.oop.Vector2d;

import java.util.Random;

public enum MapDirection {
    SOUTH,SOUTHEAST,SOUTHWEST,
    WEST,
    NORTH,NORTHEAST,NORTHWEST,
    EAST;

    @Override
    public String toString() {
        return switch (this){
            case EAST -> "Wschód";
            case SOUTHEAST -> "PołudniowyWschód";
            case SOUTHWEST -> "PołudniowyZachód";
            case WEST -> "Zachód";
            case NORTH -> "Północ";
            case SOUTH -> "Południe";
            case NORTHEAST -> "PółnocnyWschód";
            case NORTHWEST -> "PółnocnyZachód";
        };
    }
    public MapDirection next(){
        return switch (this){
            case SOUTH -> SOUTHWEST;
            case NORTH -> NORTHEAST;
            case SOUTHEAST -> SOUTH;
            case SOUTHWEST -> WEST;
            case WEST -> NORTHWEST;
            case NORTHEAST -> EAST;
            case NORTHWEST -> NORTH;
            case EAST -> SOUTHEAST;
        };
    }
    public MapDirection previous(){
        return switch (this){
            case SOUTH -> SOUTHEAST;
            case SOUTHEAST -> EAST;
            case SOUTHWEST -> SOUTH;
            case WEST -> SOUTHWEST;
            case NORTH -> NORTHWEST;
            case NORTHEAST -> WEST;
            case NORTHWEST -> NORTH;
            case EAST -> NORTHEAST;
        };
    }
    public Vector2d toUnitVector(){
        return switch (this){
            case SOUTH -> new Vector2d(0,-1);
            case SOUTHEAST -> new Vector2d(1,-1);
            case SOUTHWEST -> new Vector2d(-1,-1);
            case WEST -> new Vector2d(-1,0);
            case NORTH -> new Vector2d(0,1);
            case NORTHEAST -> new Vector2d(1,1);
            case NORTHWEST -> new Vector2d(-1,1);
            case EAST -> new Vector2d(1,0);
        };
    }
    public MapDirection opposite(){
        return switch (this){
            case SOUTH -> NORTH;
            case NORTH -> SOUTH;
            case EAST -> WEST;
            case SOUTHEAST -> NORTHWEST;
            case SOUTHWEST -> NORTHEAST;
            case WEST ->EAST;
            case NORTHEAST -> SOUTHWEST;
            case NORTHWEST -> SOUTHEAST;
        };
    }

    public static MapDirection random() {
        Random random = new Random();
        return values()[random.nextInt(values().length)];
    }

}

