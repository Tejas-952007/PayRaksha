# PayRakhsa — Security Remediation Report

**Status:** Initial audit completed; remediation not yet implemented or dynamically verified.

## Confirmed source-level issues
- Critical: model initialization failure maps to zero fraud probability.
- Critical: risk domain has no UNKNOWN or ANALYSIS_FAILED status.
- High: URI parser accepts a broad prefix rather than exact UPI scheme/authority.
- High: manual call simulation is presented as a call monitor.
- High: screen-share Boolean toggle is presented as a protection feature.
- High: fabricated local demo transactions and hardcoded dashboard outcome counters can mislead users.
- High: synthetic model metrics are not real-world validation.
- Medium: QR sticker edge heuristic is not independently validated.

## Remediation order
1. Fail-safe assessment state and typed inference result.
2. Strict parser and amount/VPA validation.
3. Remove misleading simulations, seeded history, and counters.
4. Reword identity, verification, sticker detection, and offline claims.
5. Expand adversarial tests and CI.
6. Perform device security and privacy review.

## Not yet performed
No penetration test, MASVS assessment, APK reverse engineering, dynamic instrumentation, network capture, device QA, or production signing review was performed. No security certification is claimed.

## Acceptance
Each issue must be linked to a code change, regression test, executed evidence, and reviewer sign-off before closure.