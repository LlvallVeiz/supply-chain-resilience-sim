# Scenarios

## Built-in trio (`./build.sh demo`)

Network: 2 suppliers → 2 distribution centers → 4 retailers (round-robin
assignment). Retailer demand Normal(40, 10)/day; retailer lead time
Normal(2, 0.5) days; DC lead time Normal(5, 1.5) days; 95% cycle service
level, order-up-to policy; 180 days × 50 replications, seed 42.

| Scenario | Disruption | Mitigation |
|---|---|---|
| `baseline` | none | none |
| `disruption` | day 60–81: 90% primary-supplier outage; day 65–79: +50% demand surge; day 60–81: +4-day DC lead-time spike | none |
| `mitigated` | same as `disruption` | dual sourcing 50% secondary, 1.8× safety stock, expedited shipping (−2 lead days, per-unit premium) |

## Writing your own

Copy an `examples/*.properties` file and edit. Keys: network size
(`retailerCount`, `dcCount`, `supplierCount`), demand/lead-time profiles,
`serviceLevel`, `policy` (`ORDER_UP_TO` or `REORDER_POINT`), lot sizes,
unit costs, mitigation levers (`dualSourcing`, `secondaryShare`,
`extraSafetyStockFactor`, `expeditedShipping`,
`expediteLeadReductionDays`), and disruptions as
`disruption.N=TYPE:startDay:durationDays:severity[:targetSupplier]` with
`TYPE` in `SUPPLIER_OUTAGE` (severity = lost fraction), `LEAD_TIME_SPIKE`
(severity = extra days), `DEMAND_SURGE` (severity = fractional increase).

Validate before running: `./build.sh validate my-scenario.properties`.
Unknown keys are rejected so typos cannot silently change a run.

## Reading the outputs

- `summary.csv` — one row per scenario: fill rate, stockout days, cost
  breakdown, bullwhip ratios, recovery days/rate, average inventories.
- `daily_<scenario>.csv` — Monte Carlo mean daily series (demand, fulfilled,
  inventories, orders) for plotting.
- `report.md` — the same comparison as a Markdown table with reading notes.
