package com.llvallveiz.supplychain;
import com.llvallveiz.supplychain.model.DemandProfile;
import com.llvallveiz.supplychain.model.LeadTimeProfile;
import com.llvallveiz.supplychain.model.ScenarioConfig;
import com.llvallveiz.supplychain.sim.NetworkSimulator;
import com.llvallveiz.supplychain.sim.ReplicationOutcome;
/**
 * Zero-variance hand trace. One retailer, one DC, demand exactly 10/day,
 * retailer lead 1 day, DC lead 2 days, service level 0.5 (z=0, no safety
 * stock) so retailer S = 10*(1+1) = 20. Start: retailer 50, DC 1000.
 * Retailer end-of-day inventory must be 40,30,20,10,10,10,... because from
 * day 3 it orders 10/day arriving next morning. Fill rate exactly 1.
 */
public final class DeterministicRunTest {
    static ScenarioConfig deterministic() {
        return new ScenarioConfig().name("det").days(10).replications(1).seed(7)
                .retailerCount(1).dcCount(1).supplierCount(1)
                .retailerDemand(new DemandProfile(10, 0))
                .retailerLead(new LeadTimeProfile(1, 0))
                .dcLead(new LeadTimeProfile(2, 0))
                .serviceLevel(0.5)
                .initialRetailerInventory(50).initialDcInventory(1000);
    }
    public static void run() {
        ReplicationOutcome o = new NetworkSimulator(deterministic()).runReplication(7);
        double[] expectedRetailerInv = {40, 30, 20, 10, 10, 10, 10, 10, 10, 10};
        for (int d = 0; d < 10; d++)
            Assert.close(expectedRetailerInv[d], o.daily().get(d).retailerInventory(), 1e-9,
                    "retailer inventory day " + d);
        Assert.close(100, o.totalDemand(), 1e-9, "total demand 10x10");
        Assert.close(100, o.totalFulfilled(), 1e-9, "all fulfilled");
        Assert.close(0, o.totalShortage(), 1e-9, "no shortage");
        Assert.close(1.0, o.fillRate(), 1e-12, "fill rate 1");
        Assert.isTrue(o.stockoutDays() == 0, "no stockout days");
        // Same seed -> identical outcome (reproducibility).
        ReplicationOutcome again = new NetworkSimulator(deterministic()).runReplication(7);
        Assert.close(o.costs().total(), again.costs().total(), 0, "deterministic repeat");
        // Demand surge x2 (severity 1.0) doubles deterministic demand.
        ScenarioConfig surge = deterministic().addDisruption(
                new com.llvallveiz.supplychain.model.DisruptionEvent(
                        com.llvallveiz.supplychain.model.DisruptionType.DEMAND_SURGE, 0, 10, 1.0));
        ReplicationOutcome s = new NetworkSimulator(surge).runReplication(7);
        Assert.close(200, s.totalDemand(), 1e-9, "surge doubles demand");
    }
}
