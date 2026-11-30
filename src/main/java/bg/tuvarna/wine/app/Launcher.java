package bg.tuvarna.wine.app;

/**
 * Входна точка на приложението.
 *
 * Отделен клас, който не наследява Application: така приложението се стартира
 * и от IntelliJ, и като .jar, без грешката "JavaFX runtime components are missing".
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        MainApp.main(args);
    }
}
