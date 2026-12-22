# PayRakhsa — Product Forensic Audit

**Audit baseline:** `main` at `4e805dfbcd51664a365c938e31af3f4bfab5d0c4`  
**Scope:** Static source and repository inspection. No APK execution, physical-device testing, or local Gradle build was performed during this audit.  
**Product identity:** PayRakhsa  
**Product scope:** Standalone Android consumer security assistant.

## Executive assessment

The repository contains a functional-looking Android prototype with CameraX/ML Kit QR scanning, UPI parsing, rule-based risk signals, a small on-device TFLite model, local Room history, and bundled audio assets. It is **not demonstrated to be production-ready**. The most important issues concern fail-open ML behaviour, insufficient UPI URI validation, simulated safety controls, seeded demo history, misleading counters, and unsupported performance/effectiveness claims.

## Findings

### PR-001 — ML inference failure can look safe
- **Severity:** Critical / release blocker
- **Evidence:** `app/src/main/java/com/iqoohack/kavachpay/ml/TfliteFraudDetector.kt`, `predictFraudProbability()` returns `0f` when `interpreter == null`.
- **Actual behaviour:** Model initialization failure is converted to a zero fraud probability. The analyzer can therefore blend a technical failure as a low-risk model result.
- **Customer impact:** A user may receive unjustified reassurance when the model is unavailable.
- **Required fix:** Return a typed inference result (Success / Unavailable / Failed); propagate UNKNOWN or ANALYSIS_FAILED into the risk result; never map failure to zero risk.
- **Verification:** Unit tests for missing asset, invalid model, inference exception, and normal inference.

### PR-002 — UPI URI prefix validation is not strict
- **Severity:** High
- **Evidence:** `domain/UpiParser.kt`, `isUpiUri()` uses `startsWith("upi://pay")`.
- **Actual behaviour:** Prefix lookalikes such as `upi://payment?... ` can pass the initial check even though the URI authority is not exactly `pay`.
- **Customer impact:** Unexpected URI structures can enter the UPI parsing and risk pipeline.
- **Required fix:** Parse with a URI parser and require exact scheme `upi` and exact authority `pay`; validate required fields, duplicate critical parameters, amount syntax/range, and malformed percent encoding. Reject ambiguous payloads.
- **Verification:** Tests for authority lookalikes, user-info/port/fragment, duplicate keys, invalid encoding, invalid amount, empty VPA, and boundary cases.

### PR-003 — Call Monitor is a simulation, not call detection
- **Severity:** High
- **Evidence:** `ui/MainViewModel.kt`, `toggleActiveCallSimulation()` only flips a MutableStateFlow Boolean; `MainActivity.kt` exposes it as Call Monitor.
- **Actual behaviour:** No OS call-state monitoring implementation or call-state permission is present in the manifest.
- **Customer impact:** UI can imply active call protection that is not actually operating.
- **Required fix:** For this standalone MVP, remove or clearly label this as a manual demo control. Do not claim automatic call detection unless a supported, permissioned implementation is added and tested.
- **Verification:** UI copy review and device tests if automatic detection is later implemented.

### PR-004 — Screen-share guard is a UI toggle only
- **Severity:** High
- **Evidence:** `MainActivity.kt` stores `screenShareGuard` with Compose `remember { mutableStateOf(true) }` and toggles the Boolean.
- **Actual behaviour:** No OS-level screen capture or screen-sharing detection is shown by this code path.
- **Customer impact:** The label can create false confidence about protection.
- **Required fix:** Remove the protection claim or rename as a preference/demo indicator. If using supported Android screenshot protections, describe their actual scope and limitations.
- **Verification:** Inspect actual platform integration and test supported capture scenarios.

### PR-005 — Demo transactions are inserted into user history
- **Severity:** High
- **Evidence:** `data/TxnAnomalyDetector.kt`, `seedDemoHistoryIfEmpty()`; called from `MainViewModel.init`.
- **Actual behaviour:** Four sample payees/transactions are inserted automatically when the database is empty.
- **Customer impact:** Users may mistake sample records for their own payment history; anomaly scores are influenced by fabricated history.
- **Required fix:** Remove automatic demo seeding from consumer builds. If demo mode is retained, isolate it and visibly label it.
- **Verification:** Fresh-install database test must start empty; demo mode must be explicit.

### PR-006 — Dashboard counters are hardcoded
- **Severity:** High
- **Evidence:** `MainActivity.kt` initializes `scamsBlockedCount = 14` and `amountSavedTotal = 42500`.
- **Actual behaviour:** These values are UI state, not evidence-backed persistent outcomes.
- **Customer impact:** The application appears to report real fraud prevention and money saved without verified events.
- **Required fix:** Remove these counters from the consumer dashboard or show clearly labelled demo values only. Never infer money saved from a warning.
- **Verification:** Fresh install and persistence tests; no fabricated financial outcome displayed.

### PR-007 — Payment logging is not payment verification
- **Severity:** High
- **Evidence:** `MainViewModel.logSimulatedPayment()` inserts a local `TxnEntity`; there is no bank/payment-provider confirmation path.
- **Actual behaviour:** A local record is created after user action; it cannot establish that a UPI payment succeeded.
- **Customer impact:** Payment history can be misinterpreted as verified transaction history.
- **Required fix:** Label this action and record as a local user-entered/demo record, or rename it to “Save to local history”. Do not use “paid”, “verified”, or “confirmed” without a trusted source.
- **Verification:** UI copy and data model semantics review.

