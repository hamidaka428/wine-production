package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.model.GrapeVariety;
import bg.tuvarna.wine.model.RecipeItem;
import bg.tuvarna.wine.model.WineType;
import bg.tuvarna.wine.service.GrapeVarietyService;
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
import java.util.List;
import java.util.stream.Collectors;

public class WineController {

    @FXML
    private TableView<WineType> wineTable;
    @FXML
    private TableColumn<WineType, String> nameColumn;
    @FXML
    private TableColumn<WineType, String> recipeColumn;
    @FXML
    private TableColumn<WineType, String> descriptionColumn;
    @FXML
    private TextField nameField;
    @FXML
    private TextField descriptionField;
    @FXML
    private ComboBox<GrapeVariety> varietyBox;
    @FXML
    private TextField shareField;
    @FXML
    private TableView<RecipeItem> recipeTable;
    @FXML
    private TableColumn<RecipeItem, String> varietyColumn;
    @FXML
    private TableColumn<RecipeItem, String> shareColumn;
    @FXML
    private Label totalLabel;
    @FXML
    private Label messageLabel;

    private final WineTypeService wineService;
    private final GrapeVarietyService varietyService;

    public WineController(WineTypeService wineService, GrapeVarietyService varietyService) {
        this.wineService = wineService;
        this.varietyService = varietyService;
    }

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        recipeColumn.setCellValueFactory(c -> new SimpleStringProperty(describe(c.getValue().getRecipe())));
        descriptionColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));
        varietyColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVariety().getName()));
        shareColumn.setCellValueFactory(c ->
                new SimpleStringProperty(NumberInput.format(c.getValue().getSharePercent()) + "%"));

        varietyBox.getItems().setAll(varietyService.findAll());
        refreshWines();
        refreshTotal();
    }

    @FXML
    private void onAddVariety() {
        try {
            GrapeVariety variety = varietyBox.getValue();
            if (variety == null) {
                throw new ValidationException("Изберете сорт грозде");
            }
            BigDecimal share = NumberInput.parse(shareField.getText(), "дял в %");
            recipeTable.getItems().add(new RecipeItem(variety, share));
            shareField.clear();
            showMessage("", false);
            refreshTotal();
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        }
    }

    @FXML
    private void onRemoveVariety() {
        RecipeItem selected = recipeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Изберете ред от рецептата", true);
            return;
        }
        recipeTable.getItems().remove(selected);
        refreshTotal();
    }

    @FXML
    private void onSave() {
        try {
            WineType wine = wineService.create(nameField.getText(), descriptionField.getText(),
                    List.copyOf(recipeTable.getItems()));
            showMessage("Създадено е вино „" + wine.getName() + "“", false);
            nameField.clear();
            descriptionField.clear();
            recipeTable.getItems().clear();
            refreshWines();
            refreshTotal();
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private void refreshWines() {
        wineTable.getItems().setAll(wineService.findAll());
    }

    private void refreshTotal() {
        BigDecimal total = recipeTable.getItems().stream()
                .map(RecipeItem::getSharePercent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalLabel.setText("Общо: " + NumberInput.format(total) + "% от 100%");
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.setText(text);
        messageLabel.getStyleClass().removeAll("error", "success");
        messageLabel.getStyleClass().add(isError ? "error" : "success");
    }

    private static String describe(List<RecipeItem> recipe) {
        return recipe.stream()
                .map(item -> item.getVariety().getName() + " " + NumberInput.format(item.getSharePercent()) + "%")
                .collect(Collectors.joining(", "));
    }
}