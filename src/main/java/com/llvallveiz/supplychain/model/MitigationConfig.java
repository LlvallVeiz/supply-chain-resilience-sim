package com.llvallveiz.supplychain.model;
/**
 * Mitigation levers. {@code extraSafetyStockFactor} multiplies the computed
 * safety stock (1.0 = textbook level). Expedited shipping shortens DC lead
 * times by {@code expediteLeadReductionDays} at a per-unit cost.
 */
public record MitigationConfig(boolean dualSourcing, double secondaryShare,
                               double extraSafetyStockFactor, boolean expeditedShipping,
                               int expediteLeadReductionDays) {
    public MitigationConfig {
        if (secondaryShare < 0 || secondaryShare > 1)
            throw new IllegalArgumentException("secondaryShare must be in [0,1]");
        if (extraSafetyStockFactor <= 0)
            throw new IllegalArgumentException("extraSafetyStockFactor must be > 0");
        if (expediteLeadReductionDays < 0)
            throw new IllegalArgumentException("expediteLeadReductionDays must be >= 0");
    }
    public static MitigationConfig none() { return new MitigationConfig(false, 0.0, 1.0, false, 0); }
}
