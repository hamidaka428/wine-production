package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.model.GrapeVariety;
import bg.tuvarna.wine.service.GrapeStockService;
import bg.tuvarna.wine.service.GrapeVarietyService;
import bg.tuvarna.wine.service.ValidationException;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.util.List;

public class GrapeIntakeController {

    private record GrapeRow(GrapeVariety variety, BigDecimal stock) {
    }

    @FXML
    private ComboBox<GrapeVariety> varietyBox;
    @FXML
    private TextField kgField;
    @FXML
    private Label messageLabel;
    @FXML
    private TableView<GrapeRow> stockTable;
    @FXML
    private TableColumn<GrapeRow, String> nameColumn;
    @FXML
    private TableColumn<GrapeRow, String> categoryColumn;
    @FXML
    private TableColumn<GrapeRow, String> stockColumn;
    @FXML
    private TableColumn<GrapeRow, String> minColumn;

    private final GrapeStockService stockService;
    private final GrapeVarietyService varietyService;

    public GrapeIntakeController(GrapeStockService stockService, GrapeVarietyService varietyService) {
        this.stockService = stockService;
        this.varietyService = varietyService;
    }

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().variety().getName()));
        categoryColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().variety().getCategory().toString()));
        stockColumn.setCellValueFactory(c ->
                new SimpleStringProperty(NumberInput.format(c.getValue().stock())));
        minColumn.setCellValueFactory(c ->
                new SimpleStringProperty(NumberInput.format(c.getValue().variety().getMinKg())));

        varietyBox.getItems().setAll(varietyService.findAll());
        refreshTable();
    }

    @FXML
    private void onReceive() {
        try {
            GrapeVariety variety = varietyBox.getValue();
            BigDecimal kg = NumberInput.parse(kgField.getText(), "килограми");
            stockService.receive(variety, kg);

            showMessage("Приети са " + NumberInput.format(kg) + " kg " + variety.getName(), false);
            kgField.clear();
            refreshTable();
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private void refreshTable() {
        List<GrapeRow> rows = varietyService.findAll().stream()
                .map(variety -> new GrapeRow(variety, stockService.currentStock(variety)))
                .toList();
        stockTable.getItems().setAll(rows);
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.setText(text);
        messageLabel.getStyleClass().removeAll("error", "success");
        messageLabel.getStyleClass().add(isError ? "error" : "success");
    }
}