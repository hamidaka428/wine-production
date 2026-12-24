package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.model.GrapeRequirement;
import bg.tuvarna.wine.model.ProductionBatch;
import bg.tuvarna.wine.model.WineType;
import bg.tuvarna.wine.service.ProductionService;
import bg.tuvarna.wine.service.ValidationException;
import bg.tuvarna.wine.service.WineTypeService;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

public class ProductionController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML
    private ComboBox<WineType> wineBox;
    @FXML
    private TextField litersField;
    @FXML
    private TableView<GrapeRequirement> grapeTable;
    @FXML
    private TableColumn<GrapeRequirement, String> varietyColumn;
    @FXML
    private TableColumn<GrapeRequirement, String> requiredColumn;
    @FXML
    private TableColumn<GrapeRequirement, String> availableColumn;
    @FXML
    private TableColumn<GrapeRequirement, String> statusColumn;
    @FXML
    private TableView<ProductionBatch> batchTable;
    @FXML
    private TableColumn<ProductionBatch, String> numberColumn;
    @FXML
    private TableColumn<ProductionBatch, String> wineColumn;
    @FXML
    private TableColumn<ProductionBatch, String> litersColumn;
    @FXML
    private TableColumn<ProductionBatch, String> dateColumn;
    @FXML
    private TableColumn<ProductionBatch, String> userColumn;
    @FXML
    private Label messageLabel;

    private final ProductionService productionService;
    private final WineTypeService wineService;

    public ProductionController(ProductionService productionService, WineTypeService wineService) {
        this.productionService = productionService;
        this.wineService = wineService;
    }

    @FXML
    private void initialize() {
        varietyColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().variety().getName()));
        requiredColumn.setCellValueFactory(c ->
                new SimpleStringProperty(NumberInput.format(c.getValue().requiredKg())));
        availableColumn.setCellValueFactory(c ->
                new SimpleStringProperty(NumberInput.format(c.getValue().availableKg())));
        statusColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().isEnough() ? "Достатъчно" : "Недостиг"));

        numberColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        wineColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWineType().getName()));
        litersColumn.setCellValueFactory(c ->
                new SimpleStringProperty(NumberInput.format(c.getValue().getLiters())));
        dateColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getProducedAt().format(DATE_FORMAT)));
        userColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUser().getFullName()));

        wineBox.getItems().setAll(wineService.findAll());
        refreshBatches();
    }

    @FXML
    private void onCalculate() {
        try {
            showRequirements(wineBox.getValue(), readLiters());
            showMessage("", false);
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        }
    }

    @FXML
    private void onProduce() {
        try {
            WineType wine = wineBox.getValue();
            BigDecimal liters = readLiters();
            showRequirements(wine, liters);

            ProductionBatch batch = productionService.produce(wine, liters);

            showMessage("Произведена е партида № " + batch.getId() + ": "
                    + NumberInput.format(liters) + " л " + wine.getName(), false);
            litersField.clear();
            grapeTable.getItems().clear();
            refreshBatches();
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private BigDecimal readLiters() {
        return NumberInput.parse(litersField.getText(), "литри");
    }

    private void showRequirements(WineType wine, BigDecimal liters) {
        grapeTable.getItems().setAll(productionService.calculate(wine, liters));
    }

    private void refreshBatches() {
        batchTable.getItems().setAll(productionService.findAll());
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.setText(text);
        messageLabel.getStyleClass().removeAll("error", "success");
        messageLabel.getStyleClass().add(isError ? "error" : "success");
    }
}