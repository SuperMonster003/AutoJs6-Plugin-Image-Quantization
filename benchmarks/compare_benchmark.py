#!/usr/bin/env python3
"""Compare the opt-in Android benchmark report with the committed v4 baseline."""

from __future__ import annotations

import argparse
import json
import os
import sys
from pathlib import Path


def load_report(path: Path) -> dict:
    with path.open("r", encoding="utf-8") as stream:
        report = json.load(stream)
    if report.get("schemaVersion") != 1:
        raise ValueError(f"{path}: unsupported schemaVersion")
    cases = report.get("cases")
    if not isinstance(cases, list) or not cases:
        raise ValueError(f"{path}: cases must be a non-empty array")
    return report


def percent_change(current: int, baseline: int) -> float:
    if baseline <= 0:
        raise ValueError("baseline metrics must be positive")
    return (current - baseline) * 100.0 / baseline


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("baseline", type=Path)
    parser.add_argument("current", type=Path)
    parser.add_argument(
        "--strict",
        action="store_true",
        help="return a failing status when a significant regression is found",
    )
    args = parser.parse_args()

    baseline = load_report(args.baseline)
    current = load_report(args.current)
    thresholds = baseline.get("thresholds", {})
    duration_threshold = float(thresholds.get("durationRegressionPercent", 35))
    memory_threshold = float(thresholds.get("memoryRegressionPercent", 10))

    baseline_cases = {case["id"]: case for case in baseline["cases"]}
    current_cases = {case["id"]: case for case in current["cases"]}
    if baseline_cases.keys() != current_cases.keys():
        missing = sorted(baseline_cases.keys() - current_cases.keys())
        unexpected = sorted(current_cases.keys() - baseline_cases.keys())
        raise ValueError(f"benchmark matrix mismatch: missing={missing}, unexpected={unexpected}")

    rows = []
    regressions = []
    for case_id, expected in baseline_cases.items():
        actual = current_cases[case_id]
        for key in ("width", "height", "speed", "maxColors"):
            if actual.get(key) != expected.get(key):
                raise ValueError(f"{case_id}: configuration field {key} changed")
        duration_change = percent_change(
            int(actual["medianDurationMs"]),
            int(expected["medianDurationMs"]),
        )
        memory_change = percent_change(
            int(actual["peakWorkingMemoryBytes"]),
            int(expected["peakWorkingMemoryBytes"]),
        )
        flags = []
        if duration_change > duration_threshold:
            flags.append("time")
        if memory_change > memory_threshold:
            flags.append("memory")
        if flags:
            message = (
                f"{case_id}: significant {', '.join(flags)} regression "
                f"(time {duration_change:+.1f}%, memory {memory_change:+.1f}%)"
            )
            regressions.append(message)
            print(f"::warning title=Image Quantization benchmark regression::{message}")
        rows.append(
            "| {id} | {base_time} | {time} | {time_delta:+.1f}% | "
            "{base_mem} | {mem} | {mem_delta:+.1f}% | {status} |".format(
                id=case_id,
                base_time=expected["medianDurationMs"],
                time=actual["medianDurationMs"],
                time_delta=duration_change,
                base_mem=expected["peakWorkingMemoryBytes"],
                mem=actual["peakWorkingMemoryBytes"],
                mem_delta=memory_change,
                status="⚠️" if flags else "OK",
            )
        )

    summary = [
        "## Image Quantization v4 benchmark",
        "",
        f"Reference: `{baseline.get('environment', {})}`",
        f"Current: `{current.get('environment', {})}`",
        "",
        f"Warning thresholds: time +{duration_threshold:g}%, memory +{memory_threshold:g}%.",
        "",
        "| Case | Baseline ms | Current ms | Δ time | Baseline peak B | Current peak B | Δ memory | Status |",
        "|---|---:|---:|---:|---:|---:|---:|:---:|",
        *rows,
        "",
    ]
    if regressions:
        summary.extend(["Significant regressions:", "", *[f"- {item}" for item in regressions], ""])
    else:
        summary.extend(["No significant regression detected.", ""])
    rendered = "\n".join(summary)
    print(rendered)

    summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_path:
        with Path(summary_path).open("a", encoding="utf-8") as stream:
            stream.write(rendered)

    return 1 if regressions and args.strict else 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (KeyError, TypeError, ValueError, json.JSONDecodeError) as error:
        print(f"benchmark comparison failed: {error}", file=sys.stderr)
        raise SystemExit(2)
