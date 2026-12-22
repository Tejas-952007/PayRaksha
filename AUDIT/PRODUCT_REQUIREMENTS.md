# PayRakhsa — Product Requirements (Consumer MVP)

## Product definition
PayRakhsa is a standalone Android consumer safety assistant that inspects UPI payment QR/deep-link content before the user chooses to open a payment app. It provides explainable risk indicators and local guidance. It is not a bank, payment processor, UPI app, identity-verification service, or guarantee of fraud prevention.

## Target users
- Everyday UPI users who want help understanding QR payment details.
- Regional-language users who benefit from simple Marathi, Hindi, Tamil, and English warnings.
- Users who want core scanning and assessment to work without sending payment data to a server.

## Core user journey
1. User opens PayRakhsa and chooses scan or manual UPI ID check.
2. App captures QR content locally.
3. App validates the URI structure and payment fields.
4. App evaluates deterministic risk signals and, only if available and healthy, optional on-device model output.
5. App shows a clear result with reasons, limitations, and a recommended next step.
6. User independently decides whether to open a compatible payment app.
7. App stores only explicitly user-approved local history, clearly distinguished from bank-confirmed transactions.

## Assessment states
- **SAFE (limited checks):** All configured checks completed and no supported risk indicators were found. Must include “No known indicators detected; this is not a guarantee.”
- **CAUTION:** One or more moderate indicators require the user to verify recipient and amount.
- **HIGH RISK:** Strong indicators were detected; advise not to proceed until independently verified.
- **UNKNOWN:** Input or context is insufficient for a meaningful assessment.
- **ANALYSIS FAILED:** A technical component failed. Never display SAFE in this state.

## Functional requirements
- FR-01: Accept camera-scanned QR content and manual UPI ID input.
- FR-02: Accept only exact supported UPI payment URI structure; reject malformed or ambiguous inputs.
- FR-03: Validate VPA shape, amount format/range, and duplicate critical parameters.
- FR-04: Explain every raised rule signal in the selected supported language.
- FR-05: Distinguish known-handle comparison from verified identity.
- FR-06: Keep core scanning and risk processing on-device.
- FR-07: Show model unavailable/failed state distinctly from model low-risk output.
- FR-08: Do not claim payment completion or bank verification.
- FR-09: Save local history only after explicit user action; label it as user-saved/local.
- FR-10: Provide accessible loading, empty, permission-denied, camera-unavailable, and analysis-failed states.
- FR-11: Provide a clear pre-handoff confirmation of recipient VPA and amount when available.
- FR-12: Never silently hand off HIGH RISK, UNKNOWN, or ANALYSIS FAILED results as verified-safe payments.

## Non-functional requirements
- Privacy: no INTERNET permission unless product scope and consent model are explicitly changed.
- Reliability: failures are explicit; no fail-open SAFE state.
- Performance: publish measured latency only with device, OS, sample count, and percentile.
- Accessibility: readable language, sufficient contrast, scalable text, screen-reader labels.
- Maintainability: deterministic domain logic testable without Android UI.
- Transparency: every product claim maps to implementation and test evidence.

## Out of scope for this standalone MVP
- Bank/wallet/merchant SDK integration.
- Bank-confirmed transaction status.
- Automatic phone-call detection unless separately implemented with supported permissions and UX.
- Universal screen-sharing detection/protection.
- Guaranteed QR sticker-swap detection.
- Real-world fraud probability claims without representative independent evaluation.

## Acceptance gates
- No model/parser/database failure can produce SAFE.
- Malformed and deceptive URI structures are rejected.
- Demo data and fake success counters are absent from consumer mode.
- Every UI feature is either implemented and tested or accurately labelled unavailable/experimental.
- Automated unit tests and a reproducible Android build pass.
- Device-only test gaps are listed, not hidden.