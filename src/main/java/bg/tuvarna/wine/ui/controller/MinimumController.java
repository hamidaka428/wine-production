package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.model.BottleType;
import bg.tuvarna.wine.model.GrapeVariety;
import bg.tuvarna.wine.service.BottleStockService;
import bg.tuvarna.wine.service.GrapeVarietyService;
import bg.tuvarna.wine.service.MinimumService;
import bg.tuvarna.wine.service.ValidationException;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;

public class MinimumController {

    @FXML
    private TableView<GrapeVariety> grapeTable;
    @FXML
    private TableColumn<GrapeVariety, String> grapeColumn;
    @FXML
    private TableColumn<GrapeVariety, String> grapeMinColumn;
    @FXML
    private TextField grapeMinField;
    @FXML
    private TableView<BottleType> bottleTable;
    @FXML
    private TableColumn<BottleType, String> bottleColumn;
    @FXML
    private TableColumn<BottleType, String> bottleMinColumn;
    @FXML
    private TextField bottleMinField;
    @FXML
    private Label messageLabel;

    private final MinimumService minimumService;
    private final GrapeVarietyService varietyService;
    private final BottleStockService bottleService;

    public MinimumController(MinimumService minimumService, GrapeVarietyService varietyService,
                             BottleStockService bottleService) {
        this.minimumService = minimumService;
        this.varietyService = varietyService;
        this.bottleService = bottleService;
    }

    @FXML
    private void initialize() {
        grapeColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        grapeMinColumn.setCellValueFactory(c ->
                new SimpleStringProperty(NumberInput.format(c.getValue().getMinKg())));
        bottleColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().toString()));
        bottleMinColumn.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getMinCount())));
        refreshTables();
    }

    @FXML
    private void onSaveGrape() {
        try {
            GrapeVariety variety = grapeTable.getSelectionModel().getSelectedItem();
            BigDecimal minKg = NumberInput.parse(grapeMinField.getText(), "минимум в kg");
            minimumService.setGrapeMinimum(variety, minKg);

            showMessage("Минимумът за " + variety.getName() + " е " + NumberInput.format(minKg) + " kg", false);
            grapeMinField.clear();
            refreshTables();
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        }
    }

    @FXML
    private void onSaveBottle() {
        try {
            BottleType type = bottleTable.getSelectionModel().getSelectedItem();
            int minCount = readCount();
            minimumService.setBottleMinimum(type, minCount);

            showMessage("Минимумът за " + type + " е " + minCount + " броя", false);
            bottleMinField.clear();
            refreshTables();
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private int readCount() {
        try {
            return Integer.parseInt(bottleMinField.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Въведете цял брой бутилки");
        }
    }

    private void refreshTables() {
        grapeTable.getItems().setAll(varietyService.findAll());
        bottleTable.getItems().setAll(bottleService.findTypes());
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.setText(text);
        messageLabel.getStyleClass().removeAll("error", "success");
        messageLabel.getStyleClass().add(isError ? "error" : "success");
    }
}