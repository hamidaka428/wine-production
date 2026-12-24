package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.Role;
import bg.tuvarna.wine.service.UserService;
import bg.tuvarna.wine.service.ValidationException;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class UserController {

    @FXML
    private TableView<AppUser> table;
    @FXML
    private TableColumn<AppUser, String> usernameColumn;
    @FXML
    private TableColumn<AppUser, String> fullNameColumn;
    @FXML
    private TableColumn<AppUser, String> roleColumn;
    @FXML
    private TableColumn<AppUser, String> activeColumn;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField fullNameField;
    @FXML
    private ComboBox<Role> roleBox;
    @FXML
    private Label messageLabel;

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        usernameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        fullNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        roleColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().toString()));
        activeColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActive() ? "Да" : "Не"));
        roleBox.getItems().setAll(Role.OPERATOR, Role.HOST);
        refresh();
    }

    @FXML
    private void onCreate() {
        try {
            AppUser user = service.create(usernameField.getText(), passwordField.getText(),
                    fullNameField.getText(), roleBox.getValue());
            showMessage("Създаден е потребител „" + user.getUsername() + "“", false);
            usernameField.clear();
            passwordField.clear();
            fullNameField.clear();
            refresh();
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        }
    }

    @FXML
    private void onActivate() {
        changeActive(true);
    }

    @FXML
    private void onDeactivate() {
        changeActive(false);
    }

    private void changeActive(boolean active) {
        try {
            AppUser user = service.setActive(table.getSelectionModel().getSelectedItem(), active);
            showMessage("Потребител „" + user.getUsername() + "“ е " + (active ? "активиран" : "деактивиран"), false);
            refresh();
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private void refresh() {
        table.getItems().setAll(service.findAll());
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.setText(text);
        messageLabel.getStyleClass().removeAll("error", "success");
        messageLabel.getStyleClass().add(isError ? "error" : "success");
    }
}