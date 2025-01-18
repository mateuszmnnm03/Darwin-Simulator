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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;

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

    private static final Image ANIMAL_IMAGE = new Image("file:src/main/resources/images/animal.png");
    private static final Image PLANT_IMAGE = new Image("file:src/main/resources/images/plant.png");

    private Image getAnimalImage() {
        return ANIMAL_IMAGE;
    }

    private Image getPlantImage() {
        return PLANT_IMAGE;
    }

    public void drawMap() {
        if (worldMap == null) {
            descriptionLabel.setText("Map is not initialized yet.");
            return;
        }

        clearGrid();
//        ImageView animalImageView = new ImageView(new Image(getClass().getResourceAsStream("/images/animal.png")));
//        animalImageView.setFitWidth(40); // Dopasowanie do rozmiaru komórki
//        animalImageView.setFitHeight(40);
//        mapGrid.add(animalImageView, 1, 1); // Dodajemy obrazek na siatkę w (1,1)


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
                WorldElement obj = worldMap.objectsAt(position);

                StackPane cell = new StackPane();
                cell.setPrefSize(CELL_WIDTH, CELL_HEIGHT);

                if (obj instanceof Animal) {
                    ImageView animalImageView = new ImageView(new Image(getClass().getResourceAsStream("/images/animal.png")));
                    animalImageView.setFitWidth(CELL_WIDTH); // Dopasowanie do rozmiaru komórki
                    animalImageView.setFitHeight(CELL_HEIGHT);
                    mapGrid.add(animalImageView, x + 1, y + 1); // Dodajemy obrazek na siatkę w (1,1)
                } else if (obj instanceof RegularPlant) {
                    ImageView plantImageView = new ImageView(new Image(getClass().getResourceAsStream("/images/plant.png")));
                    plantImageView.setFitWidth(CELL_WIDTH); // Dopasowanie do rozmiaru komórki
                    plantImageView.setFitHeight(CELL_HEIGHT);
                    mapGrid.add(plantImageView, x + 1, y + 1); // Dodajemy obrazek na siatkę w (1,1)
                }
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
                "maxDays=10"
        );
        // Tworzenie symulacji
        Simulation simulation = new Simulation(configuration);

        RectangularMap recMap = simulation.getMap();
        setWorldMap(recMap);
        recMap.addObserver(this);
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
                "maxDays=30"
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
                "maxDays=30"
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
                "maxDays=30"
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
