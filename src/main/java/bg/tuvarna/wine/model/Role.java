package bg.tuvarna.wine.model;

public enum Role {
    ADMIN("Администратор"),
    OPERATOR("Оператор"),
    HOST("Домакин");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}