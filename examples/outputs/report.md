# Supply Chain Resilience — Scenario Comparison

Monte Carlo means over 50 replications x 180 days (seeded, reproducible).

| Scenario | Fill rate | Stockout days | Total cost | Holding | Ordering | Shortage | Expedite | Bullwhip (retailer/DC) | Recovery days |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| baseline | 99.98% | 1.0 | 24871.01 | 3225.59 | 21600.00 | 45.42 | 0.00 | 1.00 / 1.00 | 0.0 |
| disruption | 87.61% | 24.4 | 52592.47 | 2821.84 | 20069.60 | 29701.03 | 0.00 | 2.96 / 2.96 | 37.6 |
| mitigated | 99.83% | 2.6 | 37978.12 | 5515.12 | 21598.80 | 410.70 | 10453.50 | 0.96 / 0.96 | 22.3 |

## How to read this

- **Fill rate** is fulfilled / demanded units at retailers (lost-sales model).
- **Bullwhip ratio** above 1 means upstream order variance exceeds demand variance.
- **Recovery days** counts from disruption start until the trailing 7-day fill rate returns to >= 95%.
- Costs are in scenario currency units; compare scenarios, not absolute values.
