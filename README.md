<p align="center">
  <img src="logo_payraksha.png" alt="PayRakhsa Logo" width="150" />
</p>

<h1 align="center">PayRakhsa — Real-Time Payment Fraud Defence</h1>

<p align="center">
  <strong>Scan. Verify. Defend Before You Pay.</strong><br/>
  Built by <strong>Team Dhan Te Nan</strong> for <strong>Reskill Hackathon</strong> — Real-Time Payment Fraud Defence for Banks, Wallets &amp; Merchants.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" />
  <img src="https://img.shields.io/badge/TensorFlow%20Lite-4.30%20KB-FF6F00?style=for-the-badge&logo=tensorflow&logoColor=white" />
  <img src="https://img.shields.io/badge/Network-0%20INTERNET%20Permission-10B981?style=for-the-badge" />
</p>

---

## 🚨 Problem Statement
> *"Digital payment scams such as fake collect requests and impersonation calls are rising. Build a solution for banks, wallets or merchants that flags suspicious transactions before the user pays and explains the risk in simple language."*

Once a user enters their UPI PIN, funds leave immediately. Existing payment apps surface cryptic VPA strings without explaining **why** a request is risky—leaving everyday users, merchants, and senior citizens vulnerable to:
- **Fake Collect Requests** disguised as *"Claim Refund"*, *"Cashback"*, or *"KYC Verification"*.
- **Impersonation Calls** where scammers pose as bank/customer-care agents during live calls.
- **Look-Alike VPAs** (`@yb1` vs `@ybl`, `@paytrn` vs `@paytm`) and **Physical QR Sticker Swaps** on merchant standees.

---

## 💡 The Solution: PayRakhsa
**PayRakhsa** is a **100% offline, privacy-first Pre-Payment AI Firewall** engineered for **Banks, Wallets, and Merchants**:

- **Zero `INTERNET` Permission:** Provably air-gapped ([AndroidManifest.xml](app/src/main/AndroidManifest.xml) uses only `CAMERA` and `VIBRATE`). Works in **Airplane Mode**.
- **Pre-PIN Quick Check & Live QR Scanner:** Inspects any UPI ID, incoming Collect request (`mode=02`), or camera-scanned QR *before* PIN entry.
- **Impersonation Call Shield (`Call Monitor`):** Flags active phone calls during payment (`+45` risk) and displays an immediate anti-impersonation PIN warning.
- **Physical QR Sticker Tamper Guard:** Real-time Y-plane edge-gradient check around the QR quiet zone catches pasted sticker overlays in `< 3 ms`.
- **Explainable NPCI Rule Engine + 4.30 KB TFLite Model:** Combines Damerau–Levenshtein edit-distance checks against 20 official handles with an on-device neural classifier.
- **Simple-Language Risk Explanation + Offline Neural Voice:** Explains threats in plain **Marathi, Hindi, Tamil, and English** using studio fintech earcons + bundled offline neural voice clips.
- **Safe UPI Handoff:** Allows 1-tap `Pay UPI` handoff for verified requests and blocks direct handoff on High-Risk (`61–100`) scams.

---

## 🧠 5-Layer Real-Time Defence Architecture

| Stage | Module | On-Device Responsibility (0 Network) |
| :--- | :--- | :--- |
| **1. Capture & Sticker Guard** | [QrScannerView.kt](app/src/main/java/com/iqoohack/kavachpay/ui/QrScannerView.kt) + [QrTamperDetector.kt](app/src/main/java/com/iqoohack/kavachpay/ml/QrTamperDetector.kt) | CameraX 720p + bundled ML Kit decodes `upi://pay?...`; Y-plane edge check flags pasted sticker borders (`< 3 ms`) |
| **2. NPCI Deep-Link Parser** | [UpiParser.kt](app/src/main/java/com/iqoohack/kavachpay/domain/UpiParser.kt) | Extracts `pa`, `pn`, `mc`, `am`, `tn`, `tr`, `mode` and catches malformed URIs or duplicate parameters |
| **3. Rule Engine & Call Shield** | [RuleEngine.kt](app/src/main/java/com/iqoohack/kavachpay/domain/RuleEngine.kt) + [RiskAnalyzer.kt](app/src/main/java/com/iqoohack/kavachpay/domain/RiskAnalyzer.kt) | Damerau–Levenshtein vs 20 official handles, brand mismatch, lure keywords, collect trap, and active-call impersonation guard |
| **4. On-Device AI Classifier** | [FeatureExtractor.kt](app/src/main/java/com/iqoohack/kavachpay/ml/FeatureExtractor.kt) + [TfliteFraudDetector.kt](app/src/main/java/com/iqoohack/kavachpay/ml/TfliteFraudDetector.kt) | 10-feature quantized TFLite MLP (`4.30 KB`) trained on 10,000 synthetic UPI payloads |
| **5. Local Behavior & Voice** | [TxnAnomalyDetector.kt](app/src/main/java/com/iqoohack/kavachpay/data/TxnAnomalyDetector.kt) + [VoiceAlertManager.kt](app/src/main/java/com/iqoohack/kavachpay/audio/VoiceAlertManager.kt) | Room DB checks `> 5x` avg spike & 10-min bursts; plays studio fintech chime + offline neural voice (`mr`, `hi`, `ta`, `en`) |

