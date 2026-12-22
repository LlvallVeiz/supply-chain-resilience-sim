# Research notes

This simulator implements textbook multi-echelon inventory theory and
disruption-management concepts from the supply-chain literature. It is a
teaching/analysis model, not a calibrated digital twin of any real network.

## Concepts implemented

- **Safety stock under combined demand + lead-time variability.**
  With mean daily demand `dbar`, demand sd `sigma_d`, mean lead time `L`
  and lead-time sd `sigma_L`, demand during lead time has standard
  deviation `sqrt(L*sigma_d^2 + dbar^2*sigma_L^2)`; safety stock is
  `z(service level)` times that, the reorder point adds `dbar*L`, and the
  order-up-to level adds one review period of demand. This is the standard
  treatment in Chopra & Meindl's *Supply Chain Management* (cycle-service-level
  approach) and Silver, Pyke & Thomas, *Inventory and Production Management
  in Supply Chains*.
- **Bullwhip effect.** Order-variance amplification upstream, measured here
  as `Var(orders)/Var(demand)` per echelon. Lee, Padmanabhan & Whang (1997)
  identified demand-signal processing, rationing, order batching and price
  variation as causes; this model exhibits the batching/forecasting channel
  through periodic review and fixed lots.
- **Disruption risk and mitigation levers.** Supplier outage, lead-time
  spike and demand surge scenarios with dual sourcing, extra safety stock
  and expediting as mitigations follow the risk taxonomy of Chopra & Sodhi
  (2004) and Tang (2006): mitigation costs money in normal times (holding,
  expedite premiums) and pays back only when disruption hits — exactly the
  trade-off the scenario comparison quantifies.
- **Resilience / time-to-recover.** Recovery is measured as time from
  disruption start until service (7-day fill rate) returns to >= 95%,
  in the spirit of the time-to-recover (TTR) metric used in
  Simchi-Levi, Schmidt & Wei (2015) and the ripple-effect / viability
  framing of Ivanov (2020).
- **Monte Carlo with common random numbers.** Scenarios share a base seed
  so differences reflect policy/disruption, not sampling luck; this is
  standard variance-reduction practice in simulation studies.

## References

1. Lee, H. L., Padmanabhan, V., & Whang, S. (1997). "Information Distortion
   in a Supply Chain: The Bullwhip Effect." *Management Science*, 43(4),
   546–558. https://doi.org/10.1287/mnsc.43.4.546
2. Chopra, S., & Sodhi, M. S. (2004). "Managing Risk to Avoid Supply-Chain
   Breakdown." *MIT Sloan Management Review*, 46(1), 53–61.
   https://sloanreview.mit.edu/article/managing-risk-to-avoid-supplychain-breakdown/
3. Tang, C. S. (2006). "Perspectives in Supply Chain Risk Management."
   *International Journal of Production Economics*, 103(2), 451–488.
   https://doi.org/10.1016/j.ijpe.2005.12.006
4. Simchi-Levi, D., Schmidt, W., & Wei, Y. (2015). "From Superstorms to
   Factory Fires: Managing Unpredictable Supply-Chain Disruptions."
   *Harvard Business Review*, 93(1/2), 96–101.
   https://hbr.org/2015/01/from-superstorms-to-factory-fires-managing-unpredictable-supply-chain-disruptions
5. Ivanov, D. (2020). "Predicting the Impacts of Epidemic Outbreaks on
   Global Supply Chains: A Simulation-Based Analysis on the Coronavirus
   Outbreak (COVID-19/SARS-CoV-2) Case." *Transportation Research Part E*,
   136, 101922. https://doi.org/10.1016/j.tre.2020.101922
6. Chopra, S., & Meindl, P. *Supply Chain Management: Strategy, Planning,
   and Operation* (Pearson). Safety-stock / cycle-service-level formulas.
   https://www.pearson.com/en-us/subject-catalog/p/supply-chain-management-strategy-planning-and-operation/P200000003099
