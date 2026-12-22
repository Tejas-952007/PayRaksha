# PayRakhsa — Test Strategy

## Scope
Test the standalone Android consumer workflow from QR input through parsing, risk assessment, explanation, local history, and optional UPI handoff. Tests must verify failure-safe behaviour.

## Test layers
1. Pure Kotlin unit tests: parser, validators, rule engine, feature extractor, score aggregation.
2. Adapter tests: TFLite model load, inference, malformed model, unavailable asset, runtime exception.
3. Data tests: Room empty state, explicit local-save action, anomaly calculations, database migration.
4. UI/instrumentation tests: permission denial, camera unavailable, loading/error states, language selection, risk-state messaging.
5. Device tests: airplane mode, camera lifecycle, audio playback, screen sizes, accessibility, app restart.
6. Security/adversarial tests: malformed URI, duplicate parameters, encoded delimiters, oversized input, look-alike VPA, unknown handle, extreme amount, QR image variations.

## Minimum regression cases
- Exact valid `upi://pay` authority accepted.
- Prefix lookalike such as `upi://payment` rejected.
- Non-UPI scheme rejected.
- Missing/empty/invalid VPA rejected.
- Multiple `pa` or `am` parameters rejected as ambiguous.
- Invalid percent encoding rejected safely.
- Negative, NaN, infinite, malformed, and out-of-range amounts rejected.
- Model unavailable produces ANALYSIS_FAILED or UNKNOWN, never SAFE.
- Model inference exception produces ANALYSIS_FAILED or UNKNOWN.
- Fresh database is empty; no demo history is seeded.
- User save action creates a local record clearly labelled as user-saved.
- No hardcoded fraud-blocked or money-saved values appear.
- Call and screen-share UI does not claim automatic detection when not implemented.
- Scanner lifecycle closes ImageProxy on all success/failure paths.
- Camera permission denied and camera unavailable show actionable UI.
- Airplane-mode scan and bundled audio tested on physical devices.

## Evidence requirements
For each test, record ID, environment, command/steps, expected result, actual result, pass/fail/blocked, and evidence link or log excerpt. Never mark device-only tests as passed without a device run.

## Baseline status
The repository currently contains one unit-test source file with six tests. This audit has not executed Gradle tests or a build. All new test outcomes must be recorded only after execution.