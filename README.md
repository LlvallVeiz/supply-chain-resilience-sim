# Supply Chain Resilience Simulator

A Monte Carlo supply-chain resilience simulator in **Java 21 with zero
external dependencies**: a multi-echelon network (suppliers → distribution
centers → retailers) with stochastic demand, variable lead times, textbook
inventory policies (safety stock, reorder point, order-up-to), disruption
events (supplier outage, lead-time spike, demand surge), and mitigation
levers (dual sourcing, extra safety stock, expedited shipping) — so you can
quantify what a disruption costs and what resilience is worth before paying
for it.

![preview](assets/preview.png)

*Preview generated from the real demo run below (`tools/make_preview.py`
reads `examples/outputs/*.csv`): inventory and 7-day fill rate collapse
under disruption and hold under mitigation; cost bars match the table.*

## The problem

Safety stock, second suppliers and expedited freight all cost money every
normal day and only pay back on the bad days. This simulator makes that
trade-off measurable: run the same network — with the same seeded demand
and lead-time randomness — under baseline, disruption, and mitigated
configurations, and compare fill rate, stockout days, cost breakdown,
bullwhip ratio and time-to-recover.

## Headline results (real run, seed 42, 50 replications × 180 days)

Network: 2 suppliers → 2 DCs → 4 retailers, demand Normal(40, 10)/day per
retailer, 95% cycle service level, order-up-to policy. Disruption: 90%
primary-supplier outage days 60–81, +50% demand surge days 65–79, +4-day
lead-time spike. Mitigation: dual sourcing (50% secondary), 1.8× safety
stock, expedited shipping (−2 lead days).

| Scenario | Fill rate | Stockout days | Total cost | Bullwhip (DC) | Recovery days |
|---|---:|---:|---:|---:|---:|
| baseline | 99.98% | 1.0 | 24,871.01 | 1.00 | 0.0 |
| disruption | 87.61% | 24.4 | 52,592.47 | 2.96 | 37.6 |
| mitigated | 99.83% | 2.6 | 37,978.12 | 0.96 | 22.3 |

Reading: the disruption destroys service (fill rate 99.98% → 87.61%,
shortage cost 45 → 29,701) and triples order-variance amplification
(bullwhip 1.00 → 2.96). Mitigation restores fill rate to 99.83% and cuts
recovery time from 37.6 to 22.3 days; it costs 13,107 more than baseline
(mostly the 10,454 expedite premium and higher holding) but saves 14,614
versus absorbing the disruption unmitigated. Resilience is an insurance
premium with a measurable payout — not free, and here, worth it.

Note fill rate (units fulfilled) exceeds the 95% cycle service level
(probability of no stockout in a cycle) by construction; they measure
different things.

## What's inside

- **Network simulation** — daily discrete-time loop: arrivals, DC backlog
  shipment, retailer demand (lost sales), retailer review, DC review,
  holding cost. Units are conserved exactly (asserted in tests:
  `initial + supplierShipped = onHand + inTransit + fulfilled`).
- **Inventory policies** — safety stock from combined demand + lead-time
  variability, `SS = z · sqrt(L·σd² + dbar²·σL²)`; reorder-point (s, Q) and
  order-up-to (S) policies per echelon; inverse-Normal z implemented from
  scratch (Acklam + Newton refinement, ~1e-7 accurate).
- **Disruptions** — supplier outage (lost fraction delayed until outage end
  if single-sourced, rerouted if dual-sourced), lead-time spike, demand
  surge; each with start, duration, severity, target supplier.
- **Mitigation levers** — dual sourcing share, safety-stock multiplier,
  expedited shipping lead-time reduction at a per-unit premium.
- **Metrics** — fill rate/service level, stockout days, holding + ordering +
  shortage + expedite cost, bullwhip ratio per echelon
  (Var(orders)/Var(demand)), time-to-recover (trailing 7-day fill ≥ 95%).
