package com.llvallveiz.supplychain.sim;
/** Mutable on-hand + pipeline state for one node. Units are continuous. */
public final class InventoryState {
    private double onHand;
    private double pipeline;
    public InventoryState(double initialOnHand) { this.onHand = initialOnHand; }
    public double onHand() { return onHand; }
    public double pipeline() { return pipeline; }
    public double position(double backlogOwed) { return onHand + pipeline - backlogOwed; }
    public void receive(double qty) { onHand += qty; pipeline -= qty; }
    public void addPipeline(double qty) { pipeline += qty; }
    /** Removes up to {@code qty} units; returns the amount actually removed. */
    public double take(double qty) {
        double taken = Math.min(onHand, qty);
        onHand -= taken;
        return taken;
    }
}
