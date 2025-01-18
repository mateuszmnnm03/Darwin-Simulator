package agh.ics.oop.presenter;

import agh.ics.oop.OptionsParser;
import agh.ics.oop.Simulation;
import agh.ics.oop.Vector2d;
import agh.ics.oop.model.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;

import java.util.ArrayList;
import java.util.List;

public class SimulationPresenter implements MapChangeListener {

    private int counter=1;
    private WorldMap worldMap;
    @FXML
    private TextField directionsInput;
    @FXML Label descriptionLabel;
    @FXML
    private GridPane mapGrid;

    private static final int CELL_WIDTH = 40;
    private static final int CELL_HEIGHT = 40;

    public void setWorldMap(WorldMap worldMap) {
        this.worldMap = worldMap;
    }

    public void drawMap() {
        if (worldMap == null) {
            descriptionLabel.setText("Map is not initialized yet.");
            return;
        }

        clearGrid();

        var bounds = worldMap.getCurrentBounds();
        var lowerLeft = bounds.lowerBound();
        var upperRight = bounds.upperBound();

        mapGrid.getColumnConstraints().add(new ColumnConstraints(CELL_WIDTH));
        for (int x = lowerLeft.x(); x <= upperRight.x(); x++) {
            mapGrid.getColumnConstraints().add(new ColumnConstraints(CELL_WIDTH));
        }

        mapGrid.getRowConstraints().add(new RowConstraints(CELL_HEIGHT));
        for (int y = lowerLeft.y(); y <= upperRight.y(); y++) {
            mapGrid.getRowConstraints().add(new RowConstraints(CELL_HEIGHT));
        }

        Label xyLabel = new Label("y/x");
        GridPane.setHalignment(xyLabel, HPos.CENTER);
        mapGrid.add(xyLabel, 0, 0);

        for (int x = lowerLeft.x(); x <= upperRight.x(); x++) {
            Label xLabel = new Label(Integer.toString(x));
            GridPane.setHalignment(xLabel, HPos.CENTER);
            mapGrid.add(xLabel, x - lowerLeft.x() + 1, 0);
        }

        for (int y = lowerLeft.y(); y <= upperRight.y(); y++) {
            Label yLabel = new Label(Integer.toString(y));
            GridPane.setHalignment(yLabel, HPos.CENTER);
            mapGrid.add(yLabel, 0, upperRight.y() - y + 1);
        }

        for (int x = lowerLeft.x(); x <= upperRight.x(); x++) {
            for (int y = lowerLeft.y(); y <= upperRight.y(); y++) {
                Vector2d position = new Vector2d(x, y);
                String content = worldMap.objectsAt(position) != null
                        ? worldMap.objectsAt(position).toString()
                        : "";

                Label label = new Label(content);
                GridPane.setHalignment(label, HPos.CENTER);
                mapGrid.add(label, x - lowerLeft.x() + 1, upperRight.y() - y + 1); // Wyśrodkowanie w siatce
            }
        }
    }


    @Override
    public void mapChanged(WorldMap worldMap, String message) {
        Platform.runLater(() -> {
            drawMap();
            descriptionLabel.setText(message);

        });
    }
    public void onSimulationStartClickedEqRan(){


        List<String> configuration = List.of(
                "height=10",
                "width=10",
                "initialPlants=5",
                "plantEnergy=10",
                "dailyPlantGrowth=4",
                "growthVariant=equatorial",
                "initialAnimals=10",
                "animalEnergy=50",
                "readyToReproduceEnergy=30",
                "reproductionCost=15",
                "minMutations=1",
                "maxMutations=3",
                "mutationVariant=random",
                "genomeLength=5",
                "behaviorVariant=predestined",
                "maxDays=100"
        );
        // Tworzenie symulacji
        Simulation simulation = new Simulation(configuration);

        RectangularMap recMap = simulation.getMap();
        setWorldMap(recMap);
        recMap.addObserver(this);
//        Simulation simulation = new Simulation(animals,direcions,worldMap);
        SimulationEngine engine = new SimulationEngine(List.of(simulation));
        engine.runAsync();
    }

    public void onSimulationStartClickedEqSw(){


        List<String> configuration = List.of(
                "height=10",
                "width=10",
                "initialPlants=5",
                "plantEnergy=10",
                "dailyPlantGrowth=4",
                "growthVariant=equatorial",
                "initialAnimals=10",
                "animalEnergy=50",
                "readyToReproduceEnergy=30",
                "reproductionCost=15",
                "minMutations=1",
                "maxMutations=3",
                "mutationVariant=switch",
                "genomeLength=5",
                "behaviorVariant=predestined",
                "maxDays=100"
        );
        // Tworzenie symulacji
        Simulation simulation = new Simulation(configuration);

        RectangularMap recMap = simulation.getMap();
        setWorldMap(recMap);
        recMap.addObserver(this);
//        Simulation simulation = new Simulation(animals,direcions,worldMap);
        SimulationEngine engine = new SimulationEngine(List.of(simulation));
        engine.runAsync();
    }

    public void onSimulationStartClickedRichRan(){


        List<String> configuration = List.of(
                "height=10",
                "width=10",
                "initialPlants=5",
                "plantEnergy=10",
                "dailyPlantGrowth=4",
                "growthVariant=rich",
                "initialAnimals=10",
                "animalEnergy=50",
                "readyToReproduceEnergy=30",
                "reproductionCost=15",
                "minMutations=1",
                "maxMutations=3",
                "mutationVariant=random",
                "genomeLength=5",
                "behaviorVariant=predestined",
                "maxDays=100"
        );
        // Tworzenie symulacji
        Simulation simulation = new Simulation(configuration);

        RectangularMap recMap = simulation.getMap();
        setWorldMap(recMap);
        recMap.addObserver(this);
//        Simulation simulation = new Simulation(animals,direcions,worldMap);
        SimulationEngine engine = new SimulationEngine(List.of(simulation));
        engine.runAsync();
    }

    public void onSimulationStartClickedRichSw(){


        List<String> configuration = List.of(
                "height=10",
                "width=10",
                "initialPlants=5",
                "plantEnergy=10",
                "dailyPlantGrowth=4",
                "growthVariant=rich",
                "initialAnimals=10",
                "animalEnergy=50",
                "readyToReproduceEnergy=30",
                "reproductionCost=15",
                "minMutations=1",
                "maxMutations=3",
                "mutationVariant=switch",
                "genomeLength=5",
                "behaviorVariant=predestined",
                "maxDays=100"
        );
        // Tworzenie symulacji
        Simulation simulation = new Simulation(configuration);

        RectangularMap recMap = simulation.getMap();
        setWorldMap(recMap);
        recMap.addObserver(this);
//        Simulation simulation = new Simulation(animals,direcions,worldMap);
        SimulationEngine engine = new SimulationEngine(List.of(simulation));
        engine.runAsync();
    }

    private void clearGrid() {
        mapGrid.getChildren().retainAll(mapGrid.getChildren().get(0));
        mapGrid.getColumnConstraints().clear();
        mapGrid.getRowConstraints().clear();
    }

}
