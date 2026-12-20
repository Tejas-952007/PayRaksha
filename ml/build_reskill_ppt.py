"""Generate a crisp, executive-grade 8-slide PPTX for Reskill Hackathon: PayRaksha."""
from pathlib import Path
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN
from pptx.enum.shapes import MSO_SHAPE

ROOT = Path(__file__).resolve().parent.parent
OUT_PPT = ROOT / "PayRaksha_Reskill_Hackathon.pptx"
LOGO_PATH = ROOT / "logo_payraksha.png"

NAVY_BG = RGBColor(6, 11, 22)
CARD_BG = RGBColor(13, 22, 40)
CARD_BORDER = RGBColor(30, 50, 82)
CYAN = RGBColor(56, 189, 248)
EMERALD = RGBColor(16, 185, 129)
AMBER = RGBColor(245, 158, 11)
CRIMSON = RGBColor(239, 68, 68)
WHITE = RGBColor(248, 250, 252)
MUTED = RGBColor(148, 163, 184)


def set_bg(slide) -> None:
    fill = slide.background.fill
    fill.solid()
    fill.fore_color.rgb = NAVY_BG


def add_header(slide, tag: str, title: str) -> None:
    tb = slide.shapes.add_textbox(Inches(0.6), Inches(0.35), Inches(12.1), Inches(0.95))
    tf = tb.text_frame
    tf.word_wrap = True
    p0 = tf.paragraphs[0]
    r0 = p0.add_run()
    r0.text = tag.upper()
    r0.font.size = Pt(11)
    r0.font.bold = True
    r0.font.color.rgb = CYAN

    p1 = tf.add_paragraph()
    r1 = p1.add_run()
    r1.text = title
    r1.font.size = Pt(28)
    r1.font.bold = True
    r1.font.color.rgb = WHITE


def add_card(slide, left: float, top: float, width: float, height: float,
             title: str, bullets: list[str], accent: RGBColor = CYAN) -> None:
    shape = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(left), Inches(top), Inches(width), Inches(height))
    shape.fill.solid()
    shape.fill.fore_color.rgb = CARD_BG
    shape.line.color.rgb = accent
    shape.line.width = Pt(1.5)

    tb = slide.shapes.add_textbox(Inches(left + 0.22), Inches(top + 0.18), Inches(width - 0.44), Inches(height - 0.32))
    tf = tb.text_frame
    tf.word_wrap = True

    p0 = tf.paragraphs[0]
    r0 = p0.add_run()
    r0.text = title
    r0.font.size = Pt(16)
    r0.font.bold = True
    r0.font.color.rgb = accent

    for b in bullets:
        p = tf.add_paragraph()
        p.space_before = Pt(6)
        r = p.add_run()
        r.text = f"• {b}"
        r.font.size = Pt(13)
        r.font.color.rgb = WHITE


