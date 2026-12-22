package com.llvallveiz.supplychain.sim;
import com.llvallveiz.supplychain.model.DisruptionEvent;
import com.llvallveiz.supplychain.model.DisruptionType;
import java.util.List;
/** Answers "what is disrupted today?" for every disruption mechanism. */
public final class DisruptionEngine {
    private final List<DisruptionEvent> events;
    public DisruptionEngine(List<DisruptionEvent> events) { this.events = List.copyOf(events); }
    public double demandMultiplier(int day) {
        double m = 1.0;
        for (DisruptionEvent e : events)
            if (e.type() == DisruptionType.DEMAND_SURGE && e.activeOn(day)) m *= 1.0 + e.severity();
        return m;
    }
    /** Fraction of the given supplier's shipments lost/delayed today. */
    public double outageSeverity(int day, int supplier) {
        double s = 0.0;
        for (DisruptionEvent e : events)
            if (e.type() == DisruptionType.SUPPLIER_OUTAGE && e.targetSupplier() == supplier
                    && e.activeOn(day)) s = Math.max(s, e.severity());
        return s;
    }
    /** Day the current outage on this supplier ends (for delayed shipments). */
    public int outageEndDay(int day, int supplier) {
        int end = day;
        for (DisruptionEvent e : events)
            if (e.type() == DisruptionType.SUPPLIER_OUTAGE && e.targetSupplier() == supplier
                    && e.activeOn(day)) end = Math.max(end, e.endDay());
        return end;
    }
    public double leadTimeSpikeDays(int day) {
        double extra = 0.0;
        for (DisruptionEvent e : events)
            if (e.type() == DisruptionType.LEAD_TIME_SPIKE && e.activeOn(day)) extra += e.severity();
        return extra;
    }
    public boolean hasDisruption() { return !events.isEmpty(); }
    public int firstStartDay() {
        return events.stream().mapToInt(DisruptionEvent::startDay).min().orElse(-1);
    }
    public int lastEndDay() {
        return events.stream().mapToInt(DisruptionEvent::endDay).max().orElse(-1);
    }
}
