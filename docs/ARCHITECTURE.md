# Architecture Overview

## Stack
- **Frontend:** Flutter (Dart 3.12+) supporting Web, Windows, Linux, macOS, Android, and iOS (`frontend/`).
- **Backend:** Java 21 / Spring Boot 3.4.5 REST API with Spring Security JWT, RBAC, and Flyway (`backend/`).
- **Database:** Neon PostgreSQL (`NEON_DATABASE_URL`) with H2 PostgreSQL-compatibility mode for isolated CI tests.
- **Media Storage & CDN:** ImageKit.io (`IMAGEKIT_PUBLIC_KEY`, `IMAGEKIT_PRIVATE_KEY`, `IMAGEKIT_URL_ENDPOINT`) for direct/proxy uploads and HMAC-signed expiring playback URLs.

## Backend Modules (`com.senox.ott`)
1. `auth` & `user`: Registration, Email/Mobile OTP, Password Reset, JWT + Refresh Token rotation, Admin mandatory MFA, Admin RBAC sub-roles (`SUPER_ADMIN`, `CONTENT_MODERATOR`, `FINANCE_MANAGER`, `SUPPORT_AGENT`, `MARKETING_MANAGER`), multi-profile & kids parental PIN, device session revocation, DPDP Act 2023 data export & account deletion.
2. `creator`: Channel profile, India KYC (PAN, Bank Account, IFSC, GSTIN), versioned creator agreement, follow/unfollow, strike tracking.
3. `catalog`: Categories, Genres, Languages, Content Titles, Seasons, Episodes, WebVTT/SRT Subtitles, Audio Tracks, Territory & Licensing Window filtering, scheduled publisher job.
4. `media`: ImageKit.io upload auth signature generator, multipart upload proxy, resumable upload sessions (up to 20 GB MP4/MOV/MKV), HLS ABR transcode job tracking, signed expiring stream URLs.
5. `streaming` & `engagement`: Playback authorization (territory, licensing window, age rating, Premium Exclusive, PPV/Rental 48h window, concurrent stream limits), active stream heartbeat, cross-device watch history/resume, watchlist, ratings/reviews, playback telemetry.
6. `subscription`, `payment`, `monetization`: Plans, Coupons, UPI/Card/NetBanking/Wallet checkout, 18% GST calculation & invoice numbering, RBI e-mandates, refunds, versioned revenue share rules, watch-time creator pool distribution, TDS deduction, Finance payout approvals.
7. `moderation`, `support`, `advertising`, `analytics`, `notification`, `platform`: Moderation queue & audit decisions, Copyright takedown/counter-notice/3-strike suspension, Support tickets & IT Rules 2021 Grievance Officer SLA, VAST 4.0 XML ad serving with frequency capping, Creator/Admin analytics & recommendations, Email/DLT-SMS/Push/In-app notifications.
