# PayRakhsa — Product Remediation Roadmap

## P0 — Safety and trust blockers
1. Introduce typed ML inference outcomes; eliminate fail-open zero score.
2. Add UNKNOWN and ANALYSIS_FAILED assessment states and propagate them through UI.
3. Harden UPI URI parsing: exact scheme/authority, strict decoding, duplicate critical keys, VPA validation, amount validation.
4. Remove auto-seeded demo transactions from consumer startup.
5. Remove hardcoded scams-blocked and money-saved counters.
6. Correct wording that implies payment, identity, or bank verification.

**Exit criteria:** failure injection cannot result in SAFE; parser adversarial tests pass; fresh install contains no fabricated history or metrics.

## P1 — Feature integrity and testability
1. Remove or clearly mark Call Monitor as a manual demo simulation.
2. Remove or rename the screen-share guard toggle; do not claim OS-level protection.
3. Reframe QR tamper feature as experimental visual heuristic until evaluated.
4. Review rule weights and unknown-handle false-positive behaviour.
5. Verify consistency of Kotlin and Python feature extraction.
6. Add tests for parser, rule engine, ML adapter, anomaly detector, and risk analyzer.
7. Add CI workflow for Gradle unit tests and debug build.

**Exit criteria:** feature labels match actual implementation; regression suite covers failure paths; CI evidence exists.

## P2 — Product polish and release hygiene
1. Align README, SPEC, package metadata, app label, theme, database naming, and screenshots with PayRakhsa.
2. Review accessibility, regional translations, and warning comprehension.
3. Add measured performance report across representative devices.
4. Add privacy/data handling and limitations documentation.
5. Add release signing, versioning, dependency review, and release checklist.
6. Evaluate encrypted local storage only after defining the threat model and migration strategy.

## Release stages
- **Current:** Prototype (static audit found critical safety/trust gaps).
- **After P0:** Hardened functional MVP candidate, pending execution and device QA.
- **After P1/P2 and device validation:** Beta candidate.
- **Production:** Not a target label until representative validation, security review, release controls, and operational ownership exist.

## Execution policy
Fix one safety-critical layer at a time. Add regression tests before changing dependent UI. Keep a record of exact commit, command, environment, and output for every claimed test result.