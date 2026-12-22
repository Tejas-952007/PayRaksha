# PayRakhsa — Claims Verification Matrix

| Current claim | Classification | Evidence / issue | Approved wording until validated |
|---|---|---|---|
| “100% offline / air-gapped” | Partially verified | Manifest has no INTERNET permission; voice fallback uses Android TextToSpeech and runtime behaviour has not been device-tested. | “No INTERNET permission; core QR and risk processing is designed to run on-device.” |
| “Works in Airplane Mode” | Requires runtime validation | No physical-device airplane-mode test evidence in repository. | Do not claim until tested on supported devices. |
| “Call Shield / flags active calls” | Misleading | Current call toggle is a MutableStateFlow simulation; no call-state integration is shown. | “Manual call-risk demo control” or remove. |
| “Screen-share protection” | Misleading | UI Boolean toggle only; no OS capture detection implementation shown. | Remove protection claim. |
| “Detects physical QR sticker swaps” | Unverified / overstated | Horizontal luma edge heuristic only; no labelled dataset or evaluation report. | “Experimental QR-border visual heuristic.” |
| “<3 ms” QR tamper detection | Unverified | No benchmark harness, device specification, or latency distribution. | Remove numeric latency claim until measured. |
| “NPCI Rule Engine / official handles” | Partially verified | Static 20-handle set exists; no evidence that it is an authoritative, exhaustive, or maintained NPCI list. | “Local heuristic comparison against a bundled sample handle list.” |
| “4.30 KB TFLite model” | Verified approximately | Model asset is 4,404 bytes in repository tree. | “Bundled TFLite model asset: 4,404 bytes (file size).” |
| “100% model accuracy” | Misleading if presented as real-world | metrics.json reports 1.0 on synthetic generated data. | “100% on the recorded synthetic holdout split; not evidence of real-world fraud accuracy.” |
| “10,000 UPI payloads” | Partially verified | Training script generates 5,000 genuine-labelled and 5,000 fraud-labelled synthetic samples. | “10,000 synthetically generated feature samples.” |
| “Local transaction anomaly detection” | Partially verified | Room-based heuristics exist, but automatic demo history seeding contaminates first-run history. | “Experimental local-history heuristics; history is not bank-verified.” |
| “Safe UPI handoff for verified requests” | Misleading | No identity/bank verification path is shown; risk score is heuristic. | “Open a compatible UPI app after reviewing recipient details; no payee identity guarantee.” |
| “Payment logged/paid” | Misleading if treated as confirmed | Local Room insert only; no payment provider confirmation. | “Save this scan/payment detail to local history.” |
| “Regional neural voice” | Partially verified | Bundled regional MP3 alert resources exist; TTS fallback may depend on installed engine. | “Bundled regional audio alerts, with Android TTS fallback where available.” |
| “Production-ready” | Not supported | Critical fail-safe and validation gaps remain; no device QA evidence. | “Prototype / early MVP under hardening.” |

## Rule
No public claim may be upgraded to VERIFIED without source evidence plus an appropriate test or measurement artifact.