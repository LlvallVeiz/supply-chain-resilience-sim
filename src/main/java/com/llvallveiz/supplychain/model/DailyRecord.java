package com.llvallveiz.supplychain.model;
/** One simulated day, aggregated across nodes of each echelon. */
public record DailyRecord(int day, double demand, double fulfilled, double shortage,
                          double retailerInventory, double dcInventory,
                          double retailerOrders, double dcOrders) {
    public double dailyFillRate() { return demand <= 0 ? 1.0 : fulfilled / demand; }
}
