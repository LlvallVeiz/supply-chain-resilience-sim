package com.llvallveiz.supplychain.model;
/** Supported disruption mechanisms. */
public enum DisruptionType {
    /** Fraction {@code severity} of a supplier's shipments is lost/delayed. */
    SUPPLIER_OUTAGE,
    /** Adds {@code severity} days to distribution-center lead times. */
    LEAD_TIME_SPIKE,
    /** Multiplies retailer demand by {@code 1 + severity}. */
    DEMAND_SURGE
}