---

## 📱 Application Screenshots (`app_photos/`)

| Protect & Quick Check | Risk Verdict & Gauge | Alerts & Simple Reasons | Shield & Voice Settings |
| :---: | :---: | :---: | :---: |
| <img src="app_photos/screen_1.png" width="190" /> | <img src="app_photos/screen_2.png" width="190" /> | <img src="app_photos/screen_3.png" width="190" /> | <img src="app_photos/screen_4.png" width="190" /> |

---

## 📚 Research & Data Foundation

### Research Papers & Technical Specifications Studied
- **AI-Based QR Code Fraud and Scam Detection System for Secure Digital Payments** — Included in repo: [AI-Based-QR-Code-Fraud-and-Scam-Detection-System-for-Secure-Digital-Payments.pdf](AI-Based-QR-Code-Fraud-and-Scam-Detection-System-for-Secure-Digital-Payments.pdf) ([ISJEM](https://isjem.com/download/ai-based-qr-code-fraud-and-scam-detection-system-for-secure-digital-payments/))
- **Atlantis Press — Payment & QR Fraud Detection Research:** https://www.atlantis-press.com/article/126023908.pdf
- **SSRN — Digital Payment & QR Tampering Study:** https://papers.ssrn.com/sol3/Delivery.cfm?abstractid=7701258&mirid=1
- **NPCI UPI Deep-Linking & Merchant Ecosystem Circulars:**
  - https://www.npci.org.in/uploads/Circular18_Bank_Compliances_to_enbale_UPI_Merchantecosystem_0_2b8c52b989.pdf
  - https://github-wiki-see.page/m/bgagan911/RandomDocs/wiki/NPCI-UPI---Specifications-for-Deep-Linking
- **Quishing & UPI Scam Patterns:** https://ministryofcyberaffairs.com/news/quishing-why-qr-code-scams-are-exploding-and-how-to-spot-one-fc031eb9-006a-4d1c-84a6-c35dc90757b1

### Dataset & Model Transparency
- **Training Pipeline:** [train_upi_fraud_model.py](ml/train_upi_fraud_model.py) | **Metrics:** [metrics.json](ml/metrics.json)
- **Dataset:** `10,000` synthetic UPI payloads (`5,000` genuine merchant/P2P VPAs + `5,000` adversarial fraud mutations covering look-alike handles, refund/cashback lures, brand mismatches, and mule transfers).
- **Model:** `4.30 KB` quantized TFLite MLP ([upi_fraud_model.tflite](app/src/main/assets/upi_fraud_model.tflite)).
- **Honest Disclosure:** Public real-world banking fraud datasets are restricted; this MVP model is trained on synthetic Indian UPI/scam patterns and is designed to fine-tune on anonymized bank/wallet telemetry during pilot deployment.

---

## 📊 Presentation & Demo Assets
- **Hackathon Pitch Deck:** [PayRaksha_Reskill_Hackathon.pptx](PayRaksha_Reskill_Hackathon.pptx)
- **Demo QR Codes:** [demo_qrs/](demo_qrs/) (`1_genuine_shop_green.png`, `2_lookalike_vpa_red.png`, `3_fake_refund_scam_red.png`, `4_new_payee_high_amount_caution.png`)

---

## 🚀 Quick Start

```bash
# 1. Install pre-built APK via ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk

# 2. Run unit tests & build APK from source
./gradlew testDebugUnitTest assembleDebug
```

---

## 🏆 Team Dhan Te Nan — Reskill Hackathon
*PayRakhsa — Real-Time Payment Fraud Defence for Banks, Wallets & Merchants.*
