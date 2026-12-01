# OTT Streaming Platform – Product Requirements Document

| Field | Value |
| :--- | :--- |
| **Version** | 1.1 (Revised, consistency and gap fixes applied to v1.0) |
| **Status** | Draft for review |
| **Date** | 28 November 2026 |
| **Market** | India (INR; English and Hindi at launch) |

---

## 1. Product Overview

### 1.1 Introduction
The OTT (Over-The-Top) platform is a video streaming ecosystem where creators publish and monetize content, viewers discover and watch it, and administrators run the platform. It covers video upload, processing, moderation, streaming, subscriptions, payments, creator payouts, analytics and support.

### 1.2 Vision
A scalable, secure and easy-to-use OTT ecosystem that lets independent creators, production houses and media organizations reach audiences directly.

### 1.3 Objectives
- Let creators upload, manage and monetize content.
- Give viewers a smooth, secure streaming experience on web first, then mobile and TV.
- Give administrators full control of moderation, finance and compliance.
- Support subscription (MVP), then pay-per-view, rental and advertising (Phase 2).
- Provide secure hosting, adaptive streaming and detailed analytics.

### 1.4 Out of Scope (v1.x)
- Live streaming, short-form feed, smart TV apps, DRM and offline downloads (Phase 3).
- Content production, licensing negotiation or acquisition tools.
- Physical/merchandise commerce.
- Multi-currency and non-Indian tax handling.

---

## 2. Users and Roles

| Role | Responsibility | Available from |
| :--- | :--- | :--- |
| **Creator** | Upload, publish, monetize content | MVP |
| **Viewer** | Discover, subscribe, watch | MVP |
| **Platform Admin** | Operate the platform (with sub-roles below) | MVP |
| **Advertiser** | Create and fund ad campaigns | Phase 2 |

**Admin sub-roles (RBAC):** Super Admin, Content Moderator, Finance Manager, Support Agent, Marketing/Catalog Manager. Each sub-role sees only its permitted modules; all actions are audit-logged.

---

## 3. Creator Portal

### 3.1 Registration and Verification
- Registration with email and mobile OTP verification; login, logout, forgot password.
- Profile management (channel name, banner, bio, language).
- Identity and account verification (KYC: PAN, bank account verification; GST details where applicable).
- Creator agreement and content-rights declaration acceptance (versioned, timestamped).

### 3.2 Dashboard
Uploaded, published, draft and rejected videos; views; followers; watch time; revenue overview; recent activity; top content.

### 3.3 Content Management
- Upload video (resumable, chunked upload; accepted formats MP4, MOV, MKV; max 20 GB per file).
- Upload thumbnail/poster, trailer and preview.
- Title, description, category, genre, language, tags, age rating (mandatory, see Section 12).
- Subtitles/captions upload (WebVTT/SRT) – MVP; multiple audio tracks – Phase 2.
- Save as draft, schedule publication, edit and delete.
- Territory availability and licensing window (start/end date) – set per title.

### 3.4 Content Types
- **MVP:** movies, web series (seasons/episodes), short films, documentaries, educational and music videos.
- **Future:** live streaming and short-form (Phase 3).

### 3.5 Monetization
- **MVP:** earnings dashboard, revenue share from subscription pool, payment history, bank account management, tax and invoice details, withdrawal requests (approved manually by Finance).
- **Phase 2:** pay-per-view, rental and advertising revenue share.

### 3.6 Analytics
Views, unique viewers, watch time, retention curve, geography, content popularity, revenue reports, subscription conversion (basic in MVP; advanced in Phase 2).

### 3.7 Communication
Admin notifications, approval/rejection status with reasons, copyright complaints and strikes, announcements, support tickets.

---

## 4. Viewer Platform

### 4.1 Registration and Profile
Email or mobile + OTP signup, Google/Apple login where supported, password recovery, profile management, account deletion and data export request (DPDP compliance).

