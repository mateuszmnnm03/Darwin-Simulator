package agh.ics.oop.presenter;

import agh.ics.oop.Simulation;
import agh.ics.oop.Vector2d;
import agh.ics.oop.model.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.control.Alert;


import java.util.List;
import java.util.Objects;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;


public class SimulationPresenter implements MapChangeListener {

    // --- FXML-injectowane elementy (z pliku .fxml) ---
    @FXML
    private GridPane optionsGrid;       // Wybór wariantu (Growth + Mutation)
    @FXML
    private VBox parametersBox;         // Formularz parametrów (Height, Width, itp.)
    @FXML
    private GridPane mapGrid;           // Siatka (mapa) do rysowania symulacji
    @FXML
    private Button pauseButton;         // Przycisk pauzy
    @FXML
    private VBox currStatisticsBox;
    @FXML
    private Label currStatisticsLabel;
    @FXML
    private VBox statisticsBox;         // Okno/statystyki
    @FXML
    private Label statisticsLabel;      // Etykieta wyświetlająca treść statystyk

    // Pola do wprowadzania parametrów symulacji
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

    public void initialize() {
        setupNumberValidation(heightField, 2, 100);  // Zakres 2-100
        setupNumberValidation(widthField, 2, 100);
        setupNumberValidation(initialPlantsField, 1, 500);
        setupNumberValidation(plantEnergyField, 1, 100);
        setupNumberValidation(dailyPlantGrowthField, 0, 50);
        setupNumberValidation(initialAnimalsField, 1, 100);
        setupNumberValidation(animalEnergyField, 1, 500);
        setupNumberValidation(readyToReproduceEnergyField, 1, 500);
        setupNumberValidation(reproductionCostField, 0, 500);
        setupNumberValidation(minMutationsField, 0, 10);
        setupNumberValidation(maxMutationsField, 0, 10);
        setupNumberValidation(genomeLengthField, 1, 50);
        setupNumberValidation(maxDaysField, 1, 1000);
    }

