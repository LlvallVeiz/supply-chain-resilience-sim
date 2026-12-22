package com.llvallveiz.supplychain.model;
/** Daily demand distribution (Normal, truncated at zero when sampled). */
public record DemandProfile(double meanPerDay, double standardDeviation) {
    public DemandProfile {
        if (meanPerDay < 0 || standardDeviation < 0)
            throw new IllegalArgumentException("demand mean/sd must be >= 0");
    }
    public double coefficientOfVariation() {
        return meanPerDay == 0 ? 0.0 : standardDeviation / meanPerDay;
    }
}