### 4.2 Home and Discovery
- Featured, trending, recently added, popular series, continue watching, genre sections, creator recommendations.
- Search by title, creator, category, genre and language; filter and sort.
- Personalized recommendations: basic (popularity/genre-based) in Phase 2; advanced engine in Phase 3.

### 4.3 Video Playback
- Adaptive bitrate (HLS) streaming; SD, HD and Full HD at MVP; 4K in Phase 3 subject to infrastructure and cost.
- Play/pause, seek, volume, fullscreen, playback speed, quality selection.
- Subtitle selection (MVP); audio language selection (Phase 2).
- Resume watching and continue-watching sync across devices.
- Concurrent stream limit per plan (for example 1 on Basic, 2 on Standard, 4 on Premium; configurable).

### 4.4 Engagement
Watchlist, like and rate, reviews (Phase 2), follow creators, share, watch history.

### 4.5 Subscriptions
- **MVP:** free tier (limited content), monthly and annual plans, premium tier (definition below), renewal, cancel, subscription history.
- **Phase 2:** quarterly plans, free trials, coupons and promotional offers.
- **Premium tier definition:** highest resolution, highest concurrent-stream limit, access to titles flagged Premium Exclusive. Tiers are admin-configurable.

### 4.6 Payments
- UPI, credit/debit cards, net banking, wallets via an RBI-authorised payment gateway.
- Auto-renewal using e-mandate/recurring payment framework with pre-debit notification and easy cancellation.
- Receipts and GST invoices, transaction history, refund status.

### 4.7 Viewer Profile and Safety
- **MVP:** personal information, avatar, active subscription, payment and viewing history, watchlist, age-rating based content visibility.
- **Phase 2:** multiple profiles per account, kids profile, PIN-based parental controls, device management (view and remove devices).

---

## 5. Admin Panel

### 5.1 Authentication and Security
Secure login, RBAC, multi-factor authentication (mandatory for admin roles), session timeout and management, password policy, login activity tracking.

### 5.2 Dashboard
Registered viewers, active subscribers, creators, published videos, pending approvals, platform revenue, MRR, transactions, content performance, recent activity.

### 5.3 User and Creator Management
- **Viewers:** search/filter, view profiles, activate/deactivate/suspend, reported users, subscription status, complaints.
- **Creators:** approve/reject applications, verify KYC, manage profiles and content, suspend, view performance, manage payouts.

### 5.4 Content Moderation and Catalog
- All uploaded content passes mandatory admin approval in MVP (automated pre-checks may be added later). Approve, reject with reason, request changes.
- Review metadata, thumbnails, age rating and territory settings; publish/unpublish; feature content.
- Manage categories, genres, languages.
- Copyright complaint handling (Section 11) and removal of prohibited content.

### 5.5 Subscriptions and Pricing
Create/edit plans, pricing, duration and tier limits; free trials and promotions (Phase 2); active subscriptions, cancellations and renewals.

### 5.6 Payments, Revenue and Payouts
Monitor transactions and failures; manage refunds; configure platform commission and creator revenue-share rules; approve withdrawals; payout history; financial and GST reports.

### 5.7 Advertising (Phase 2)
Advertiser accounts, campaigns, ad creatives, pre/mid/post-roll placement (VAST-compatible), frequency capping, impression and revenue tracking.

### 5.8 Reports and Analytics
User registrations, creator and content performance, revenue, subscriptions, payments, streaming quality and geography.

### 5.9 Platform Configuration
Branding, logo/theme, homepage banners, email/SMS templates, payment gateway and streaming settings, legal pages (terms, privacy, grievance officer details), contact information.

### 5.10 Support and Complaints
Tickets, assignment, SLA tracking, resolution, communication history, copyright and content complaints.

---

## 6. Application Modules

