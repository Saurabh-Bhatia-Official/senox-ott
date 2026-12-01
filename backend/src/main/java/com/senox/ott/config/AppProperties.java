package com.senox.ott.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "senox")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Cors cors = new Cors();
    private ImageKit imagekit = new ImageKit();
    private Payments payments = new Payments();
    private Sms sms = new Sms();
    private Stream stream = new Stream();

    public Jwt getJwt() { return jwt; }
    public void setJwt(Jwt jwt) { this.jwt = jwt; }
    public Cors getCors() { return cors; }
    public void setCors(Cors cors) { this.cors = cors; }
    public ImageKit getImagekit() { return imagekit; }
    public void setImagekit(ImageKit imagekit) { this.imagekit = imagekit; }
    public Payments getPayments() { return payments; }
    public void setPayments(Payments payments) { this.payments = payments; }
    public Sms getSms() { return sms; }
    public void setSms(Sms sms) { this.sms = sms; }
    public Stream getStream() { return stream; }
    public void setStream(Stream stream) { this.stream = stream; }

    public static class Jwt {
        private String secret;
        private long accessExpirationMs = 86400000L;
        private long refreshExpirationMs = 604800000L;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public long getAccessExpirationMs() { return accessExpirationMs; }
        public void setAccessExpirationMs(long accessExpirationMs) { this.accessExpirationMs = accessExpirationMs; }
        public long getRefreshExpirationMs() { return refreshExpirationMs; }
        public void setRefreshExpirationMs(long refreshExpirationMs) { this.refreshExpirationMs = refreshExpirationMs; }
    }

    public static class Cors {
        private String allowedOrigins = "*";

        public String getAllowedOrigins() { return allowedOrigins; }
        public void setAllowedOrigins(String allowedOrigins) { this.allowedOrigins = allowedOrigins; }
    }

    public static class ImageKit {
        private String publicKey = "";
        private String privateKey = "";
        private String urlEndpoint = "https://ik.imagekit.io/senox";
        private String uploadUrl = "https://upload.imagekit.io/api/v1/files/upload";
        private long signedUrlTtlSeconds = 3600L;

        public String getPublicKey() { return publicKey; }
        public void setPublicKey(String publicKey) { this.publicKey = publicKey; }
        public String getPrivateKey() { return privateKey; }
        public void setPrivateKey(String privateKey) { this.privateKey = privateKey; }
        public String getUrlEndpoint() { return urlEndpoint; }
        public void setUrlEndpoint(String urlEndpoint) { this.urlEndpoint = urlEndpoint; }
        public String getUploadUrl() { return uploadUrl; }
        public void setUploadUrl(String uploadUrl) { this.uploadUrl = uploadUrl; }
        public long getSignedUrlTtlSeconds() { return signedUrlTtlSeconds; }
        public void setSignedUrlTtlSeconds(long signedUrlTtlSeconds) { this.signedUrlTtlSeconds = signedUrlTtlSeconds; }
    }

    public static class Payments {
        private String provider = "RAZORPAY_ADAPTER";
        private String keyId = "";
        private String keySecret = "";
        private String webhookSecret = "";
        private double gstRatePercent = 18.0;

        public String getProvider() { return provider; }
        public void setProvider(String provider) { this.provider = provider; }
        public String getKeyId() { return keyId; }
        public void setKeyId(String keyId) { this.keyId = keyId; }
        public String getKeySecret() { return keySecret; }
        public void setKeySecret(String keySecret) { this.keySecret = keySecret; }
        public String getWebhookSecret() { return webhookSecret; }
        public void setWebhookSecret(String webhookSecret) { this.webhookSecret = webhookSecret; }
        public double getGstRatePercent() { return gstRatePercent; }
        public void setGstRatePercent(double gstRatePercent) { this.gstRatePercent = gstRatePercent; }
    }

    public static class Sms {
        private String dltEntityId = "";
        private String providerUrl = "";
        private String apiKey = "";

        public String getDltEntityId() { return dltEntityId; }
        public void setDltEntityId(String dltEntityId) { this.dltEntityId = dltEntityId; }
        public String getProviderUrl() { return providerUrl; }
        public void setProviderUrl(String providerUrl) { this.providerUrl = providerUrl; }
        public String getApiKey() { return apiKey; }
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    }

    public static class Stream {
        private String baseCdnUrl = "https://ik.imagekit.io/senox";
        private String signedSecret = "senox-stream-hmac-secret-2026";

        public String getBaseCdnUrl() { return baseCdnUrl; }
        public void setBaseCdnUrl(String baseCdnUrl) { this.baseCdnUrl = baseCdnUrl; }
        public String getSignedSecret() { return signedSecret; }
        public void setSignedSecret(String signedSecret) { this.signedSecret = signedSecret; }
    }
}
