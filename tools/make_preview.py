#!/usr/bin/env python3
"""Build assets/preview.png from the REAL demo CSVs in examples/outputs/.

Run the demo first:  ./build.sh demo examples/outputs
Then:                python3 tools/make_preview.py
"""
import csv
import os

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

ROOT = os.path.join(os.path.dirname(__file__), "..")
OUT = os.path.join(ROOT, "examples", "outputs")
COLORS = {"baseline": "#2563eb", "disruption": "#dc2626", "mitigated": "#16a34a"}
SCENARIOS = ["baseline", "disruption", "mitigated"]


def read_daily(name):
    with open(os.path.join(OUT, f"daily_{name}.csv")) as fh:
        rows = list(csv.DictReader(fh))
    return {k: [float(r[k]) for r in rows] for k in rows[0]}


def rolling(values, window=7):
    out = []
    for i in range(len(values)):
        lo = max(0, i - window + 1)
        out.append(sum(values[lo:i + 1]) / (i + 1 - lo))
    return out


def main():
    daily = {name: read_daily(name) for name in SCENARIOS}
    with open(os.path.join(OUT, "summary.csv")) as fh:
        summary = {r["scenario"]: r for r in csv.DictReader(fh)}

    fig, axes = plt.subplots(2, 2, figsize=(13, 8))
    fig.suptitle("Supply Chain Resilience Simulator — baseline vs disruption vs mitigated\n"
                 "(Monte Carlo mean, 50 replications x 180 days, seed 42)",
                 fontsize=13, fontweight="bold")

    ax = axes[0][0]
    for name in SCENARIOS:
        d = daily[name]
        total_inv = [r + c for r, c in zip(d["retailer_inventory"], d["dc_inventory"])]
        ax.plot(d["day"], total_inv, color=COLORS[name], lw=1.8, label=name)
    ax.axvspan(60, 81, color="#dc2626", alpha=0.08)
    ax.annotate("supplier outage\n(days 60-81)", xy=(70, ax.get_ylim()[1] * 0.92),
                ha="center", fontsize=8, color="#991b1b")
    ax.set_xlabel("day"); ax.set_ylabel("total inventory (units)")
    ax.set_title("Network inventory over time"); ax.legend(fontsize=9); ax.grid(alpha=0.3)

    ax = axes[0][1]
    for name in SCENARIOS:
        d = daily[name]
        fill7 = rolling([f / max(dem, 1e-9) for f, dem in zip(d["fulfilled"], d["demand"])])
        ax.plot(d["day"], [100 * v for v in fill7], color=COLORS[name], lw=1.8, label=name)
    ax.axhline(95, color="gray", ls="--", lw=1)
    ax.axvspan(60, 81, color="#dc2626", alpha=0.08)
    ax.set_xlabel("day"); ax.set_ylabel("7-day fill rate (%)")
    ax.set_title("Service level (7-day rolling fill rate)"); ax.legend(fontsize=9); ax.grid(alpha=0.3)

    ax = axes[1][0]
    fills = [100 * float(summary[n]["fill_rate"]) for n in SCENARIOS]
    bars = ax.bar(SCENARIOS, fills, color=[COLORS[n] for n in SCENARIOS])
    ax.set_ylabel("overall fill rate (%)"); ax.set_title("Overall fill rate by scenario")
    ax.set_ylim(min(fills) - 4, 101.2); ax.grid(axis="y", alpha=0.3)
    for bar, v in zip(bars, fills):
        ax.annotate(f"{v:.2f}%", (bar.get_x() + bar.get_width() / 2, v),
                    ha="center", va="bottom", fontsize=10, fontweight="bold")

    ax = axes[1][1]
    parts = [("holding_cost", "#93c5fd"), ("ordering_cost", "#fbbf24"),
             ("shortage_cost", "#f87171"), ("expedite_cost", "#34d399")]
    bottom = [0.0] * len(SCENARIOS)
    for key, color in parts:
        vals = [float(summary[n][key]) for n in SCENARIOS]
        ax.bar(SCENARIOS, vals, bottom=bottom, color=color, label=key.replace("_cost", ""))
        bottom = [b + v for b, v in zip(bottom, vals)]
    for i, n in enumerate(SCENARIOS):
        ax.annotate(f"{float(summary[n]['total_cost']):,.0f}", (i, bottom[i]),
                    ha="center", va="bottom", fontsize=10, fontweight="bold")
    ax.set_ylim(0, max(bottom) * 1.12)
    ax.set_ylabel("total cost (currency units)"); ax.set_title("Cost breakdown by scenario")
    ax.legend(fontsize=9); ax.grid(axis="y", alpha=0.3)

    fig.tight_layout(rect=[0, 0, 1, 0.93])
    os.makedirs(os.path.join(ROOT, "assets"), exist_ok=True)
    path = os.path.join(ROOT, "assets", "preview.png")
    fig.savefig(path, dpi=140)
    print("wrote", path)
    for n in SCENARIOS:
        s = summary[n]
        print(n, "fill", s["fill_rate"], "total_cost", s["total_cost"],
              "recovery_days", s["recovery_days"])


if __name__ == "__main__":
    main()
