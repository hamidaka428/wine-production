package bg.tuvarna.wine.service;

import bg.tuvarna.wine.model.BottlePlan;
import bg.tuvarna.wine.model.BottleStock;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class LargestFirstStrategy implements BottlingStrategy {

    @Override
    public BottlePlan plan(int wineMl, List<BottleStock> stock) {
        if (wineMl <= 0) {
            throw new ValidationException("Количеството вино трябва да е над 0");
        }
        List<BottleStock> largestFirst = stock.stream()
                .sorted(Comparator.comparingInt(BottleStock::volumeMl).reversed())
                .toList();

        Map<Integer, Integer> counts = new TreeMap<>(Comparator.reverseOrder());
        int left = wineMl;
        for (BottleStock bottle : largestFirst) {
            int count = Math.min(left / bottle.volumeMl(), bottle.available());
            if (count > 0) {
                counts.put(bottle.volumeMl(), count);
                left -= count * bottle.volumeMl();
            }
        }
        return new BottlePlan(counts, left);
    }
}