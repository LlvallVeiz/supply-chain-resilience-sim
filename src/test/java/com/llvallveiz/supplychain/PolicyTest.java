package com.llvallveiz.supplychain;
import com.llvallveiz.supplychain.model.ScenarioConfig;
import com.llvallveiz.supplychain.policy.InventoryPolicy;
import com.llvallveiz.supplychain.policy.OrderUpToPolicy;
import com.llvallveiz.supplychain.policy.PolicyFactory;
import com.llvallveiz.supplychain.policy.ReorderPointPolicy;
public final class PolicyTest {
    public static void run() {
        InventoryPolicy rop = new ReorderPointPolicy(160);
        Assert.close(0, rop.orderQuantity(400, 305, 345), 0, "ROP: no order above ROP");
        Assert.close(160, rop.orderQuantity(305, 305, 345), 0, "ROP: lot at ROP");
        Assert.close(160, rop.orderQuantity(100, 305, 345), 0, "ROP: lot below ROP");
        InventoryPolicy out = new OrderUpToPolicy();
        Assert.close(0, out.orderQuantity(400, 305, 345), 0, "OUT: no order above S");
        Assert.close(45, out.orderQuantity(300, 305, 345), 0, "OUT: tops up to S");
        Assert.close(345, out.orderQuantity(0, 305, 345), 0, "OUT: full S from empty");
        Assert.isTrue(PolicyFactory.create(ScenarioConfig.PolicyType.REORDER_POINT, 10)
                instanceof ReorderPointPolicy, "factory ROP");
        Assert.isTrue(PolicyFactory.create(ScenarioConfig.PolicyType.ORDER_UP_TO, 10)
                instanceof OrderUpToPolicy, "factory OUT");
    }
}
