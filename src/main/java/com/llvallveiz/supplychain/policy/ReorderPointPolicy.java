package com.llvallveiz.supplychain.policy;
/** Continuous-review (s, Q): order a fixed lot when position hits the ROP. */
public final class ReorderPointPolicy implements InventoryPolicy {
    private final double lotSize;
    public ReorderPointPolicy(double lotSize) {
        if (lotSize <= 0) throw new IllegalArgumentException("lotSize must be > 0");
        this.lotSize = lotSize;
    }
    @Override public double orderQuantity(double ip, double rop, double s) {
        return ip <= rop ? lotSize : 0.0;
    }
    @Override public String name() { return "reorder-point(s,Q)"; }
    public double lotSize() { return lotSize; }
}