| Module | Description | Phase |
| :--- | :--- | :--- |
| **Authentication** | Registration, login, MFA, sessions | MVP |
| **Creator Management** | Profiles, KYC, agreements | MVP |
| **Viewer Management** | Profiles, devices, history | MVP |
| **Content Management** | Upload, metadata, catalog | MVP |
| **Video Processing** | Encoding and transcoding to HLS ladder | MVP |
| **Video Streaming** | Adaptive delivery via CDN, signed URLs | MVP |
| **Moderation** | Review queue, rights and copyright handling | MVP |
| **Subscription** | Plans, renewals, entitlements | MVP |
| **Payment** | Gateway, invoices, refunds | MVP |
| **Monetization** | Revenue share, payouts | MVP (basic), Phase 2 (full) |
| **Notifications** | Email, SMS; push in Phase 2 | MVP |
| **Analytics** | Reports and dashboards | MVP (basic) |
| **Support** | Tickets and complaints | MVP |
| **Advertisement** | Campaigns and ad serving | Phase 2 |
| **Recommendation** | Personalization | Phase 2–3 |

---

## 7. Key Workflows

### 7.1 Creator
1. Register, verify email and mobile.
2. Submit profile, KYC and accept creator agreement.
3. Admin verifies the account.
4. Creator uploads video and metadata (including age rating and territories).
5. System transcodes video and generates thumbnails.
6. Moderator reviews and approves or rejects with reason.
7. Content publishes immediately or at the scheduled time.
8. Creator tracks views, watch time and earnings.
9. Creator requests payout once the minimum threshold is met; Finance approves and pays.

### 7.2 Viewer
1. Register or log in.
2. Browse or search content.
3. View details, age rating and access requirement.
4. Subscribe (or, from Phase 2, rent/purchase) and pay.
5. Watch; progress is saved.
6. Add to watchlist, rate and manage subscription.

### 7.3 Admin
1. Log in with MFA.
2. Review creator applications and uploaded content.
3. Monitor users, subscriptions and transactions.
4. Handle complaints and copyright notices.
5. Approve payouts; review reports.

### 7.4 Copyright Complaint
1. Rights holder submits a takedown notice through the complaints form.
2. Admin verifies it and may disable the title temporarily.
3. Creator is notified and may submit a counter-notice.
4. Admin decides; repeat violations lead to strikes and account suspension.

---

## 8. Business and Revenue Model

| Model | Description | Phase |
| :--- | :--- | :--- |
| **Subscription** | Monthly/annual membership | MVP |
| **Creator commission** | Platform percentage of content revenue | MVP |
| **Pay-per-view** | Pay for individual titles | Phase 2 |
| **Rental** | Time-limited access (for example 48 hours after first play) | Phase 2 |
| **Advertising** | Pre/mid/post-roll ads | Phase 2 |
| **Premium exclusive** | Paid-only exclusive titles | Phase 2 |

**MVP revenue share rule (default, admin-configurable):** a configurable percentage of net subscription revenue (after gateway fees and GST) forms the creator pool, distributed by each creator’s share of total watch time in the period. Platform commission rate and pool percentage are set by Super Admin and versioned.

---

## 9. Non-Functional Requirements (Proposed Targets)

| Area | Target |
| :--- | :--- |
| **Availability** | 99.9% monthly for playback and API |
| **Video start time** | p95 under 3 seconds on a 4 Mbps connection |
| **Rebuffering** | Under 1% of playback time |
| **API latency** | p95 under 300 ms (excluding uploads) |
| **Concurrency** | 10,000 concurrent streams at MVP launch; architecture scalable to 100,000+ |
| **Transcoding** | HD title processed within 2x its duration |
| **Backup and recovery** | RPO 1 hour, RTO 4 hours; daily automated backups |
| **Security** | HTTPS/TLS, RBAC, signed expiring stream URLs, hotlink and download protection, rate limiting, audit logs, encryption at rest, OWASP Top 10 testing |
| **Payments** | PCI-DSS compliance via gateway (no card data stored by platform) |
| **Accessibility** | WCAG 2.1 AA for web; subtitles supported |
| **Compatibility** | Responsive web (MVP); Android and iOS (Phase 2); smart TV (Phase 3); latest two versions of major browsers |
| **Observability** | Centralized logging, metrics, alerting, playback-error tracking |

---

## 10. Third-Party Integrations

