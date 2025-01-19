package agh.ics.oop.presenter;

import agh.ics.oop.Simulation;
import agh.ics.oop.Vector2d;
import agh.ics.oop.model.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.List;

public class SimulationPresenter implements MapChangeListener {


    public Button startSimulationButton;
    private int counter=1;
    private WorldMap worldMap;
    @FXML
    private TextField directionsInput;
    @FXML Label descriptionLabel;
    @FXML
    private GridPane mapGrid;
    private Simulation currentSimulation;
    private Thread simulationThread;

    @FXML
    private GridPane optionsGrid;

    @FXML
    private VBox statisticsBox;

    @FXML
    private Label statisticsLabel;

    @FXML
    private VBox parametersBox;  // Box na resztę parametrów
    @FXML
    private TextField heightField;
    @FXML
    private TextField widthField;
    @FXML
    private TextField initialPlantsField;
    @FXML
    private TextField plantEnergyField;
    @FXML
    private TextField dailyPlantGrowthField;
    @FXML
    private TextField initialAnimalsField;
    @FXML
    private TextField animalEnergyField;
    @FXML
    private TextField readyToReproduceEnergyField;
    @FXML
    private TextField reproductionCostField;
    @FXML
    private TextField minMutationsField;
    @FXML
    private TextField maxMutationsField;
    @FXML
    private TextField genomeLengthField;
    @FXML
    private TextField maxDaysField;

    private boolean isPaused = false;
    @FXML
    private Button pauseButton;


    private static int CELL_WIDTH = 40;
    private static int CELL_HEIGHT = 40;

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
                else if (obj instanceof RichPlant) {
                    ImageView richPlantImageView = new ImageView(new Image(getClass().getResourceAsStream("/images/richplant.png")));
                    richPlantImageView.setFitWidth(CELL_WIDTH); // Dopasowanie do rozmiaru komórki
                    richPlantImageView.setFitHeight(CELL_HEIGHT);
                    mapGrid.add(richPlantImageView, x + 1, y + 1);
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

    public void onPauseClicked() {
        isPaused = !isPaused;
        if (isPaused) {
            pauseSimulation();
            pauseButton.setText("Resume");  // Zmień tekst przycisku na "Resume"
        } else {
            resumeSimulation();
            pauseButton.setText("Pause");   // Zmień tekst przycisku na "Pause"
        }
    }

    private void pauseSimulation() {
        // Zatrzymanie symulacji (możesz zatrzymać wątek, jeśli jest używany)
        if (simulationThread != null && simulationThread.isAlive()) {
            simulationThread.interrupt();  // Przerwanie wątku
        }
        System.out.println("Symulacja została zatrzymana.");
    }

    private void resumeSimulation() {
        if (currentSimulation != null) {
            simulationThread = new Thread(currentSimulation);
            simulationThread.start();
            System.out.println("Symulacja została wznowiona.");
        }
    }

    @FXML
    public void onVariantSelected() {
        // Pokaż formularz z resztą parametrów
        parametersBox.setVisible(true);
        parametersBox.setManaged(true);
    }



    private String getTextOrDefault(TextField field, String defaultValue) {
        return field.getText().isEmpty() ? defaultValue : field.getText();
    }

    private List<String> createConfiguration(MutationOption mutationOption, GrowthVariant growthVariant) {
        return List.of(
                "height=" + getTextOrDefault(heightField, "10"),
                "width=" + getTextOrDefault(widthField, "10"),
                "initialPlants=" + getTextOrDefault(initialPlantsField, "5"),
                "plantEnergy=" + getTextOrDefault(plantEnergyField, "10"),
                "dailyPlantGrowth=" + getTextOrDefault(dailyPlantGrowthField, "4"),
                "growthVariant=" + growthVariant,
                "initialAnimals=" + getTextOrDefault(initialAnimalsField, "10"),
                "animalEnergy=" + getTextOrDefault(animalEnergyField, "50"),
                "readyToReproduceEnergy=" + getTextOrDefault(readyToReproduceEnergyField, "30"),
                "reproductionCost=" + getTextOrDefault(reproductionCostField, "15"),
                "minMutations=" + getTextOrDefault(minMutationsField, "1"),
                "maxMutations=" + getTextOrDefault(maxMutationsField, "3"),
                "mutationVariant=" + mutationOption,
                "genomeLength=" + getTextOrDefault(genomeLengthField, "5"),
                "maxDays=" + getTextOrDefault(maxDaysField, "12")
        );
    }

    public void onMutationAndGrowthSelected() {
        parametersBox.setVisible(false);  // Show parameters form
        parametersBox.setManaged(false);  // Make sure the form is managed by the layout
        startSimulationButton.setVisible(true);  // Show the Start Simulation button
        startSimulationButton.setManaged(true);
    }

    public void onSimulationStart() {
        optionsGrid.setVisible(false);
        mapGrid.setManaged(true);
        mapGrid.setVisible(true);

//        List<String> configuration = createConfiguration(MutationOption.valueOf(mutationVariant), GrowthVariant.valueOf(growthVariant));

//        currentSimulation = new Simulation(configuration);
//        RectangularMap recMap = currentSimulation.getMap();
//        setWorldMap(recMap);
//        recMap.addObserver(this);
//
//        SimulationEngine engine = new SimulationEngine(List.of(currentSimulation));
//        engine.runAsync();
    }

    public void onSimulationStartClickedEqRan(){

        optionsGrid.setVisible(false);
        mapGrid.setManaged(true);
        mapGrid.setVisible(true);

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
                "maxDays=12"
        );

        onVariantSelected();
        onMutationAndGrowthSelected();
        // Tworzenie symulacji
        currentSimulation = new Simulation(configuration);
        currentSimulation.setPresenter(this);


        RectangularMap recMap = currentSimulation.getMap();
        setWorldMap(recMap);
        recMap.addObserver(this);

        if (simulationThread == null || !simulationThread.isAlive()) {
            simulationThread = new Thread(currentSimulation);
            simulationThread.start();
        }
        SimulationEngine engine = new SimulationEngine(List.of(currentSimulation));
        engine.runAsync();

    }

