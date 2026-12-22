package com.llvallveiz.supplychain.model;
/** Replenishment lead-time distribution in days (sampled, rounded, min 1). */
public record LeadTimeProfile(double meanDays, double standardDeviationDays) {
    public LeadTimeProfile {
        if (meanDays < 0 || standardDeviationDays < 0)
            throw new IllegalArgumentException("lead-time mean/sd must be >= 0");
    }
}
