package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.model.Role;

import java.util.Arrays;
import java.util.List;

public enum MainMenuItem {
    USERS("Потребители", "/fxml/users.fxml", Role.ADMIN),
    MINIMUMS("Критични минимуми", "/fxml/minimums.fxml", Role.ADMIN),
    GRAPE_VARIETIES("Сортове грозде", "/fxml/grape-varieties.fxml", Role.OPERATOR),
    WINES("Вина и рецепти", "/fxml/wines.fxml", Role.OPERATOR),
    PRODUCTION("Производство", "/fxml/production.fxml", Role.OPERATOR),
    BOTTLING("Бутилиране", "/fxml/bottling.fxml", Role.OPERATOR),
    GRAPE_INTAKE("Приход на грозде", "/fxml/grape-intake.fxml", Role.HOST),
    BOTTLES("Бутилки", "/fxml/bottles.fxml", Role.HOST),
    REPORTS("Справки", "/fxml/reports.fxml", Role.ADMIN, Role.OPERATOR, Role.HOST),
    NOTIFICATIONS("Известия", "/fxml/notifications.fxml", Role.ADMIN, Role.OPERATOR, Role.HOST);

    private final String title;
    private final String fxml;
    private final List<Role> roles;

    MainMenuItem(String title, String fxml, Role... roles) {
        this.title = title;
        this.fxml = fxml;
        this.roles = List.of(roles);
    }

    public String getTitle() {
        return title;
    }

    public String getFxml() {
        return fxml;
    }

    public static List<MainMenuItem> forRole(Role role) {
        return Arrays.stream(values())
                .filter(item -> item.roles.contains(role))
                .toList();
    }
}