| Integration | Purpose | Phase |
| :--- | :--- | :--- |
| **Payment gateway** | Payments, e-mandates, refunds | MVP |
| **Cloud object storage** | Master and processed media | MVP |
| **CDN** | Global/India video delivery | MVP |
| **Transcoding service** | HLS ladder generation | MVP |
| **Email service** | Transactional email | MVP |
| **SMS gateway (DLT-registered)** | OTP and alerts | MVP |
| **Analytics** | Product and playback analytics | MVP |
| **KYC/bank verification** | Creator verification | MVP |
| **Push notifications** | Engagement | Phase 2 |
| **Ad server/VAST** | Ad delivery | Phase 2 |
| **DRM provider** | Premium content protection | Phase 3 |

---

## 11. Content Rights, Moderation and Policy
- Creators declare ownership or licensed rights for every title; false declarations can lead to removal and suspension.
- Territory and licensing windows are enforced at playback time.
- Copyright takedown process as in Section 7.4, with strike policy defined by the platform.
- Prohibited content policy (illegal, hateful, sexually explicit involving minors, etc.) is published and enforced by moderators.
- Moderator decisions and reasons are stored for audit.

---

## 12. Legal and Regulatory Compliance (India – verify with counsel)
- **IT Rules 2021 (digital media/OTT code):** self-classification of content by age category (for example U, 7+, 13+, 16+, A), age-appropriate display, grievance redressal mechanism and officer details published in-app.
- **DPDP Act 2023:** informed consent, purpose limitation, data deletion and access requests, verifiable parental consent for children’s data.
- **Payments:** RBI-authorised gateway; recurring payments via the e-mandate framework with pre-debit notification and simple cancellation.
- **Tax:** GST on subscriptions with proper invoices; applicable tax deduction on creator payouts; creator PAN collection.
- **Copyright and intermediary obligations:** takedown handling consistent with the Copyright Act and IT Act.
- **Messaging:** DLT registration for SMS templates.

---

## 13. Phased Scope

### Phase 1 – MVP
- Authentication for creator, viewer and admin (with MFA and RBAC).
- Creator onboarding with KYC; creator dashboard.
- Video upload, transcoding to HLS, thumbnails, subtitles (WebVTT).
- Mandatory moderation and approval workflow; age rating and territory settings.
- Catalog, home, search, filters, watchlist, continue watching.
- Adaptive streaming up to Full HD with signed URLs; concurrent stream limits.
- Free, monthly, annual and premium plans; payment gateway, e-mandates, GST invoices, basic refunds.
- Basic creator revenue share, earnings dashboard and manual payouts.
- Admin dashboard, user/creator/content/subscription/payment management, basic reports.
- Support tickets and copyright complaint handling; email and SMS notifications.
- Responsive web application.

### Phase 2 – Growth
- Android and iOS apps; push notifications.
- Pay-per-view and rental; coupons, trials and promotions; quarterly plans.
- Advertising: advertiser portal, campaigns, VAST ad serving.
- Multiple audio languages, reviews and ratings.
- Multiple profiles, kids profile, parental controls, device management.
- Basic recommendations; advanced analytics and automated payout workflows.

### Phase 3 – Enterprise
- DRM and offline downloads; 4K.
- Live streaming and short-form videos.
- Smart TV apps; advanced recommendation engine.
- Advanced automated moderation; multi-region CDN.
- Multiple creator revenue models; enterprise reporting; multi-tenant support if required.

---

## 14. Indicative Timeline

| Phase | Duration (indicative) |
| :--- | :--- |
| **Design, architecture, DB design** | 4–6 weeks |
| **Phase 1 – MVP** | 5–6 months |
| **Phase 2** | 4–5 months |
| **Phase 3** | 6+ months |

> Estimates assume a dedicated cross-functional team and will be refined after architecture and vendor selection.

---

## 15. Success Metrics (Proposed 6-Month Targets Post-Launch)

