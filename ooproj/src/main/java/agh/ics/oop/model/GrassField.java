package agh.ics.oop.model;

import agh.ics.oop.Vector2d;


import java.util.HashMap;
import java.util.Map;



public class GrassField extends AbstractWorldMap{
    private final Map<Vector2d, WorldElement> grasses =  new HashMap<>();

    public GrassField(int numberOfGrass) {
        RandomPositionGenerator randomPositionGenerator=new RandomPositionGenerator((int) (Math.sqrt(numberOfGrass*10)), (int) (Math.sqrt(numberOfGrass*10)),numberOfGrass);
        for(Vector2d position:randomPositionGenerator){
            this.grasses.put(position, new Grass(position));
        }
    }

    @Override
    public WorldElement objectAt(Vector2d position) {
       if (animals.containsKey(position)){
           return animals.get(position);
        }
       else{
           return grasses.get(position);
        }
    }

    @Override
    public boolean canMoveTo(Vector2d position) {
        if (objectAt(position) != null) {
            if (objectAt(position) instanceof Animal){return false;}
            else {return true;}
        }
        else {return true;}
    }


    @Override
    public Map<Vector2d, WorldElement> getElements() {
        Map<Vector2d, WorldElement> allItems =  new HashMap<>();
        for(Vector2d position:animals.keySet()){
            allItems.put(position, animals.get(position));
        }
        for(Vector2d position:grasses.keySet()){
            if (!allItems.containsKey(position)){
                allItems.put(position, grasses.get(position));
            }
        }
        return allItems;
    }

    @Override
    public Boundary getCurrentBounds() {
        Vector2d upperRight=new Vector2d(Integer.MIN_VALUE, Integer.MIN_VALUE);
        Vector2d lowerLeft=new Vector2d(Integer.MAX_VALUE, Integer.MAX_VALUE);

        for(Vector2d position:animals.keySet()){
            upperRight = upperRight.upperRight(position);
            lowerLeft = lowerLeft.lowerLeft(position);
        }
        for(Vector2d position:grasses.keySet()){
            upperRight = upperRight.upperRight(position);
            lowerLeft = lowerLeft.lowerLeft(position);
        }
        return new Boundary(lowerLeft, upperRight);
    }
}