    public void onSimulationStartClickedEqSw(){

        optionsGrid.setVisible(false);
        mapGrid.setManaged(true);
        mapGrid.setVisible(true);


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
                "maxDays=12"
        );
        // Tworzenie symulacji
        currentSimulation = new Simulation(configuration);

        RectangularMap recMap = currentSimulation.getMap();
        setWorldMap(recMap);
        recMap.addObserver(this);
//        Simulation simulation = new Simulation(animals,direcions,worldMap);
        SimulationEngine engine = new SimulationEngine(List.of(currentSimulation));
        engine.runAsync();
    }

    public void onSimulationStartClickedRichRan(){

        optionsGrid.setVisible(false);
        mapGrid.setManaged(true);
        mapGrid.setVisible(true);


        List<String> configuration = List.of(
                "height=20",
                "width=20",
                "initialPlants=5",
                "plantEnergy=10",
                "dailyPlantGrowth=7",
                "growthVariant=rich",
                "initialAnimals=10",
                "animalEnergy=50",
                "readyToReproduceEnergy=30",
                "reproductionCost=15",
                "minMutations=1",
                "maxMutations=3",
                "mutationVariant=random",
                "genomeLength=5",
                "maxDays=12"
        );


        // Tworzenie symulacji
        currentSimulation = new Simulation(configuration);

        RectangularMap recMap = currentSimulation.getMap();
        setWorldMap(recMap);
        recMap.addObserver(this);
        SimulationEngine engine = new SimulationEngine(List.of(currentSimulation));
        engine.runAsync();
    }

    public void onSimulationStartClickedRichSw(){

        optionsGrid.setVisible(false);
        mapGrid.setManaged(true);
        mapGrid.setVisible(true);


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
                "maxDays=12"
        );
        // Tworzenie symulacji
        currentSimulation = new Simulation(configuration);

        RectangularMap recMap = currentSimulation.getMap();
        setWorldMap(recMap);
        recMap.addObserver(this);
//        Simulation simulation = new Simulation(animals,direcions,worldMap);
        SimulationEngine engine = new SimulationEngine(List.of(currentSimulation));
        engine.runAsync();
    }

    public void onSimulationStartClickedEqPred(){

        optionsGrid.setVisible(false);
        mapGrid.setManaged(true);
        mapGrid.setVisible(true);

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
                "mutationVariant=predestined",
                "genomeLength=5",
                "maxDays=12"
        );
        // Tworzenie symulacji
        currentSimulation = new Simulation(configuration);

        RectangularMap recMap = currentSimulation.getMap();
        setWorldMap(recMap);
        recMap.addObserver(this);
//        Simulation simulation = new Simulation(animals,direcions,worldMap);
        SimulationEngine engine = new SimulationEngine(List.of(currentSimulation));
        engine.runAsync();
    }

    public void onSimulationStartClickedRichPred(){

        optionsGrid.setVisible(false);
        mapGrid.setManaged(true);
        mapGrid.setVisible(true);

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
                "mutationVariant=predestined",
                "genomeLength=5",
                "maxDays=12"
        );


        // Tworzenie symulacji
        currentSimulation = new Simulation(configuration);

        RectangularMap recMap = currentSimulation.getMap();
        setWorldMap(recMap);
        recMap.addObserver(this);
        SimulationEngine engine = new SimulationEngine(List.of(currentSimulation));
        engine.runAsync();
    }


    public void showStatistics(String stats) {
        Platform.runLater(() -> {
//            mapGrid.setVisible(false);
//            mapGrid.setManaged(false);
            statisticsBox.setVisible(true);
            statisticsBox.setManaged(true);
            statisticsLabel.setText(stats);
        });
    }



    private void clearGrid() {
        mapGrid.getChildren().retainAll(mapGrid.getChildren().get(0));
        mapGrid.getColumnConstraints().clear();
        mapGrid.getRowConstraints().clear();
    }

}
