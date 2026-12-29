package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.model.BottleType;
import bg.tuvarna.wine.service.BottleStockService;
import bg.tuvarna.wine.service.ValidationException;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

public class BottleController {

    private record BottleRow(BottleType type, int stock) {
    }

    @FXML
    private ComboBox<BottleType> typeBox;
    @FXML
    private TextField countField;
    @FXML
    private Label messageLabel;
    @FXML
    private TableView<BottleRow> bottleTable;
    @FXML
    private TableColumn<BottleRow, String> typeColumn;
    @FXML
    private TableColumn<BottleRow, String> stockColumn;
    @FXML
    private TableColumn<BottleRow, String> minColumn;

    private final BottleStockService bottleService;

    public BottleController(BottleStockService bottleService) {
        this.bottleService = bottleService;
    }

    @FXML
    private void initialize() {
        typeColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().type().toString()));
        stockColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().stock())));
        minColumn.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().type().getMinCount())));

        typeBox.getItems().setAll(bottleService.findTypes());
        refreshTable();
    }

    @FXML
    private void onReceive() {
        try {
            BottleType type = typeBox.getValue();
            int count = readCount();
            bottleService.receive(type, count);

            showMessage("Приети са " + count + " бутилки от " + type, false);
            countField.clear();
            refreshTable();
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private int readCount() {
        try {
            return Integer.parseInt(countField.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Въведете цял брой бутилки");
        }
    }

    private void refreshTable() {
        List<BottleRow> rows = bottleService.findTypes().stream()
                .map(type -> new BottleRow(type, bottleService.currentStock(type)))
                .toList();
        bottleTable.getItems().setAll(rows);
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.setText(text);
        messageLabel.getStyleClass().removeAll("error", "success");
        messageLabel.getStyleClass().add(isError ? "error" : "success");
    }
}