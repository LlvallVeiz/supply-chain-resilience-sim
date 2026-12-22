package com.llvallveiz.supplychain.sim;
import com.llvallveiz.supplychain.metrics.MetricsCalculator;
import com.llvallveiz.supplychain.metrics.ScenarioMetrics;
import com.llvallveiz.supplychain.model.ScenarioConfig;
import java.util.ArrayList;
import java.util.List;
/**
 * Runs {@code replications} seeded replications. Replication i uses seed
 * {@code cfg.seed() + i}, so scenarios sharing a base seed face the same
 * demand/lead-time randomness streams (common random numbers).
 */
public final class MonteCarloRunner {
    private MonteCarloRunner() {}
    public static List<ReplicationOutcome> runReplications(ScenarioConfig cfg) {
        NetworkSimulator sim = new NetworkSimulator(cfg);
        List<ReplicationOutcome> outcomes = new ArrayList<>();
        for (int i = 0; i < cfg.replications(); i++)
            outcomes.add(sim.runReplication(cfg.seed() + i));
        return outcomes;
    }
    public static ScenarioMetrics run(ScenarioConfig cfg) {
        return MetricsCalculator.aggregate(cfg, runReplications(cfg));
    }
}
