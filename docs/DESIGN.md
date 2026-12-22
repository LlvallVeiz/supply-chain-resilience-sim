# Design

## Architecture

```
model/    ScenarioConfig, DisruptionEvent, MitigationConfig, profiles, DailyRecord
policy/   SafetyStockCalculator, InventoryPolicy (reorder-point / order-up-to)
sim/      NetworkSimulator, MonteCarloRunner, DisruptionEngine, samplers
metrics/  MetricsCalculator, BullwhipCalculator, RecoveryAnalyzer, CostBreakdown
io/       ScenarioLoader (.properties), CsvExporter, MarkdownReportWriter, ConfigValidator
cli/      Main (demo/run/compare/validate/hand-check), DemoScenarios, CliOptions
```

Java 21, zero external dependencies. Tests use a plain-main harness
(`TestMain`) so the project builds anywhere a JDK exists — no downloads.

## Daily simulation loop (per replication)

1. **Arrivals** — shipments due today enter on-hand inventory.
2. **Backlog shipment** — DCs ship what they owe retailers from earlier orders.
3. **Demand** — each retailer draws Normal(mean, sd) demand (truncated at 0,
   scaled by any active surge); unmet demand is lost sales and charged the
   shortage cost.
4. **Retailer review** — inventory position (on-hand + pipeline + owed
   backlog) vs policy; orders become DC backlog and ship immediately if the
   DC has stock, arriving after the sampled retailer lead time.
5. **DC review** — position (on-hand + pipeline − backlog owed) vs policy;
   orders split across suppliers (dual sourcing), subject to outage loss,
   lead-time spikes and expedited lead-time reduction.
6. **Costs + record** — holding on end-of-day inventory; daily aggregates
   recorded for metrics, bullwhip series and CSV export.

## Key decisions

- **Continuous units.** Demand/inventory are doubles, not integer cases.
  This keeps hand-traces exact and the maths transparent; rounding to cases
  would add noise without changing policy conclusions at this scale.
- **Lost sales, not retailer backorders.** Fill rate then has its standard
  meaning; DC-to-retailer backlog *is* queued, because retailers keep
  ordering until served.
- **Common random numbers.** Replication `i` of every scenario uses seed
  `baseSeed + i`, so baseline/disruption/mitigated face identical random
  streams and differences are attributable.
- **Outage model.** The lost fraction of a single-sourced order ships only
  after the outage ends (plus lead time); with dual sourcing it reroutes to
  the secondary supplier immediately. That asymmetry is the point of the
  lever — and its cost shows up as holding/expedite spend in normal times.
- **Auto initial inventory** = order-up-to level per node, so runs start in
  steady state instead of with an artificial stockout/ramp.
- **Conservation invariant.** `initial + supplierShipped = onHand +
  inTransit + fulfilled` is asserted in tests for every replication.

## Hand-check numbers

`./build.sh hand-check` prints, for dbar=40, sd_d=10, L=5, sd_L=1.5,
service level 95%: z = 1.644854, sigma_LTD = sqrt(4100) ≈ 64.0312,
safety stock ≈ 105.31, reorder point ≈ 305.31, order-up-to (R=1) ≈ 345.31.
The same numbers are asserted in `SafetyStockTest`.
