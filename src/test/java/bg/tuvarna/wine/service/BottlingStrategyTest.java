package bg.tuvarna.wine.service;

import bg.tuvarna.wine.model.BottlePlan;
import bg.tuvarna.wine.model.BottleStock;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BottlingStrategyTest {

    private final BottlingStrategy largestFirst = new LargestFirstStrategy();
    private final BottlingStrategy optimal = new OptimalStrategy();

    private static List<BottleStock> stock(int of750, int of375, int of200, int of187) {
        return List.of(new BottleStock(750, of750), new BottleStock(375, of375),
                new BottleStock(200, of200), new BottleStock(187, of187));
    }

    @Test
    void largestFirstTakesBigBottlesFirst() {
        BottlePlan plan = largestFirst.plan(1000, stock(10, 10, 10, 10));

        assertEquals(1, plan.countOf(750));
        assertEquals(1, plan.countOf(200));
        assertEquals(50, plan.leftoverMl());
    }

    @Test
    void optimalLeavesNothingWhereLargestFirstWastesWine() {
        BottlePlan plan = optimal.plan(1000, stock(10, 10, 10, 10));

        assertEquals(5, plan.countOf(200));
        assertEquals(0, plan.leftoverMl());
    }

    @Test
    void optimalUsesFewestBottlesWhenLeftoverIsEqual() {
        BottlePlan plan = optimal.plan(1500, stock(10, 10, 10, 10));

        assertEquals(2, plan.countOf(750));
        assertEquals(2, plan.totalBottles());
        assertEquals(0, plan.leftoverMl());
    }

    @Test
    void neverUsesMoreBottlesThanAvailable() {
        BottlePlan plan = optimal.plan(10_000, stock(1, 1, 1, 1));

        assertEquals(4, plan.totalBottles());
        assertEquals(10_000 - 1512, plan.leftoverMl());
    }

    @Test
    void noBottlesOrTooLittleWineLeavesEverything() {
        assertEquals(1000, optimal.plan(1000, stock(0, 0, 0, 0)).leftoverMl());
        assertEquals(1000, optimal.plan(1000, List.of()).leftoverMl());
        assertEquals(186, optimal.plan(186, stock(5, 5, 5, 5)).leftoverMl());
        assertEquals(0, optimal.plan(187, stock(5, 5, 5, 5)).leftoverMl());
    }

    @Test
    void rejectsInvalidAmount() {
        assertThrows(ValidationException.class, () -> optimal.plan(0, stock(1, 1, 1, 1)));
        assertThrows(ValidationException.class, () -> optimal.plan(-5, stock(1, 1, 1, 1)));
        assertThrows(ValidationException.class, () -> optimal.plan(10_000_001, stock(1, 1, 1, 1)));
        assertThrows(ValidationException.class, () -> largestFirst.plan(0, stock(1, 1, 1, 1)));
    }

    @Test
    void optimalMatchesCheckOfAllCombinations() {
        Random random = new Random(8);
        for (int i = 0; i < 300; i++) {
            int wineMl = 1 + random.nextInt(5000);
            int[] have = {random.nextInt(7), random.nextInt(7), random.nextInt(7), random.nextInt(7)};
            List<BottleStock> stock = stock(have[0], have[1], have[2], have[3]);

            BottlePlan plan = optimal.plan(wineMl, stock);
            int[] best = tryAllCombinations(wineMl, have);

            assertEquals(best[0], plan.leftoverMl());
            assertEquals(best[1], plan.totalBottles());
            int filled = 0;
            for (BottleStock bottle : stock) {
                assertTrue(plan.countOf(bottle.volumeMl()) <= bottle.available());
                filled += plan.countOf(bottle.volumeMl()) * bottle.volumeMl();
            }
            assertEquals(wineMl, filled + plan.leftoverMl());
            assertTrue(plan.leftoverMl() <= largestFirst.plan(wineMl, stock).leftoverMl());
        }
    }

    private static int[] tryAllCombinations(int wineMl, int[] have) {
        int[] best = {wineMl, 0};
        for (int a = 0; a <= have[0]; a++) {
            for (int b = 0; b <= have[1]; b++) {
                for (int c = 0; c <= have[2]; c++) {
                    for (int d = 0; d <= have[3]; d++) {
                        int left = wineMl - a * 750 - b * 375 - c * 200 - d * 187;
                        int bottles = a + b + c + d;
                        if (left >= 0 && (left < best[0] || left == best[0] && bottles < best[1])) {
                            best = new int[]{left, bottles};
                        }
                    }
                }
            }
        }
        return best;
    }
}