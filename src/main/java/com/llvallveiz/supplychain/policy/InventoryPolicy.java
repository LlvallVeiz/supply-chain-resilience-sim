package com.llvallveiz.supplychain.policy;
/** Decides an order quantity from the inventory position at review time. */
public interface InventoryPolicy {
    /**
     * @param inventoryPosition on-hand + pipeline - backlog owed downstream
     * @param reorderPoint computed ROP for this echelon
     * @param orderUpToLevel computed S for this echelon
     * @return units to order now (0 = no order)
     */
    double orderQuantity(double inventoryPosition, double reorderPoint, double orderUpToLevel);
    String name();
}
