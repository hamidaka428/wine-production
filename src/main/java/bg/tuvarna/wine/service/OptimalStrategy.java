package bg.tuvarna.wine.service;

import bg.tuvarna.wine.model.BottlePlan;
import bg.tuvarna.wine.model.BottleStock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class OptimalStrategy implements BottlingStrategy {

    private static final int MAX_ML = 10_000_000;
    private static final int UNREACHABLE = Integer.MAX_VALUE;

    private record Pack(int volumeMl, int count) {

        int totalMl() {
            return volumeMl * count;
        }
    }

    @Override
    public BottlePlan plan(int wineMl, List<BottleStock> stock) {
        if (wineMl <= 0) {
            throw new ValidationException("Количеството вино трябва да е над 0");
        }
        if (wineMl > MAX_ML) {
            throw new ValidationException("Наведнъж може да се разпределят най-много "
                    + MAX_ML / 1000 + " литра");
        }

        List<Pack> packs = splitIntoPacks(wineMl, stock);

        int[] minBottles = new int[wineMl + 1];
        Arrays.fill(minBottles, UNREACHABLE);
        minBottles[0] = 0;
        List<BitSet> used = new ArrayList<>();

        for (Pack pack : packs) {
            BitSet usedHere = new BitSet(wineMl + 1);
            for (int ml = wineMl; ml >= pack.totalMl(); ml--) {
                int before = minBottles[ml - pack.totalMl()];
                if (before != UNREACHABLE && before + pack.count() < minBottles[ml]) {
                    minBottles[ml] = before + pack.count();
                    usedHere.set(ml);
                }
            }
            used.add(usedHere);
        }

        int filled = wineMl;
        while (minBottles[filled] == UNREACHABLE) {
            filled--;
        }
        return new BottlePlan(collectCounts(packs, used, filled), wineMl - filled);
    }

    private static List<Pack> splitIntoPacks(int wineMl, List<BottleStock> stock) {
        List<Pack> packs = new ArrayList<>();
        for (BottleStock bottle : stock) {
            int left = Math.min(bottle.available(), wineMl / bottle.volumeMl());
            for (int size = 1; left > 0; size *= 2) {
                int count = Math.min(size, left);
                packs.add(new Pack(bottle.volumeMl(), count));
                left -= count;
            }
        }
        return packs;
    }

    private static Map<Integer, Integer> collectCounts(List<Pack> packs, List<BitSet> used, int filled) {
        Map<Integer, Integer> counts = new TreeMap<>(Comparator.reverseOrder());
        int ml = filled;
        for (int i = packs.size() - 1; i >= 0; i--) {
            if (used.get(i).get(ml)) {
                Pack pack = packs.get(i);
                counts.merge(pack.volumeMl(), pack.count(), Integer::sum);
                ml -= pack.totalMl();
            }
        }
        return counts;
    }
}