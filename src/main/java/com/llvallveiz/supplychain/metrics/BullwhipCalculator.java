package com.llvallveiz.supplychain.metrics;
import java.util.List;
/**
 * Bullwhip ratio = Var(orders placed upstream) / Var(customer demand).
 * Values above 1 mean order variability is amplified upstream
 * (Lee, Padmanabhan &amp; Whang, 1997; see docs/RESEARCH.md).
 */
public final class BullwhipCalculator {
    private BullwhipCalculator() {}
    public static double populationVariance(List<Double> series) {
        if (series.isEmpty()) return 0.0;
        double mean = series.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        return series.stream().mapToDouble(v -> (v - mean) * (v - mean)).average().orElse(0);
    }
    public static double ratio(List<Double> orders, List<Double> demand) {
        double demandVar = populationVariance(demand);
        if (demandVar == 0.0) return 0.0;
        return populationVariance(orders) / demandVar;
    }
}
