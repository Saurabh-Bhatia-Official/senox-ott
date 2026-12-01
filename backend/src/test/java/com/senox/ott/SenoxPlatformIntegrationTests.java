package com.senox.ott;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SenoxPlatformIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void endToEndOttLifecyclePasses() throws Exception {
        // 1. Admin login enforces MFA when mfaCode is omitted
        MvcResult adminPreMfa = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "identifier", "admin@senox.in",
                                "password", "SenoxAdmin@2026!"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode preMfaNode = objectMapper.readTree(adminPreMfa.getResponse().getContentAsString()).path("data");
        assertThat(preMfaNode.path("mfaRequired").asBoolean()).isTrue();

        // Admin login with MFA secret
        MvcResult adminLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "identifier", "admin@senox.in",
                                "password", "SenoxAdmin@2026!",
                                "mfaCode", "SENOX-MFA-DEFAULT"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        String adminToken = objectMapper.readTree(adminLogin.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
        assertThat(adminToken).isNotBlank();

        // 2. Register Creator & submit KYC
        MvcResult creatorReg = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "creator1@senox.in",
                                "mobile", "+919800000001",
                                "password", "CreatorPass@123",
                                "fullName", "Aarav Films",
                                "role", "CREATOR",
                                "channelName", "Aarav Originals",
                                "dpdpConsentAccepted", true
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        String creatorToken = objectMapper.readTree(creatorReg.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        MvcResult kycRes = mockMvc.perform(post("/api/v1/creator/kyc")
                        .header("Authorization", "Bearer " + creatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "panNumber", "ABCDE1234F",
                                "bankAccountHolder", "Aarav Films Pvt Ltd",
                                "bankAccountNumber", "123456789012",
                                "bankIfsc", "HDFC0001234",
                                "gstNumber", "27ABCDE1234F1Z5",
                                "agreementVersion", "v1.1",
                                "agreementAccepted", true
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        long creatorProfileId = objectMapper.readTree(kycRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Admin verifies Creator KYC
        mockMvc.perform(post("/api/v1/admin/creators/" + creatorProfileId + "/verify-kyc")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approve", true))))
                .andExpect(status().isOk());

        // 3. Creator checks ImageKit auth & creates content
        mockMvc.perform(get("/api/v1/media/imagekit-auth")
                        .header("Authorization", "Bearer " + creatorToken))
                .andExpect(status().isOk());

        MvcResult contentRes = mockMvc.perform(post("/api/v1/creator/content")
                        .header("Authorization", "Bearer " + creatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("title", "Monsoon Chronicles"),
                                Map.entry("description", "An indie drama set in Mumbai"),
                                Map.entry("contentType", "MOVIE"),
                                Map.entry("categoryId", 1),
                                Map.entry("genreId", 1),
                                Map.entry("primaryLanguageCode", "hi"),
                                Map.entry("ageRating", "U13"),
                                Map.entry("premiumExclusive", false),
                                Map.entry("masterVideoUrl", "https://ik.imagekit.io/senox/videos/monsoon.mp4"),
                                Map.entry("thumbnailUrl", "https://ik.imagekit.io/senox/thumbs/monsoon.jpg"),
                                Map.entry("durationSeconds", 3600),
                                Map.entry("allowedTerritories", "IN"),
                                Map.entry("rightsDeclared", true),
                                Map.entry("submitForReview", true)
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        long contentId = objectMapper.readTree(contentRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Admin approves content
        mockMvc.perform(post("/api/v1/admin/moderation/content/" + contentId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "decision", "APPROVED",
                                "reason", "Meets IT Rules 2021 classification",
                                "featured", true
                        ))))
                .andExpect(status().isOk());

        // 4. Register Viewer, subscribe to Basic (1 stream limit), watch, rate, watchlist
        MvcResult viewerReg = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "viewer1@senox.in",
                                "mobile", "+919800000002",
                                "password", "ViewerPass@123",
                                "fullName", "Priya Sharma",
                                "role", "VIEWER",
                                "dpdpConsentAccepted", true
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        String viewerToken = objectMapper.readTree(viewerReg.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        // Viewer browses catalog
        MvcResult homeRes = mockMvc.perform(get("/api/v1/catalog/home"))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(homeRes.getResponse().getContentAsString()).contains("Monsoon Chronicles");

        // Viewer subscribes to Basic plan (id=2, 1 stream limit)
        mockMvc.perform(post("/api/v1/subscriptions/checkout")
                        .header("Authorization", "Bearer " + viewerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "planId", 2,
                                "paymentMethod", "UPI",
                                "autoRenew", true
                        ))))
                .andExpect(status().isOk());

        // Playback authorization on device 1 succeeds
        mockMvc.perform(post("/api/v1/streaming/authorize")
                        .header("Authorization", "Bearer " + viewerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contentTitleId", contentId,
                                "deviceId", "device-1",
                                "territory", "IN"
                        ))))
                .andExpect(status().isOk());

        // Second concurrent device exceeds Basic limit (429)
        mockMvc.perform(post("/api/v1/streaming/authorize")
                        .header("Authorization", "Bearer " + viewerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contentTitleId", contentId,
                                "deviceId", "device-2",
                                "territory", "IN"
                        ))))
                .andExpect(status().isTooManyRequests());

        // Save watch progress
        mockMvc.perform(post("/api/v1/streaming/progress")
                        .header("Authorization", "Bearer " + viewerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contentTitleId", contentId,
                                "positionSeconds", 1200,
                                "durationSeconds", 3600,
                                "deltaWatchedSeconds", 1200
                        ))))
                .andExpect(status().isOk());

        // 5. Compute creator earnings & verify admin analytics
        MvcResult earningsRes = mockMvc.perform(post("/api/v1/admin/monetization/calculate-period")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(earningsRes.getResponse().getContentAsString()).contains("netEarningInr");

        mockMvc.perform(get("/api/v1/admin/analytics")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        // 6. DPDP Data Export
        MvcResult exportRes = mockMvc.perform(post("/api/v1/account/dpdp/export")
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(exportRes.getResponse().getContentAsString()).contains("viewer1@senox.in");
    }
}
