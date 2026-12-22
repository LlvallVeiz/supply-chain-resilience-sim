package com.llvallveiz.supplychain.io;
import com.llvallveiz.supplychain.model.ScenarioConfig;
import java.util.ArrayList;
import java.util.List;
/** Collects every configuration problem instead of failing on the first. */
public final class ConfigValidator {
    private ConfigValidator() {}
    public static List<String> validate(ScenarioConfig c) {
        List<String> errors = new ArrayList<>();
        if (c.name() == null || c.name().isBlank()) errors.add("name must not be blank");
        if (c.days() <= 0) errors.add("days must be > 0");
        if (c.replications() <= 0) errors.add("replications must be > 0");
        if (c.retailerCount() <= 0) errors.add("retailerCount must be > 0");
        if (c.dcCount() <= 0) errors.add("dcCount must be > 0");
        if (c.supplierCount() <= 0) errors.add("supplierCount must be > 0");
        if (c.serviceLevel() <= 0 || c.serviceLevel() >= 1)
            errors.add("serviceLevel must be in (0,1)");
        if (c.retailerLotSize() <= 0 || c.dcLotSize() <= 0) errors.add("lot sizes must be > 0");
        if (c.holdingCostPerUnitDay() < 0 || c.orderingCostPerOrder() < 0
                || c.shortageCostPerUnit() < 0 || c.expediteCostPerUnit() < 0)
            errors.add("costs must be >= 0");
        if (c.mitigation().dualSourcing() && c.supplierCount() < 2)
            errors.add("dual sourcing needs at least 2 suppliers");
        c.disruptions().forEach(e -> {
            if (e.endDay() > c.days())
                errors.add("disruption ending day " + e.endDay() + " exceeds horizon " + c.days());
            if (e.targetSupplier() >= c.supplierCount())
                errors.add("disruption targetSupplier out of range: " + e.targetSupplier());
        });
        return errors;
    }
    public static void requireValid(ScenarioConfig c) {
        List<String> errors = validate(c);
        if (!errors.isEmpty())
            throw new IllegalArgumentException("invalid scenario '" + c.name() + "': "
                    + String.join("; ", errors));
    }
}
