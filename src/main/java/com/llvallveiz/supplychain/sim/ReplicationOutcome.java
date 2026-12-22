package com.llvallveiz.supplychain.sim;
import com.llvallveiz.supplychain.metrics.CostBreakdown;
import com.llvallveiz.supplychain.model.DailyRecord;
import java.util.List;
/** Everything one Monte Carlo replication produced, incl. conservation terms. */
public record ReplicationOutcome(
        List<DailyRecord> daily,
        double totalDemand, double totalFulfilled, double totalShortage,
        int stockoutDays, int orderCount, CostBreakdown costs,
        double initialInventory, double supplierShipped,
        double endingOnHand, double endingInTransit,
        double retailerBullwhip, double dcBullwhip,
        int recoveryDays, boolean recovered) {
    public double fillRate() { return totalDemand <= 0 ? 1.0 : totalFulfilled / totalDemand; }
    /** initial + supplier shipments - (on-hand + in-transit + fulfilled); ~0 if conserved. */
    public double conservationResidual() {
        return initialInventory + supplierShipped
                - (endingOnHand + endingInTransit + totalFulfilled);
    }
}
