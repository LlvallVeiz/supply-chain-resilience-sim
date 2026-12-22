package com.llvallveiz.supplychain.model;
/**
 * A disruption window. Days are zero-based simulation days; the event is
 * active on {@code [startDay, startDay + durationDays)}.
 * Severity meaning depends on type (see {@link DisruptionType}).
 */
public record DisruptionEvent(DisruptionType type, int startDay, int durationDays,
                              double severity, int targetSupplier) {
    public DisruptionEvent {
        if (startDay < 0 || durationDays <= 0 || severity < 0 || targetSupplier < 0)
            throw new IllegalArgumentException("invalid disruption event");
        if (type == DisruptionType.SUPPLIER_OUTAGE && severity > 1.0)
            throw new IllegalArgumentException("outage severity is a fraction in [0,1]");
    }
    public DisruptionEvent(DisruptionType type, int startDay, int durationDays, double severity) {
        this(type, startDay, durationDays, severity, 0);
    }
    public boolean activeOn(int day) { return day >= startDay && day < endDay(); }
    public int endDay() { return startDay + durationDays; }
}
