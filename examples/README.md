# Examples

Three seeded scenarios (identical demand/lead-time randomness streams via
common seed 42, so differences come from the disruption and mitigation,
not from luck):

| File | Story |
|---|---|
| `baseline.properties` | Normal operations, 95% cycle service level |
| `disruption.properties` | Day 60: 90% primary-supplier outage for 21 days, +50% demand surge for 14 days, +4-day lead-time spike |
| `mitigated.properties` | Same disruption + dual sourcing (50% secondary), 1.8x safety stock, expedited shipping (-2 days) |

Run them with:

```bash
./build.sh demo examples/outputs
# or, from the config files themselves:
./build.sh compare examples/outputs examples/baseline.properties examples/disruption.properties examples/mitigated.properties
```

Outputs land in `examples/outputs/`: `summary.csv`, one
`daily_<scenario>.csv` per scenario, and `report.md`.
