package com.llvallveiz.supplychain;
import com.llvallveiz.supplychain.cli.DemoScenarios;
import com.llvallveiz.supplychain.model.ScenarioConfig;
import com.llvallveiz.supplychain.sim.MonteCarloRunner;
import com.llvallveiz.supplychain.sim.ReplicationOutcome;
import java.util.List;
/** Units are neither created nor destroyed inside the network. */
public final class ConservationTest {
    public static void run() {
        for (ScenarioConfig cfg : DemoScenarios.all()) {
            List<ReplicationOutcome> outcomes = MonteCarloRunner.runReplications(
                    cfg.replications(5));
            for (ReplicationOutcome o : outcomes) {
                Assert.close(0, o.conservationResidual(), 1e-6,
                        cfg.name() + " conservation residual");
                Assert.close(o.totalDemand(), o.totalFulfilled() + o.totalShortage(), 1e-6,
                        cfg.name() + " demand = fulfilled + shortage");
                Assert.isTrue(o.fillRate() >= 0 && o.fillRate() <= 1, cfg.name() + " fill in [0,1]");
                o.daily().forEach(r -> {
                    Assert.isTrue(r.retailerInventory() >= -1e-9, "retailer inv >= 0");
                    Assert.isTrue(r.dcInventory() >= -1e-9, "dc inv >= 0");
                });
            }
        }
    }
}
