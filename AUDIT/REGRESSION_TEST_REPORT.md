# PayRakhsa — Regression Test Report

**Status:** Baseline defined; execution pending.

## Known current regression risks
- Model unavailable may be scored as low fraud probability.
- UPI authority lookalikes may pass the prefix check.
- Demo history is inserted automatically on first startup.
- Hardcoded dashboard counters can appear as real outcomes.
- Manual call and screen-share toggles can be mistaken for system protections.

## Required regression gates
- No technical failure may produce SAFE.
- Exact UPI scheme and authority required.
- Duplicate critical parameters and invalid amounts rejected.
- First-run local history is empty.
- No fabricated scam-blocked or money-saved totals.
- No automatic protection claim for simulated controls.
- All existing valid scan and language-alert workflows remain functional.

## Execution record
No regression tests were executed for this audit. Record commit SHA, command, environment, result, and log for each future run.