- **Monte Carlo** — seeded replications with common random numbers across
  scenarios, so differences are attributable to policy, not luck.
- **I/O** — `.properties` scenario files (unknown keys rejected), CSV
  summary + daily series, Markdown comparison report, CLI with
  `demo / run / compare / validate / hand-check`.

## Run it

Requires a JDK 21 (`JAVA_HOME` respected; falls back to
`~/workspace/toolchains/jdk-21`, then `PATH`). No downloads, no build tool.

```bash
./build.sh test                                  # 8 suites, plain-main harness
./build.sh demo examples/outputs                 # baseline vs disruption vs mitigated
./build.sh compare examples/outputs \
  examples/baseline.properties \
  examples/disruption.properties \
  examples/mitigated.properties                  # same trio from config files
./build.sh run examples/disruption.properties    # one scenario
./build.sh validate examples/mitigated.properties
./build.sh hand-check                            # pocket-calculator policy maths
python3 tools/make_preview.py                    # rebuild assets/preview.png from CSVs
```

`hand-check` prints: z(0.95) = 1.644853, σ demand-in-lead-time = 64.0312,
safety stock = 105.3220, reorder point = 305.3220, order-up-to = 345.3220
(for dbar=40, σd=10, L=5, σL=1.5) — the same numbers asserted in tests.

## Architecture

```
src/main/java/com/llvallveiz/supplychain/
  model/    ScenarioConfig, DisruptionEvent, MitigationConfig, profiles
  policy/   SafetyStockCalculator, reorder-point / order-up-to policies
  sim/      NetworkSimulator, MonteCarloRunner, DisruptionEngine, samplers
  metrics/  fill rate, costs, BullwhipCalculator, RecoveryAnalyzer
  io/       ScenarioLoader, CsvExporter, MarkdownReportWriter, validator
  cli/      Main, DemoScenarios, CliOptions
src/test/java/...   hand-computed, deterministic-trace, conservation,
                    disruption/mitigation, metrics, loader and export tests
examples/           baseline / disruption / mitigated .properties + outputs
docs/               RESEARCH.md (literature), DESIGN.md, SCENARIOS.md
tools/              make_preview.py (matplotlib, reads real CSVs)
```

## Design decisions

- **Common random numbers**: replication *i* of every scenario uses seed
  `42 + i`, so scenario deltas are causal, not sampling noise.
- **Lost sales at retailers, queued backlog at DCs**: fill rate keeps its
  standard meaning while upstream orders persist until served.
- **Continuous units**: exact hand-traces and transparent maths; case-pack
  rounding would add noise without changing policy conclusions here.
- **Daily order-up-to pass-through**: with daily review at both echelons,
  retailer and DC order variance track each other (bullwhip ≈ 1 in
  baseline); batching via the reorder-point policy is where amplification
  appears in normal times. The disruption bullwhip (2.96) comes from the
  backlog-clearing order surge after the outage.
- **Zero dependencies, plain-main tests**: builds anywhere a JDK 21 exists.

## Limitations

- Single product, no capacity constraints at DCs/suppliers (outage is a
  fractional loss, not a capacity queue), no perishability, no pricing or
  demand substitution, Normal demand/lead times only.
- Costs are scenario currency units for comparison, not calibrated to a
  real network; mitigation levers are always-on, not triggered policies.
- Retailers are assigned to DCs round-robin; no transshipment between DCs.

## Skills

Java 21 · Monte Carlo simulation · discrete-event / discrete-time modeling ·
inventory theory (safety stock, reorder point, order-up-to) · supply chain
risk & resilience analysis · bullwhip effect measurement · scenario
modeling · statistical modeling (Normal demand/lead time, inverse CDF) ·
CSV/Markdown reporting · Python + matplotlib data visualization ·
test design (hand-computed oracles, conservation invariants)

Built by [Muhammad Rivaldy Pratama](https://github.com/LlvallVeiz) (LlvallVeiz).

## License

MIT — see [LICENSE](LICENSE).
