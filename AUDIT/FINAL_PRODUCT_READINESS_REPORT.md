# PayRakhsa — Product Readiness Report

## Decision
**Current status: Prototype — NOT production-ready.**

## Product identity and scope
- Product: PayRakhsa
- Scope: Standalone Android consumer security assistant
- Primary job: Explain observable UPI QR/payment-link risk indicators before the user independently proceeds to a payment app.
- Not a bank, wallet, payment processor, payee identity verification service, or guarantee against fraud.

## What exists
- Android/Kotlin + Jetpack Compose application.
- CameraX and ML Kit QR scanning.
- UPI payload parser and deterministic rule engine.
- Bundled TFLite model asset.
- Room local history and heuristic anomaly detector.
- Regional bundled audio alert assets.
- Six parser/rule/feature unit tests in one test source file.

## Release blockers
1. ML model load/inference failure must not become a safe-looking zero score.
2. Add UNKNOWN and ANALYSIS_FAILED outcomes.
3. Strictly validate UPI URI scheme, authority, VPA, amount, and duplicate critical parameters.
4. Remove auto-seeded demo transactions from consumer mode.
5. Remove hardcoded fraud-blocked and money-saved counters.
6. Remove or accurately relabel simulated call and screen-share controls.
7. Correct synthetic metric, sticker detection, verified-payee, and payment-verification claims.
8. Add and execute regression tests, build verification, and device QA.

## What remains incomplete
- No source changes to app behaviour have been made by this audit.
- No Gradle build or test execution has been performed.
- No physical-device, airplane-mode, camera, audio, accessibility, or permission testing has been performed.
- No penetration test or independent model evaluation has been performed.
- No release signing or production distribution review has been performed.

## Readiness by dimension
| Dimension | Assessment |
|---|---|
| Product scope clarity | Defined in this audit |
| Core Android prototype | Present in source |
| Risk assessment reliability | Not production-validated |
| ML credibility | Synthetic-only evidence |
| Security assurance | Initial static review only |
| QA coverage | Insufficient |
| Customer trust and claim integrity | Requires remediation |
| Release readiness | Not ready |

## Release decision
Do not publish or market PayRakhsa as a production-grade fraud prevention firewall. A hardened MVP may be considered only after P0 remediation and successful tests. Production status requires independent representative evaluation, security review, supported-device validation, release controls, and documented ownership.

## Audit limitation
This report is based on repository source inspection at baseline commit `4e805dfbcd51664a365c938e31af3f4bfab5d0c4`. It does not claim runtime verification.