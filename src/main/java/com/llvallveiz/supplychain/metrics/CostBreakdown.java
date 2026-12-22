package com.llvallveiz.supplychain.metrics;
/** Cost components for one replication (or an average across replications). */
public record CostBreakdown(double holding, double ordering, double shortage, double expedite) {
    public double total() { return holding + ordering + shortage + expedite; }
    public CostBreakdown plus(CostBreakdown o) {
        return new CostBreakdown(holding + o.holding, ordering + o.ordering,
                shortage + o.shortage, expedite + o.expedite);
    }
    public CostBreakdown dividedBy(double n) {
        return new CostBreakdown(holding / n, ordering / n, shortage / n, expedite / n);
    }
    public static CostBreakdown zero() { return new CostBreakdown(0, 0, 0, 0); }
}
