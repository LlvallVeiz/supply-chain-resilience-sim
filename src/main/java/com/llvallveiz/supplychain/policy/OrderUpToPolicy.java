package com.llvallveiz.supplychain.policy;
/** Periodic-review order-up-to (s = S): top the position up to S each review. */
public final class OrderUpToPolicy implements InventoryPolicy {
    @Override public double orderQuantity(double ip, double rop, double s) {
        return Math.max(0.0, s - ip);
    }
    @Override public String name() { return "order-up-to(S)"; }
}
