package bg.tuvarna.wine.model;

public record BottleStock(int volumeMl, int available) {

    public BottleStock {
        if (volumeMl <= 0 || available < 0) {
            throw new IllegalArgumentException("Невалидна наличност: " + volumeMl + " ml, " + available + " бр.");
        }
    }
}