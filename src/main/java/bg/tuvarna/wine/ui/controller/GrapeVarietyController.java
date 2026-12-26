package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.model.GrapeCategory;
import bg.tuvarna.wine.model.GrapeVariety;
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

public class GrapeVarietyController {

    @FXML
    private TextField nameField;
    @FXML
    private ComboBox<GrapeCategory> categoryBox;
    @FXML
    private TextField yieldField;
    @FXML
    private Label messageLabel;
    @FXML
    private TableView<GrapeVariety> varietyTable;
    @FXML
    private TableColumn<GrapeVariety, String> nameColumn;
    @FXML
    private TableColumn<GrapeVariety, String> categoryColumn;
    @FXML
    private TableColumn<GrapeVariety, String> yieldColumn;
    @FXML
    private TableColumn<GrapeVariety, String> minColumn;

    private final GrapeVarietyService varietyService;

    public GrapeVarietyController(GrapeVarietyService varietyService) {
        this.varietyService = varietyService;
    }

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        categoryColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory().toString()));
        yieldColumn.setCellValueFactory(c ->
                new SimpleStringProperty(NumberInput.format(c.getValue().getYieldLitersPerKg())));
        minColumn.setCellValueFactory(c ->
                new SimpleStringProperty(NumberInput.format(c.getValue().getMinKg())));

        categoryBox.getItems().setAll(List.of(GrapeCategory.values()));
        refreshTable();
    }

    @FXML
    private void onSave() {
        try {
            BigDecimal yield = NumberInput.parse(yieldField.getText(), "добив");
            GrapeVariety variety = varietyService.create(
                    nameField.getText(), categoryBox.getValue(), yield, BigDecimal.ZERO);

            showMessage("Добавен е сорт " + variety.getName(), false);
            nameField.clear();
            yieldField.clear();
            refreshTable();
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private void refreshTable() {
        varietyTable.getItems().setAll(varietyService.findAll());
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.setText(text);
        messageLabel.getStyleClass().removeAll("error", "success");
        messageLabel.getStyleClass().add(isError ? "error" : "success");
    }
}