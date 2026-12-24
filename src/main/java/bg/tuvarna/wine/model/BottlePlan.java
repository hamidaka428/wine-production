package bg.tuvarna.wine.model;

import java.util.Map;

public record BottlePlan(Map<Integer, Integer> counts, int leftoverMl) {

    public int countOf(int volumeMl) {
        return counts.getOrDefault(volumeMl, 0);
    }

    public int totalBottles() {
        return counts.values().stream().mapToInt(Integer::intValue).sum();
    }
}