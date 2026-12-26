package bg.tuvarna.wine.model;

public enum GrapeCategory {
    WHITE("Бяло"),
    RED("Червено");

    private final String label;

    GrapeCategory(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}