package com.llvallveiz.supplychain.policy;
import com.llvallveiz.supplychain.model.ScenarioConfig;
/** Builds the configured policy for one echelon (lot size differs by echelon). */
public final class PolicyFactory {
    private PolicyFactory() {}
    public static InventoryPolicy create(ScenarioConfig.PolicyType type, double lotSize) {
        return switch (type) {
            case REORDER_POINT -> new ReorderPointPolicy(lotSize);
            case ORDER_UP_TO -> new OrderUpToPolicy();
        };
    }
}
