-- Reference categories, genres, languages, plans, revenue share rules, and regulatory compliance configuration

INSERT INTO categories (name, slug, display_order, active) VALUES
('Movies', 'movies', 1, TRUE),
('Web Series', 'web-series', 2, TRUE),
('Short Films', 'short-films', 3, TRUE),
('Documentaries', 'documentaries', 4, TRUE),
('Educational', 'educational', 5, TRUE),
('Music Videos', 'music-videos', 6, TRUE);

INSERT INTO genres (name, slug, active) VALUES
('Drama', 'drama', TRUE),
('Thriller', 'thriller', TRUE),
('Comedy', 'comedy', TRUE),
('Action', 'action', TRUE),
('Sci-Fi', 'sci-fi', TRUE),
('Documentary', 'documentary', TRUE),
('Music', 'music', TRUE),
('Kids & Family', 'kids-family', TRUE);

INSERT INTO content_languages (code, name, native_name, active) VALUES
('en', 'English', 'English', TRUE),
('hi', 'Hindi', 'हिन्दी', TRUE),
('ta', 'Tamil', 'தமிழ்', TRUE),
('te', 'Telugu', 'తెలుగు', TRUE),
('mr', 'Marathi', 'मराठी', TRUE),
('bn', 'Bengali', 'বাংলা', TRUE);

INSERT INTO subscription_plans (code, name, description, tier_level, billing_cycle, price_inr, max_resolution, max_concurrent_streams, includes_premium_exclusive, trial_days, active) VALUES
('FREE', 'Free Tier', 'Ad-supported access to free catalog in SD', 'FREE', 'FREE', 0.00, 'SD', 1, FALSE, 0, TRUE),
('BASIC_MONTHLY', 'Basic Monthly', 'HD streaming on 1 screen', 'BASIC', 'MONTHLY', 149.00, 'HD', 1, FALSE, 0, TRUE),
('STANDARD_MONTHLY', 'Standard Monthly', 'Full HD streaming on 2 concurrent screens', 'STANDARD', 'MONTHLY', 299.00, 'FULL_HD', 2, FALSE, 7, TRUE),
('PREMIUM_MONTHLY', 'Premium Monthly', 'Highest resolution, 4 concurrent streams, and Premium Exclusive titles', 'PREMIUM', 'MONTHLY', 499.00, 'UHD_4K', 4, TRUE, 7, TRUE),
('PREMIUM_ANNUAL', 'Premium Annual', 'Annual Premium membership with 4 streams and Premium Exclusive access', 'PREMIUM', 'ANNUAL', 4499.00, 'UHD_4K', 4, TRUE, 14, TRUE);

INSERT INTO revenue_share_rules (version_number, creator_pool_percent, platform_commission_percent, tds_percent, min_payout_threshold_inr, active) VALUES
(1, 50.00, 30.00, 10.00, 1000.00, TRUE);

INSERT INTO platform_config (config_key, config_value, description) VALUES
('platform.name', 'Senox OTT', 'Platform brand display name'),
('platform.currency', 'INR', 'Platform billing currency'),
('platform.gst_number', '27AABCS1429B1Z5', 'Platform GSTIN for viewer tax invoices'),
('legal.grievance_officer_name', 'Grievance Redressal Officer (India)', 'IT Rules 2021 designated Grievance Officer name'),
('legal.grievance_officer_email', 'grievance@senox.in', 'IT Rules 2021 Grievance Officer email'),
('legal.grievance_officer_address', 'Bengaluru, Karnataka, India', 'IT Rules 2021 Grievance Officer office address'),
('legal.terms_version', 'v1.1', 'Current Terms of Service version'),
('legal.privacy_version', 'v1.1', 'Current DPDP Privacy Policy version'),
('creator.agreement_version', 'v1.1', 'Current Creator Rights & Monetization Agreement version'),
('streaming.max_upload_bytes', '21474836480', 'Maximum single video upload size (20 GB)');
