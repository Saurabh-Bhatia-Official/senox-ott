# Delivery Roadmap & MVP Acceptance Criteria

Derived from Sections 13–16 of the [Product Requirements Document](./PRD.md).

## Indicative Timeline

| Phase | Indicative Duration | Notes |
| :--- | :--- | :--- |
| **Design, architecture, DB design** | 4–6 weeks | UI/UX, vendor selection, technical & DB design, sprint planning |
| **Phase 1 – MVP** | 5–6 months | Core responsive web ecosystem (Creator, Viewer, Admin) |
| **Phase 2 – Growth** | 4–5 months | Mobile apps, TVOD/ads, multi-profile & parental controls |
| **Phase 3 – Enterprise** | 6+ months | DRM, 4K, live/short-form, Smart TV, advanced ML |

> Estimates assume a dedicated cross-functional team and will be refined after architecture and vendor selection.

---

## Phased Feature Breakdown

### Phase 1 – MVP
- **Auth & Security:** Registration/login for creator, viewer, and admin (mandatory MFA + RBAC for admins).
- **Creator Onboarding:** Profile, KYC (PAN, bank account, GST), versioned agreement, creator dashboard.
- **Media Pipeline:** Resumable chunked video upload (MP4/MOV/MKV, max 20 GB), HLS transcoding (SD/HD/Full HD), thumbnails, WebVTT/SRT subtitles.
- **Moderation & Catalog:** Mandatory admin approval queue, age rating, territory & licensing windows.
- **Viewer Experience:** Responsive web app with catalog, home, search, filters, watchlist, continue watching, adaptive streaming with signed URLs, concurrent stream limits.
- **Monetization & Billing:** Free, monthly, annual, and premium plans; RBI-authorised gateway, e-mandates, GST invoices, basic refunds; basic creator revenue share and manual payouts.
- **Operations:** Admin dashboard, user/creator/content/subscription/payment management, basic reports, support tickets, copyright complaints, email & DLT-registered SMS notifications.

### Phase 2 – Growth
- **Mobile & Engagement:** Android and iOS apps, push notifications, reviews and ratings, multiple audio languages.
- **Expanded Monetization:** Pay-per-view (PPV), rental, quarterly plans, coupons, free trials, promotions.
- **Advertising:** Advertiser portal, campaigns, VAST-compatible pre/mid/post-roll ad serving, frequency capping.
- **Viewer Safety & Recommendations:** Multiple profiles, kids profile, PIN-based parental controls, device management, basic popularity/genre recommendations.
- **Operations:** Advanced analytics and automated payout workflows.

### Phase 3 – Enterprise
- **Premium Media & Formats:** DRM, offline downloads, 4K streaming, live streaming, short-form videos.
- **Platforms & Scale:** Smart TV apps, multi-region CDN, advanced recommendation engine.
- **Operations & Scale:** Advanced automated moderation, multiple creator revenue models, enterprise reporting, multi-tenant support (if required).

---

## MVP Release Acceptance Checklist

- [ ] **Creator Onboarding:** Creators register, complete KYC, and manage profiles.
- [ ] **Content Publishing:** Creators upload videos; approved videos publish at the chosen time.
- [ ] **Streaming Pipeline:** Videos transcode to the HLS ladder and play smoothly on supported browsers.
- [ ] **Viewer Flows:** Viewers register, browse, search, and stream; resume and watchlist work.
- [ ] **Billing & Tax:** Subscription payments succeed with correct entitlements, receipts, and GST invoices; failed payments and refunds are recorded.
- [ ] **Stream Protection:** Concurrent stream limits and signed-URL protection are enforced.
- [ ] **Admin RBAC:** Admins manage users, creators, plans, and moderation with role-based permissions verified by tests.
- [ ] **Copyright Workflow:** Copyright complaints can be received, actioned, and audited.
- [ ] **Creator Payouts:** Creator earnings are calculated per the configured rule and payouts can be approved and recorded.
- [ ] **Analytics Accuracy:** Basic analytics reports match source data.
- [ ] **Load & Performance:** Non-functional targets (Section 9 of PRD) are met in load testing at 10,000 concurrent streams.
- [ ] **Security Sign-off:** Security testing (OWASP Top 10, penetration test) shows no open critical or high issues.
- [ ] **Legal Sign-off:** Compliance items (Section 12 of PRD) are reviewed and signed off by legal.

---

## Proposed 6-Month Post-Launch KPIs

| KPI | Initial Target (to be validated) |
| :--- | :--- |
| **Registered creators** | 200+ verified |
| **Published titles** | 1,000+ |
| **Monthly Active Users (MAU)** | 50,000+ |
| **DAU/MAU ratio** | 25%+ |
| **Free-to-paid conversion** | 3–5% |
| **Monthly subscriber churn** | Under 8% |
| **Average watch time per active user** | 3+ hours per week |
| **Video playback failure rate** | Under 1% |
| **Payment success rate** | 90%+ |
| **Creator payout turnaround** | Within 7 days of approval |
| **MRR / ARPU** | Set after pricing is finalized |
