package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.model.Role;
import org.junit.jupiter.api.Test;

import java.util.List;

import static bg.tuvarna.wine.ui.controller.MainMenuItem.BOTTLES;
import static bg.tuvarna.wine.ui.controller.MainMenuItem.BOTTLING;
import static bg.tuvarna.wine.ui.controller.MainMenuItem.GRAPE_INTAKE;
import static bg.tuvarna.wine.ui.controller.MainMenuItem.GRAPE_VARIETIES;
import static bg.tuvarna.wine.ui.controller.MainMenuItem.MINIMUMS;
import static bg.tuvarna.wine.ui.controller.MainMenuItem.NOTIFICATIONS;
import static bg.tuvarna.wine.ui.controller.MainMenuItem.PRODUCTION;
import static bg.tuvarna.wine.ui.controller.MainMenuItem.REPORTS;
import static bg.tuvarna.wine.ui.controller.MainMenuItem.USERS;
import static bg.tuvarna.wine.ui.controller.MainMenuItem.WINES;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MainMenuItemTest {

    @Test
    void adminManagesUsersAndMinimums() {
        assertEquals(List.of(USERS, MINIMUMS, REPORTS, NOTIFICATIONS), MainMenuItem.forRole(Role.ADMIN));
    }

    @Test
    void operatorMakesWine() {
        assertEquals(List.of(GRAPE_VARIETIES, WINES, PRODUCTION, BOTTLING, REPORTS, NOTIFICATIONS),
                MainMenuItem.forRole(Role.OPERATOR));
    }

    @Test
    void hostRunsTheWarehouse() {
        assertEquals(List.of(GRAPE_INTAKE, BOTTLES, REPORTS, NOTIFICATIONS), MainMenuItem.forRole(Role.HOST));
    }
}