def build() -> None:
    prs = Presentation()
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)
    blank = prs.slide_layouts[6]

    # Slide 1: Title
    s1 = prs.slides.add_slide(blank)
    set_bg(s1)
    if LOGO_PATH.exists():
        s1.shapes.add_picture(str(LOGO_PATH), Inches(1.0), Inches(1.8), width=Inches(2.3))

    tb = s1.shapes.add_textbox(Inches(3.7), Inches(1.7), Inches(8.8), Inches(4.2))
    tf = tb.text_frame
    tf.word_wrap = True

    p = tf.paragraphs[0]
    r = p.add_run()
    r.text = "RESKILL HACKATHON  •  REAL-TIME PAYMENT FRAUD DEFENCE"
    r.font.size = Pt(13)
    r.font.bold = True
    r.font.color.rgb = CYAN

    p2 = tf.add_paragraph()
    p2.space_before = Pt(12)
    r2 = p2.add_run()
    r2.text = "PayRakhsa"
    r2.font.size = Pt(52)
    r2.font.bold = True
    r2.font.color.rgb = WHITE

    p3 = tf.add_paragraph()
    p3.space_before = Pt(6)
    r3 = p3.add_run()
    r3.text = "Pre-Payment AI Firewall for Banks, Wallets & Merchants"
    r3.font.size = Pt(22)
    r3.font.color.rgb = EMERALD

    p4 = tf.add_paragraph()
    p4.space_before = Pt(20)
    r4 = p4.add_run()
    r4.text = "Team: Dhan Te Nan   |   100% On-Device  •  Zero Internet Permission  •  Simple-Language Alerts"
    r4.font.size = Pt(14)
    r4.font.color.rgb = MUTED

    # Slide 2: Problem Statement & Rising Scams
    s2 = prs.slides.add_slide(blank)
    set_bg(s2)
    add_header(s2, "01 • The Problem", "Why Pre-Payment Fraud Defence Matters Now")
    add_card(s2, 0.6, 1.55, 5.9, 2.55, "Fake Collect Requests & Refund Traps", [
        "Scammers send collect requests disguised as 'Claim Refund' or 'Cashback'.",
        "Users tap Approve and enter their UPI PIN, losing money instantly.",
        "Existing payment apps show technical IDs without plain-language risk context."
    ], CRIMSON)
    add_card(s2, 6.8, 1.55, 5.9, 2.55, "Impersonation Calls & Look-Alike VPAs", [
        "Fraudsters pose as Bank/KYC support on live phone calls to rush payments.",
        "1-character spoofed handles (@yb1 vs @ybl, @paytrn vs @paytm) fool users.",
        "Physical QR stickers pasted on merchant standees divert shop revenue."
    ], AMBER)
    add_card(s2, 0.6, 4.35, 12.1, 2.4, "Who Needs PayRaksha?", [
        "Banks & Wallets: Need an embeddable pre-PIN risk firewall that explains threats clearly.",
        "Merchants: Need protection against fake QR sticker swaps on counter standees.",
        "Everyday & Senior Citizens: Need simple-language verdicts & regional voice alerts (Marathi, Hindi, Tamil, English)."
    ], CYAN)

    # Slide 3: Solution Overview
    s3 = prs.slides.add_slide(blank)
    set_bg(s3)
    add_header(s3, "02 • Our Solution: PayRakhsa", "Flag Suspicious Transactions Before the User Pays")
    add_card(s3, 0.6, 1.55, 3.85, 5.2, "1. Pre-PIN Interception", [
        "Intercepts UPI QR scans & incoming Collect requests before PIN entry.",
        "Works in Wallet, Merchant, or Bank SDK mode.",
        "Blocks direct UPI handoff on High-Risk (61–100) threats."
    ], CYAN)
    add_card(s3, 4.73, 1.55, 3.85, 5.2, "2. Impersonation Call Shield", [
        "Detects/flags active phone-call state during high-value transfers.",
        "Raises immediate +45 impersonation call risk & PIN warning.",
        "Prevents social-engineered KYC/support call scams."
    ], AMBER)
    add_card(s3, 8.86, 1.55, 3.85, 5.2, "3. Simple-Language AI", [
        "Translates technical fraud signals into plain everyday language.",
        "Delivers studio chime + offline neural voice in Marathi, Hindi, Tamil & English.",
        "100% air-gapped: zero user PII leaves the phone."
    ], EMERALD)

    # Slide 4: 5-Layer Architecture
    s4 = prs.slides.add_slide(blank)
    set_bg(s4)
    add_header(s4, "03 • Technical Architecture", "5-Layer Real-Time On-Device Defence Pipeline")
    layers = [
        ("Layer 1: Capture & Guard", "CameraX + ML Kit offline QR scan + Y-plane physical sticker border check (<3 ms).", CYAN),
        ("Layer 2: NPCI URI Parser", "Extracts pa, pn, mc, am, tn, mode; catches malformed URIs & duplicate parameters.", CYAN),
        ("Layer 3: Rule Engine + Call", "Damerau-Levenshtein vs 20 bank handles, brand mismatch, lure keywords, Call Shield.", AMBER),
        ("Layer 4: TFLite AI (4.30 KB)", "Quantized MLP (10->24->12->1) trained on 10,000 synthetic genuine/fraud payloads.", EMERALD),
        ("Layer 5: Local Anomaly & Voice", "Room DB >5x spike & burst check + offline neural voice & safe UPI app handoff.", EMERALD),
    ]
    y = 1.55
    for title, desc, col in layers:
        add_card(s4, 0.6, y, 12.1, 0.96, title, [desc], col)
        y += 1.1

    # Slide 5: Innovation & Differentiation
    s5 = prs.slides.add_slide(blank)
    set_bg(s5)
    add_header(s5, "04 • Innovation & Uniqueness", "Built for Real-World Indian Digital Payments")
    add_card(s5, 0.6, 1.55, 5.9, 2.5, "Zero-Network Privacy Guarantee", [
        "AndroidManifest.xml contains ZERO INTERNET permission.",
        "All ML inference, rule checks, and ledger storage run locally.",
        "Works reliably in Airplane Mode and low-connectivity rural areas."
    ], EMERALD)
    add_card(s5, 6.8, 1.55, 5.9, 2.5, "Explainable + Simple Language", [
        "No black-box scores: shows exact +points & plain-English/Marathi reasons.",
        "Built-in PIN education: 'Never enter UPI PIN to receive money.'",
        "Acoustic fintech earcons + neural voice alerts for senior citizens."
    ], CYAN)
    add_card(s5, 0.6, 4.3, 12.1, 2.4, "Multi-Stakeholder Readiness (Banks • Wallets • Merchants)", [
        "Banks & Wallets: Lightweight 4.30 KB TFLite + Kotlin engine embeds as a pre-payment SDK.",
        "Merchants: Physical QR sticker-tamper guard verifies counter standees.",
        "Consumers: Dedicated Collect Guard + Call Shield stops scams before PIN entry."
    ], AMBER)

    # Slide 6: Tech Stack & Verified Metrics
    s6 = prs.slides.add_slide(blank)
    set_bg(s6)
    add_header(s6, "05 • Engineering & Verified Metrics", "Production Kotlin + TFLite Stack")
    add_card(s6, 0.6, 1.55, 5.9, 5.1, "Android & ML Stack", [
        "Kotlin 2.0.21 + Jetpack Compose (Material 3)",
        "CameraX 1.4 + Google ML Kit Barcode Scanning (bundled)",
        "TensorFlow Lite 2.16.1 (4.30 KB quantized MLP)",
        "Room Database 2.6.1 (local behavioral history)",
        "Offline MediaPlayer + Azure Neural TTS clips (mr, hi, ta, en)"
    ], CYAN)
    add_card(s6, 6.8, 1.55, 5.9, 5.1, "Measured System Benchmarks", [
        "On-Device Analysis Latency: < 15 ms per scan",
        "TFLite Model Footprint: 4.30 KB",
        "Synthetic Training Dataset: 10,000 samples (50/50 balanced)",
        "Unit Tests: UpiParser & RuleEngine JVM suite passing",
        "Network Footprint: 0 bytes (Air-gapped by manifest)"
    ], EMERALD)

    # Slide 7: Feasibility, Trust & Governance
    s7 = prs.slides.add_slide(blank)
    set_bg(s7)
    add_header(s7, "06 • Feasibility & Trust", "Ready to Deploy Across the Payments Ecosystem")
    add_card(s7, 0.6, 1.55, 5.9, 5.1, "Technical & Operational Feasibility", [
        "Runs on any Android 8.0+ (minSdk 26) device with zero cloud cost.",
        "Drop-in Kotlin library for existing banking & UPI wallet apps.",
        "Zero server latency — scales to millions of users at $0 inference cost.",
        "Works alongside NPCI UPI deep-link intents without modifying bank rails."
    ], CYAN)
    add_card(s7, 6.8, 1.55, 5.9, 5.1, "Trust, Privacy & Honest Disclosure", [
        "User-controlled decisions: explains risk rather than silently failing.",
        "No transaction history or VPA telemetry ever leaves the device.",
        "Data Transparency: Trained on synthetic Indian VPA/scam mutations;",
        "pilot deployment will fine-tune on anonymized bank fraud telemetry."
    ], EMERALD)

    # Slide 8: Market & Business Model
    s8 = prs.slides.add_slide(blank)
    set_bg(s8)
    add_header(s8, "07 • Market & Business Model", "B2B2C Monetization for Banks, Wallets & Merchants")
    add_card(s8, 0.6, 1.55, 5.9, 5.1, "Target Market", [
        "14B+ monthly UPI transactions across India.",
        "Banks & Fintech Wallets seeking lower fraud reimbursement losses.",
        "Tier-2/3 merchants & senior citizens vulnerable to call/collect scams."
    ], CYAN)
    add_card(s8, 6.8, 1.55, 5.9, 5.1, "Revenue & Growth Model", [
        "B2B SDK Licensing: Per-MAU or annual license for Banks & Wallets.",
        "Merchant Shield Pro: Standee QR tamper monitoring for retail chains.",
        "Freemium Consumer App: Free core firewall + family elder-protection alerts."
    ], AMBER)

    prs.save(str(OUT_PPT))
    print(f"Generated {OUT_PPT} ({OUT_PPT.stat().st_size} bytes)")


if __name__ == "__main__":
    build()