### PR-008 — QR sticker detection claim is not validated
- **Severity:** High
- **Evidence:** `ml/QrTamperDetector.kt` samples horizontal luma differences above and below a QR bounding box; no benchmark or detector test suite exists in the repository tree.
- **Actual behaviour:** This is a heuristic edge-contrast check, not demonstrated sticker replacement detection.
- **Customer impact:** False positives/negatives may cause incorrect trust decisions.
- **Required fix:** Describe it as an experimental visual edge heuristic; do not claim reliable sticker-swap detection or a guaranteed <3 ms runtime until measured.
- **Verification:** Build a labelled dataset and report precision/recall, false-positive rate, false-negative rate, and latency across representative devices/lighting.

### PR-009 — Synthetic ML metrics are not real-world fraud performance
- **Severity:** High
- **Evidence:** `ml/train_upi_fraud_model.py` generates synthetic samples and uses a random train/test split; `ml/metrics.json` reports accuracy/precision/recall/F1 = 1.0.
- **Actual behaviour:** Metrics describe a held-out split from the same synthetic generator, not independent real-world UPI traffic.
- **Customer impact:** 100% metrics can be misunderstood as proven fraud-detection accuracy.
- **Required fix:** Label metrics “synthetic benchmark only”; document generator limitations and leakage risks; do not advertise real-world accuracy.
- **Verification:** Reproducible training run, independent test generator, ablation and error analysis. Real-world claims require an appropriately governed, representative evaluation dataset.

### PR-010 — Risk output has no UNKNOWN / ANALYSIS_FAILED state
- **Severity:** Critical / release blocker
- **Evidence:** `domain/Models.kt` defines only SAFE, CAUTION, HIGH; `RiskAnalyzer.kt` always creates a RiskResult and blends rule/ML values.
- **Actual behaviour:** The domain model cannot distinguish insufficient evidence or processing failure from a low-risk outcome.
- **Customer impact:** A failed check can be mistaken for a safe check.
- **Required fix:** Add explicit assessment status and UNKNOWN / ANALYSIS_FAILED outcomes. A SAFE result must mean checks completed, not “no model available”.
- **Verification:** Failure-injection tests through the full analyzer and UI.

### PR-011 — Android namespace and local database retain KavachPay identity
- **Severity:** Medium
- **Evidence:** `app/build.gradle.kts` uses namespace/applicationId `com.iqoohack.kavachpay`; `AppDatabase.kt` uses `kavachpay_local.db`; theme is `Theme.KavachPay`.
- **Actual behaviour:** Public product name is PayRakhsa while internal identifiers retain legacy branding.
- **Customer impact:** Not an immediate safety issue, but creates maintenance and release identity inconsistency.
- **Required fix:** Decide whether package/application ID migration is required before first public release. If changing applicationId, document upgrade/install implications; do not casually rename persisted DB files.
- **Verification:** Build, install/upgrade tests, manifest and resource audit.

### PR-012 — Repository has limited automated test coverage
- **Severity:** High
- **Evidence:** Repository tree contains one unit-test source file, `UpiParserAndRuleEngineTest.kt`, with six tests. No instrumentation/UI test source or CI workflow is present in the inspected tree.
- **Actual behaviour:** Parser/rule happy-path and a few fraud patterns are tested; ML failure, database, camera lifecycle, permission, UI, and adversarial input paths are not covered.
- **Customer impact:** Regressions in safety-critical paths can go undetected.
- **Required fix:** Expand unit and integration tests, add CI build/test workflow, and keep device-only checks explicitly blocked until executed.
- **Verification:** CI logs and reproducible local test reports.

### PR-013 — Offline claim needs dependency and runtime qualification
- **Severity:** Medium
- **Evidence:** Manifest has no INTERNET permission; Gradle includes bundled ML Kit barcode scanning and local TFLite assets. Voice manager also initializes Android TextToSpeech as fallback.
- **Actual behaviour:** The app itself does not request INTERNET permission in the inspected manifest. Runtime voice fallback behaviour can depend on installed Android TTS engine/data.
- **Customer impact:** “100% offline” is too broad unless every feature and fallback is tested without connectivity and external data.
- **Required fix:** Use the narrower claim “No INTERNET permission; core QR/risk processing is designed to run on-device.” Verify voice behaviour in airplane mode on supported devices.
- **Verification:** Airplane-mode tests on multiple supported Android versions.

## Positive foundations
- No INTERNET permission in the inspected manifest.
- CameraX and bundled ML Kit barcode scanning are used for QR capture.
- Parser, rule engine, model inference, local data, and UI have some separation.
- Regional audio assets are bundled in the app.
- Existing tests cover several core parser/rule scenarios.

## Release blockers
1. PR-001 and PR-010: failure-safe risk status.
2. PR-002: strict UPI URI and field validation.
3. PR-005 and PR-006: remove fabricated history and counters.
4. PR-003 and PR-004: remove misleading automatic protection claims.
5. PR-009: correct model metric disclosure.
6. PR-012: add meaningful automated regression coverage.

## Audit limitation
This is a static repository audit. No claim is made that an APK was built, installed, run, penetration-tested, or benchmarked.