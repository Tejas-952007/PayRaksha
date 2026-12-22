# PayRakhsa — Initial Security Threat Model

## Assets
- User trust and payment decision quality.
- Scanned QR/UPI payloads and recipient details.
- User-entered local transaction history.
- Model asset and rule configuration.
- App integrity and release artefacts.

## Trust boundaries
1. Camera/QR image to decoded string.
2. Decoded string to UPI parser.
3. Parsed payload to deterministic rules and ML inference.
4. Local Room history to anomaly scoring.
5. Risk result to UI and external UPI app handoff.
6. Bundled assets and release package to runtime.

## Threats and required controls

| Threat | Potential impact | Required controls |
|---|---|---|
| Malformed or deceptive UPI URI | Parser confusion, incorrect payee/amount interpretation | Exact URI authority validation, strict decoding, duplicate-key rejection, bounds and fuzz tests |
| Look-alike VPA | User pays impersonator | Explain heuristic similarity; do not claim identity verification; show exact VPA prominently |
| Unknown legitimate handle | False positive | Use “unrecognized by local list”, not “fraud”; avoid treating static list as authoritative |
| Model unavailable or corrupted | False reassurance | Typed failure result; UNKNOWN/ANALYSIS FAILED; model integrity and failure tests |
| QR sticker replacement | False safe/false alarm | Do not rely on unvalidated edge heuristic; independent recipient verification guidance |
| Fake call protection signal | False confidence | Remove simulation from consumer feature claims; implement only supported consent-based detection |
| Local database tampering or misleading history | Incorrect anomaly score and user belief | Explicit local/user-entered labels; integrity and storage threat assessment |
| UI manipulation / misleading counters | False product trust | Remove hardcoded metrics and unverifiable “saved money” claims |
| External UPI handoff confusion | User proceeds despite risk | Show recipient and amount before handoff; explain that PayRakhsa does not control payment app |
| Backup/data exposure | Local history disclosure | Review Android backup policy, storage, logs, screenshots, and data retention |

## Current controls observed
- No INTERNET permission in AndroidManifest.
- allowBackup=false.
- Core parsing and rules are local.
- Camera permission is declared; no phone-state permission is declared.

## Limitations
This is a source-based initial threat model, not a penetration test or MASVS certification. Dynamic testing, device configuration review, dependency vulnerability review, and release artefact inspection remain outstanding.