| KPI | Initial target (to be validated) |
| :--- | :--- |
| **Registered creators** | 200+ verified |
| **Published titles** | 1,000+ |
| **Monthly Active Users** | 50,000+ |
| **DAU/MAU ratio** | 25%+ |
| **Free-to-paid conversion** | 3–5% |
| **Monthly subscriber churn** | Under 8% |
| **Average watch time per active user** | 3+ hours per week |
| **Video playback failure rate** | Under 1% |
| **Payment success rate** | 90%+ |
| **Creator payout turnaround** | Within 7 days of approval |
| **MRR / ARPU** | Set after pricing is finalized |

---

## 16. Acceptance Criteria (MVP Release)
1. Creators register, complete KYC and manage profiles.
2. Creators upload videos; approved videos publish at the chosen time.
3. Videos transcode to the HLS ladder and play smoothly on supported browsers.
4. Viewers register, browse, search and stream; resume and watchlist work.
5. Subscription payments succeed with correct entitlements, receipts and GST invoices; failed payments and refunds are recorded.
6. Concurrent stream limits and signed-URL protection are enforced.
7. Admins manage users, creators, plans and moderation with role-based permissions verified by tests.
8. Copyright complaints can be received, actioned and audited.
9. Creator earnings are calculated per the configured rule and payouts can be approved and recorded.
10. Basic analytics reports match source data.
11. Non-functional targets in Section 9 are met in load testing at 10,000 concurrent streams.
12. Security testing (OWASP Top 10, penetration test) shows no open critical or high issues.
13. Compliance items in Section 12 are reviewed and signed off by legal.

---

## 17. Assumptions and Dependencies
- Launch in India; INR; English and Hindi, more languages configurable.
- Payment gateway, SMS (DLT), KYC and CDN vendors are selected and onboarded before MVP build completes.
- Creators are responsible for content rights; platform moderation policy is defined before launch.
- Revenue-sharing and commission terms are configurable by administrators.
- Cloud storage and CDN costs are budgeted against the streaming-hours forecast.

---

## 18. Risks and Mitigations

| Risk | Mitigation |
| :--- | :--- |
| **Streaming and CDN cost overrun** | Bitrate ladder tuning, CDN commit pricing, usage alerts |
| **Piracy and unauthorized downloads** | Signed URLs, token expiry, watermarking; DRM in Phase 3 |
| **Copyright disputes** | Rights declaration, takedown workflow, strike policy |
| **Content cold start (few titles)** | Creator incentives, curated launch catalog |
| **Payment failures and recurring-payment friction** | Multiple methods, retry logic, clear notifications |
| **Regulatory changes** | Quarterly legal review; configurable policy modules |
| **No mobile app at MVP in a mobile-first market** | Prioritize PWA-quality responsive web; fast-track Phase 2 apps |

---

## 19. Future Enhancements
AI recommendations, AI-generated subtitles, multi-language dubbing, interactive live streaming, creator live sessions, watch parties, advanced ad marketplace, family accounts.

---

## 20. Glossary
- **OTT:** Delivery of video over the internet directly to viewers.
- **HLS / ABR:** HTTP Live Streaming / adaptive bitrate streaming.
- **Transcoding:** Converting a master file into multiple resolutions and bitrates.
- **CDN:** Content delivery network.
- **VAST:** Standard for video ad serving.
- **DRM:** Digital rights management.
- **MRR / ARPU:** Monthly recurring revenue / average revenue per user.
- **RBAC:** Role-based access control.
- **KYC:** Know Your Customer identity verification.

---

## 21. Final Product Structure
1. **Creator Portal:** Dashboard, Content Studio, Upload Manager, Monetization, Analytics, Profile and Settings.
2. **Viewer Application:** Home, Discover, Search, Title Details, Player, Subscription, Watchlist, Profile.
3. **Admin Panel:** Dashboard, User and Creator Management, Moderation, Subscriptions, Payments and Payouts, Reports, Support, Platform Settings.
4. **Advertiser Portal (Phase 2):** Campaigns, Creatives, Billing, Reports.

> **Next steps:** UI/UX design, technical architecture and vendor selection, database design, and sprint planning for the MVP.
