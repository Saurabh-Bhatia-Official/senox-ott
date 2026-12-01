package com.senox.ott.moderation;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "moderation_decisions")
public class ModerationDecision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "content_title_id", nullable = false)
    private Long contentTitleId;
    @Column(name = "moderator_user_id", nullable = false)
    private Long moderatorUserId;
    @Column(nullable = false)
    private String decision;
    @Column(columnDefinition = "TEXT")
    private String reason;
    @Column(columnDefinition = "TEXT")
    private String notes;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getContentTitleId() { return contentTitleId; }
    public void setContentTitleId(Long contentTitleId) { this.contentTitleId = contentTitleId; }
    public Long getModeratorUserId() { return moderatorUserId; }
    public void setModeratorUserId(Long moderatorUserId) { this.moderatorUserId = moderatorUserId; }
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
