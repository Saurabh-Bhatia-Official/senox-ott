package com.senox.ott.media;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.senox.ott.common.ApiException;
import com.senox.ott.config.AppProperties;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class ImageKitService {

    private final AppProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public ImageKitService(AppProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.create();
    }

    public Map<String, Object> generateClientUploadAuth() {
        String token = UUID.randomUUID().toString();
        long expire = Instant.now().plusSeconds(1800).getEpochSecond();
        String privateKey = properties.getImagekit().getPrivateKey();
        String signature = "";
        boolean liveConfigured = privateKey != null && !privateKey.isBlank();
        if (liveConfigured) {
            signature = hmacHex("HmacSHA1", token + expire, privateKey);
        }
        Map<String, Object> auth = new LinkedHashMap<>();
        auth.put("token", token);
        auth.put("expire", expire);
        auth.put("signature", signature);
        auth.put("publicKey", properties.getImagekit().getPublicKey());
        auth.put("urlEndpoint", properties.getImagekit().getUrlEndpoint());
        auth.put("uploadUrl", properties.getImagekit().getUploadUrl());
        auth.put("liveConfigured", liveConfigured);
        return auth;
    }

    public Map<String, Object> uploadFile(MultipartFile file, String folder) {
        String privateKey = properties.getImagekit().getPrivateKey();
        if (privateKey == null || privateKey.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "ImageKit private key is not configured. Set IMAGEKIT_PRIVATE_KEY to enable direct server uploads.");
        }
        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename() == null ? "upload.bin" : file.getOriginalFilename();
                }
            });
            body.add("fileName", file.getOriginalFilename() == null ? "media-" + System.currentTimeMillis() : file.getOriginalFilename());
            body.add("folder", folder == null || folder.isBlank() ? "/senox" : folder);
            body.add("useUniqueFileName", "true");

            String basicAuth = Base64.getEncoder()
                    .encodeToString((privateKey + ":").getBytes(StandardCharsets.UTF_8));

            String responseJson = restClient.post()
                    .uri(properties.getImagekit().getUploadUrl())
                    .header(HttpHeaders.AUTHORIZATION, "Basic " + basicAuth)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(responseJson);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("fileId", root.path("fileId").asText());
            result.put("url", root.path("url").asText());
            result.put("thumbnailUrl", root.path("thumbnailUrl").asText(root.path("url").asText()));
            result.put("name", root.path("name").asText());
            result.put("size", root.path("size").asLong());
            return result;
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "ImageKit upload failed: " + ex.getMessage());
        }
    }

    public String signPlaybackUrl(String rawUrl, String streamTokenId) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return "";
        }
        long expiryEpoch = Instant.now().plusSeconds(properties.getImagekit().getSignedUrlTtlSeconds()).getEpochSecond();
        String endpoint = properties.getImagekit().getUrlEndpoint();
        String privateKey = properties.getImagekit().getPrivateKey();

        if (endpoint != null && !endpoint.isBlank() && rawUrl.startsWith(endpoint)
                && privateKey != null && !privateKey.isBlank()) {
            String relativePath = rawUrl.substring(endpoint.length());
            if (relativePath.startsWith("/")) {
                relativePath = relativePath.substring(1);
            }
            String toSign = relativePath + expiryEpoch;
            String ikSig = hmacHex("HmacSHA1", toSign, privateKey);
            String sep = rawUrl.contains("?") ? "&" : "?";
            return rawUrl + sep + "ik-t=" + expiryEpoch + "&ik-s=" + ikSig;
        }

        String sig = hmacHex("HmacSHA256", rawUrl + "|" + expiryEpoch + "|" + streamTokenId,
                properties.getStream().getSignedSecret());
        String sep = rawUrl.contains("?") ? "&" : "?";
        return rawUrl + sep + "exp=" + expiryEpoch + "&token=" + streamTokenId + "&sig=" + sig;
    }

    public String buildHlsManifestFromMaster(String masterUrl) {
        if (masterUrl == null || masterUrl.isBlank()) {
            return "";
        }
        if (masterUrl.endsWith(".m3u8")) {
            return masterUrl;
        }
        String endpoint = properties.getImagekit().getUrlEndpoint();
        if (endpoint != null && !endpoint.isBlank() && masterUrl.startsWith(endpoint)) {
            return masterUrl + (masterUrl.contains("?") ? "&" : "?") + "tr=sr-360_480_720_1080";
        }
        return masterUrl;
    }

    private String hmacHex(String algorithm, String payload, String secret) {
        try {
            Mac mac = Mac.getInstance(algorithm);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algorithm));
            byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(raw);
        } catch (Exception ex) {
            throw new IllegalStateException("HMAC computation failed", ex);
        }
    }
}