    private void setupNumberValidation(TextField textField, int minValue, int maxValue) {
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {  // Pozwala tylko cyfry
                textField.setText(oldValue);
            } else if (!newValue.isEmpty()) {
                int value = Integer.parseInt(newValue);
                if (value > maxValue) {
                    textField.setText(oldValue);  // Blokuje wartości poza zakresem
                }
            }
        });
    }

    @FXML
    private ScrollPane mapScrollPane;
    private Animal selectedAnimal = null;

    @FXML
    private Label animalStatisticsLabel;
    // Pola prywatne na wybrany wariant Growth/Mutation
    private String selectedGrowthVariant;
    private String selectedMutationVariant;

    // --- Pozostałe pola ---
    private WorldMap worldMap;
    private Simulation currentSimulation;
    private Thread simulationThread;
    private boolean isPaused = false;

    // Rozmiar kafelków w mapGrid
    private static final int CELL_WIDTH = 40;
    private static final int CELL_HEIGHT = 40;

    // Obrazy
    private static final Image ANIMAL_IMAGE = new Image(
            SimulationPresenter.class.getResource("/images/animal.png").toExternalForm()
    );
    private static final Image PLANT_IMAGE = new Image(
            SimulationPresenter.class.getResource("/images/plant.png").toExternalForm()
    );
    private static final Image RICHPLANT_IMAGE = new Image(
            SimulationPresenter.class.getResource("/images/richplant.png").toExternalForm()
    );
    private static final Image FOLLOWED_ANIMAL_IMAGE = new Image(
            SimulationPresenter.class.getResource("/images/animalfollowed.png").toExternalForm()
    );


    // -----------------------------------------------
    // 1. Zmiana widoczności sekcji w UI
    // -----------------------------------------------
    private void showOptionsGrid(boolean show) {
        optionsGrid.setVisible(show);
        optionsGrid.setManaged(show);
    }

    private void showParametersBox(boolean show) {
        parametersBox.setVisible(show);
        parametersBox.setManaged(show);
    }

    private void showMap(boolean show) {
        mapScrollPane.setVisible(show);
        mapScrollPane.setManaged(show);

        // plus przycisk pauzy
        pauseButton.setVisible(show);
        pauseButton.setManaged(show);
    }

    private void showStatisticsBox(boolean show) {
        statisticsBox.setVisible(show);
        statisticsBox.setManaged(show);
    }

    private void showCurrStatisticsBox(boolean show) {
        currStatisticsBox.setVisible(show);
        currStatisticsBox.setManaged(show);
    }

    // -----------------------------------------------
    // 2. Metody obsługujące wybór wariantu Growth/Mutation
    // -----------------------------------------------
    @FXML
    public void onVariantSelectedEqRan() {
        onVariantSelected("equatorial", "random");
    }

    @FXML
    public void onVariantSelectedEqSw() {
        onVariantSelected("equatorial", "switch");
    }

    @FXML
    public void onVariantSelectedEqPred() {
        onVariantSelected("equatorial", "predestined");
    }

    @FXML
    public void onVariantSelectedRichRan() {
        onVariantSelected("rich", "random");
    }

    @FXML
    public void onVariantSelectedRichSw() {
        onVariantSelected("rich", "switch");
    }

    @FXML
    public void onVariantSelectedRichPred() {
        onVariantSelected("rich", "predestined");
    }

    /**
     * Metoda prywatna wywoływana z wyżej wymienionych,
     * zapisuje wybrane warianty i przechodzi do okna konfiguracji.
     */
    private void onVariantSelected(String growthVariant, String mutationVariant) {
        this.selectedGrowthVariant = growthVariant;
        this.selectedMutationVariant = mutationVariant;

        // Chowamy grid z przyciskami, pokazujemy parametry:
        showOptionsGrid(false);
        showParametersBox(true);
    }

    public void onFewPlantsManyAnimals() {
        heightField.setText("12");
        widthField.setText("12");
        initialPlantsField.setText("2");
        plantEnergyField.setText("10");
        dailyPlantGrowthField.setText("1");
        initialAnimalsField.setText("20");
        animalEnergyField.setText("50");
        readyToReproduceEnergyField.setText("10");
        reproductionCostField.setText("10");
        minMutationsField.setText("1");
        maxMutationsField.setText("5");
        genomeLengthField.setText("30");
        maxDaysField.setText("100");

        onSimulationStart();
    }

    @FXML
    public void onManyAnimalsLowEnergy() {
        heightField.setText("20");
        widthField.setText("20");
        initialPlantsField.setText("5");
        plantEnergyField.setText("5");
        dailyPlantGrowthField.setText("2");
        initialAnimalsField.setText("50");
        animalEnergyField.setText("10");
        readyToReproduceEnergyField.setText("1");
        reproductionCostField.setText("5");
        minMutationsField.setText("3");
        maxMutationsField.setText("7");
        genomeLengthField.setText("40");
        maxDaysField.setText("100");

        onSimulationStart();
    }

    @FXML
    public void onManyPlantsFewAnimals() {
        heightField.setText("20");
        widthField.setText("20");
        initialPlantsField.setText("50");
        plantEnergyField.setText("5");
        dailyPlantGrowthField.setText("20");
        initialAnimalsField.setText("5");
        animalEnergyField.setText("20");
        readyToReproduceEnergyField.setText("30");
        reproductionCostField.setText("5");
        minMutationsField.setText("1");
        maxMutationsField.setText("5");
        genomeLengthField.setText("30");
        maxDaysField.setText("100");

        onSimulationStart();
    }

    @FXML
    public void onFewAnimalsHighEnergy() {
        heightField.setText("15");
        widthField.setText("15");
        initialPlantsField.setText("10");
        plantEnergyField.setText("20");
        dailyPlantGrowthField.setText("2");
        initialAnimalsField.setText("3");
        animalEnergyField.setText("100");
        readyToReproduceEnergyField.setText("50");
        reproductionCostField.setText("20");
        minMutationsField.setText("2");
        maxMutationsField.setText("6");
        genomeLengthField.setText("25");
        maxDaysField.setText("100");

        onSimulationStart();
    }


    // -----------------------------------------------
    // 3. Po wypełnieniu parametrów i kliknięciu Start
    // -----------------------------------------------
    private boolean areFieldsValid() {
        return !heightField.getText().isEmpty() &&
                !widthField.getText().isEmpty() &&
                !initialPlantsField.getText().isEmpty() &&
                !plantEnergyField.getText().isEmpty() &&
                !dailyPlantGrowthField.getText().isEmpty() &&
                !initialAnimalsField.getText().isEmpty() &&
                !animalEnergyField.getText().isEmpty() &&
                !readyToReproduceEnergyField.getText().isEmpty() &&
                !reproductionCostField.getText().isEmpty() &&
                !minMutationsField.getText().isEmpty() &&
                !maxMutationsField.getText().isEmpty() &&
                !genomeLengthField.getText().isEmpty() &&
                !maxDaysField.getText().isEmpty();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void onSimulationStart() {
        if (areFieldsValid()) {
            // Tworzymy listę konfiguracji
            List<String> configuration = createConfiguration(selectedGrowthVariant, selectedMutationVariant);

            // Tworzymy obiekt Simulation
            currentSimulation = new Simulation(configuration);
            currentSimulation.setPresenter(this);

            // Pobieramy mapę i rejestrujemy słuchacza
            RectangularMap rectMap = currentSimulation.getMap();
            setWorldMap(rectMap);
            rectMap.addObserver(this);

            // Chowamy formularz, pokazujemy mapę
            showParametersBox(false);
            showMap(true);

            // Uruchamiamy symulację w osobnym wątku
            if (simulationThread == null || !simulationThread.isAlive()) {
                simulationThread = new Thread(currentSimulation);
                simulationThread.start();
            }
        } else {
            showAlert("Błędne dane", "Wpisz prawidłowe wartości.");
        }
    }

    // -----------------------------------------------
    // 4. Obsługa pauzy
    // -----------------------------------------------
    @FXML
    public void onPauseClicked() {
        isPaused = !isPaused;
        if (currentSimulation != null) {
            currentSimulation.setPaused(isPaused);
        }
        pauseButton.setText(isPaused ? "Resume" : "Pause");
    }

    // -----------------------------------------------
    // 5. Wyświetlanie i rysowanie mapy
    // -----------------------------------------------
    public void setWorldMap(WorldMap worldMap) {
        this.worldMap = worldMap;
    }

    /**
     * Wywoływane przy zmianie mapy (np. w kolejnych dniach symulacji).
     */
    @Override
    public void mapChanged(WorldMap worldMap, String message) {
        Platform.runLater(() -> {
            drawMap();
            // Możesz np. ustawić jakiś label, jeśli chcesz:
            // descriptionLabel.setText(message);
            String stats = currentSimulation.getStatistics();  // Pobieramy statystyki
            showCurrStatistics(stats);

            String statsCSV = currentSimulation.getStatisticsCSV();
            saveStatisticsToCSV(statsCSV);

        });
    }

    public void showCurrStatistics(String stats) {
        currStatisticsLabel.setText(stats);

        if (selectedAnimal != null) {
            animalStatisticsLabel.setText(selectedAnimal.getStatisticsString());
        } else {
            animalStatisticsLabel.setText("");
        }
        showCurrStatisticsBox(true);
    }

    private void drawMap() {
        if (worldMap == null) {
            return;
        }

        // 1. Czyścimy starą zawartość mapGrid
        clearGrid();

        // 2. Ustalamy rozmiar siatki
        var bounds = worldMap.getCurrentBounds();
        var lowerLeft = bounds.lowerBound();
        var upperRight = bounds.upperBound();

        // Dodajemy kolumny i wiersze (pierwsze na etykiety)
        mapGrid.getColumnConstraints().add(new ColumnConstraints(CELL_WIDTH));
        for (int x = lowerLeft.x(); x <= upperRight.x(); x++) {
            mapGrid.getColumnConstraints().add(new ColumnConstraints(CELL_WIDTH));
        }

        mapGrid.getRowConstraints().add(new RowConstraints(CELL_HEIGHT));
        for (int y = lowerLeft.y(); y <= upperRight.y(); y++) {
            mapGrid.getRowConstraints().add(new RowConstraints(CELL_HEIGHT));
        }

        // 3. Etykieta "y/x" (lewy górny róg)
        Label xyLabel = new Label("y/x");
        GridPane.setHalignment(xyLabel, HPos.CENTER);
        mapGrid.add(xyLabel, 0, 0);

        // 4. Etykiety dla osi X
        for (int x = lowerLeft.x(); x <= upperRight.x(); x++) {
            Label xLabel = new Label(Integer.toString(x));
            GridPane.setHalignment(xLabel, HPos.CENTER);
            mapGrid.add(xLabel, x - lowerLeft.x() + 1, 0);
        }

        // 5. Etykiety dla osi Y
        for (int y = lowerLeft.y(); y <= upperRight.y(); y++) {
            Label yLabel = new Label(Integer.toString(y));
            GridPane.setHalignment(yLabel, HPos.CENTER);
            // Odwracamy indeks wiersza, żeby 0 było u dołu, a max na górze
            mapGrid.add(yLabel, 0, upperRight.y() - y + 1);
        }

        // 6. Rysujemy obiekty (zwierzęta/rośliny)
        for (int x = lowerLeft.x(); x <= upperRight.x(); x++) {
            for (int y = lowerLeft.y(); y <= upperRight.y(); y++) {
                Vector2d position = new Vector2d(x, y);
                WorldElement obj = worldMap.objectsAt(position);

                if (obj != null) {
                    ImageView imageView = null;

                    if (obj instanceof Animal) {
                        if (selectedAnimal != null && Objects.equals(((Animal) obj).getId(), selectedAnimal.getId())) {
                            imageView = new ImageView(FOLLOWED_ANIMAL_IMAGE);
                            imageView.setOnMouseClicked(event -> showObjectDetails(position));
                        } else {
                            imageView = new ImageView(ANIMAL_IMAGE);
                            imageView.setOnMouseClicked(event -> showObjectDetails(position));
                        }
                    } else if (obj instanceof RegularPlant) {
                        imageView = new ImageView(PLANT_IMAGE);
                        imageView.setOnMouseClicked(event -> showObjectDetails(position));
                    } else if (obj instanceof RichPlant) {
                        imageView = new ImageView(RICHPLANT_IMAGE);
                        imageView.setOnMouseClicked(event -> showObjectDetails(position));
                    }

                    if (imageView != null) {
                        imageView.setFitWidth(CELL_WIDTH);
                        imageView.setFitHeight(CELL_HEIGHT);
                        mapGrid.add(imageView, x - lowerLeft.x() + 1, upperRight.y() - y + 1);
                    }
                }
            }
        }
        mapGrid.setGridLinesVisible(false);
        mapGrid.setGridLinesVisible(true);
    }

    private void showObjectDetails(Vector2d position) {
        WorldElement obj = worldMap.objectsAt(position);
        if (obj == null) {
            return;
        }

        String details = "Object at " + position + ":\n";

        if (obj instanceof Animal animal) {
            // Zapamiętujemy wybrane zwierzę:
            selectedAnimal = animal;

            details += animal.getStatisticsString();
        } else {
            // Jeśli to roślina lub cokolwiek innego,
            // możesz uznać, że nie ma wybranego zwierzęcia
            selectedAnimal = null;

            if (obj instanceof RegularPlant plant) {
                details += "Regular Plant\nEnergy: " + plant.getEnergyValue();
            } else if (obj instanceof RichPlant plant) {
                details += "Rich Plant\nEnergy: " + plant.getEnergyValue()
                        + "\nArea size: " + plant.getAreaSize();
            }
        }

//        // Pokazujemy szczegóły "na żywo" w statystykach (okienko wyskakujące)
//        // – to możesz zostawić jeśli chcesz, albo usunąć, jeśli statystyki mają być
//        //   tylko w prawym panelu.
//        statisticsLabel.setText(details);
//        showStatisticsBox(true);
    }

    @FXML
    public void onCloseStatisticsClicked() {
        showStatisticsBox(false); // Ukrywamy okno z danymi
    }


    private void clearGrid() {
        // Usunięcie wszystkich dzieci oprócz 0 (jeśli tam jest cokolwiek),
        // albo lepiej: usuń wszystko i kolumny/wiersze.
        mapGrid.getChildren().clear();
        mapGrid.getColumnConstraints().clear();
        mapGrid.getRowConstraints().clear();
    }

    // -----------------------------------------------
    // 6. Wyświetlanie statystyk
    // -----------------------------------------------
    /**
     * Wywoływane np. przez Simulation, gdy symulacja się kończy.
     */
    public void showStatistics(String stats) {
        Platform.runLater(() -> {
            statisticsLabel.setText(stats);
            showStatisticsBox(true);
        });
    }

    // -----------------------------------------------
    // 7. Pomocnicze metody do tworzenia konfiguracji
    // -----------------------------------------------
    private List<String> createConfiguration(String growthVariant, String mutationVariant) {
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
                "mutationVariant=" + mutationVariant,
                "genomeLength=" + getTextOrDefault(genomeLengthField, "5"),
                "maxDays=" + getTextOrDefault(maxDaysField, "12")
        );
    }

    private String getTextOrDefault(TextField field, String defaultValue) {
        String text = field.getText();
        return (text == null || text.isBlank()) ? defaultValue : text;
    }

    private void saveStatisticsToCSV(String stats) {
        // Wybór pliku
        File file = new File("simulation_stats.csv");

        // Sprawdzamy, czy plik już istnieje
        boolean fileExists = file.exists();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            // Jeśli plik nie istnieje, dodajemy nagłówki
            if (!fileExists) {
                writer.write("Dzień,Liczba zwierząt,Liczba roślin,Średnia energia zwierząt,Średnia liczba dzieci\n");
            }

            // Formatowanie statystyk do zapisu
            String statsLine = formatStatisticsForCSV(stats);
            writer.write(statsLine + "\n");

        } catch (IOException e) {
            e.printStackTrace(); // Możesz obsłużyć błąd bardziej szczegółowo
        }
    }

    private String formatStatisticsForCSV(String stats) {
        // Zakładając, że stats to odpowiednio sformatowany tekst
        // z wartościami, które chcemy zapisać w CSV.
        // Na przykład:
        String[] statsParts = stats.split("\n"); // Jeśli stats zawiera różne linie danych
        String day = statsParts[0]; // Pierwsza linia to może być numer dnia
        String animalsCount = statsParts[1]; // Liczba zwierząt
        String plantsCount = statsParts[2]; // Liczba roślin
        String avgAnimalEnergy = statsParts[3]; // Średnia energia zwierząt
        String avgChildrenNum = statsParts[4]; // Średnia energia roślin

        // Tworzymy linię do zapisania w CSV
        return String.join(",", day, animalsCount, plantsCount, avgAnimalEnergy, avgChildrenNum);
    }



}