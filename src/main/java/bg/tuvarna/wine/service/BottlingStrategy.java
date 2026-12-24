package bg.tuvarna.wine.service;

import bg.tuvarna.wine.model.BottlePlan;
import bg.tuvarna.wine.model.BottleStock;

import java.util.List;

public interface BottlingStrategy {

    BottlePlan plan(int wineMl, List<BottleStock> stock);
}