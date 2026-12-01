# Compliance, Policy & Risk Register

Derived from Sections 11, 12, 17, and 18 of the [Product Requirements Document](./PRD.md).

> **Note:** Legal and regulatory requirements must be verified and signed off by legal counsel prior to MVP release.

---

## 1. India Legal & Regulatory Compliance Checklist

| Area | Regulation / Framework | Required Platform Capabilities | Status |
| :--- | :--- | :--- | :--- |
| **Content Classification & Grievance** | IT Rules 2021 (Digital Media / OTT Code) | Mandatory age self-classification (`U`, `7+`, `13+`, `16+`, `A`), age-appropriate display, in-app grievance redressal mechanism, published Grievance Officer details | [ ] Pending legal review |
| **Data Privacy** | DPDP Act 2023 | Informed consent capture, purpose limitation, viewer data export and account deletion flows, verifiable parental consent for children's data | [ ] Pending legal review |
| **Recurring Payments** | RBI E-Mandate Framework | Integration via RBI-authorised gateway, no card data stored (PCI-DSS via gateway), pre-debit notifications, simple cancellation flow | [ ] Pending vendor setup |
| **Taxation & Payouts** | GST & Income Tax (India) | GST calculation and compliant invoices on subscriptions; PAN collection, GST details where applicable, and applicable TDS on creator payouts | [ ] Pending finance/legal review |
| **Copyright & Intermediary Liability** | Copyright Act & IT Act | Rights declaration on upload, formal takedown notice intake, temporary disablement, counter-notice flow, repeat-infringer strike policy, full audit logs | [ ] Pending policy definition |
| **Transactional Messaging** | TRAI DLT Regulations | DLT registration for SMS sender IDs and OTP/alert templates before launch | [ ] Pending vendor setup |

---

## 2. Content Rights & Moderation Policy Requirements
- **Ownership Declaration:** Creators must accept a versioned, timestamped creator agreement and content-rights declaration; false declarations can trigger removal and suspension.
- **Playback Enforcement:** Territory availability and licensing window (start/end dates) must be enforced at playback time.
- **Mandatory Pre-Publish Moderation (MVP):** Every uploaded title requires moderator approval before publishing (automated pre-checks may be added later).
- **Prohibited Content:** Published policy covering illegal, hateful, or sexually explicit content involving minors, enforced by Content Moderators.
- **Auditability:** All moderator actions, rejection reasons, copyright notices, counter-notices, and strikes must be stored in an immutable audit log.

---

## 3. Key Dependencies & Assumptions
- **Launch Market:** India (`INR`); English and Hindi at launch, with additional languages configurable.
- **Third-Party Vendors (MVP):** Payment gateway, cloud object storage, CDN, transcoding service, email service, DLT-registered SMS gateway, analytics, and KYC/bank verification must be selected and onboarded before MVP build completes.
- **Budgeting:** Cloud storage and CDN egress costs budgeted against streaming-hours forecasts.

---

## 4. Risk Register

| Risk | Mitigation Strategy |
| :--- | :--- |
| **Streaming and CDN cost overrun** | Bitrate ladder tuning, CDN commit pricing, usage alerts |
| **Piracy and unauthorized downloads** | Signed expiring URLs, hotlink/download protection, watermarking; DRM in Phase 3 |
| **Copyright disputes** | Rights declaration, takedown workflow, strike policy |
| **Content cold start (few titles)** | Creator incentives, curated launch catalog |
| **Payment failures and recurring-payment friction** | Multiple payment methods (UPI, cards, net banking, wallets), retry logic, clear notifications |
| **Regulatory changes** | Quarterly legal review; configurable policy modules |
| **No mobile app at MVP in a mobile-first market** | Prioritize PWA-quality responsive web; fast-track Phase 2 Android/iOS apps |
