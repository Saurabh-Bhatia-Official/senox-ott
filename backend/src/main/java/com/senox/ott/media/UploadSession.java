package com.senox.ott.media;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "upload_sessions")
public class UploadSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "creator_id", nullable = false)
    private Long creatorId;
    @Column(name = "file_name", nullable = false)
    private String fileName;
    @Column(name = "mime_type", nullable = false)
    private String mimeType;
    @Column(name = "total_size_bytes", nullable = false)
    private long totalSizeBytes;
    @Column(name = "uploaded_bytes", nullable = false)
    private long uploadedBytes = 0L;
    @Column(name = "chunk_count", nullable = false)
    private int chunkCount = 1;
    @Column(nullable = false)
    private String status = "INITIATED";
    @Column(name = "imagekit_file_id")
    private String imagekitFileId;
    @Column(name = "imagekit_url", columnDefinition = "TEXT")
    private String imagekitUrl;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    public long getTotalSizeBytes() { return totalSizeBytes; }
    public void setTotalSizeBytes(long totalSizeBytes) { this.totalSizeBytes = totalSizeBytes; }
    public long getUploadedBytes() { return uploadedBytes; }
    public void setUploadedBytes(long uploadedBytes) { this.uploadedBytes = uploadedBytes; }
    public int getChunkCount() { return chunkCount; }
    public void setChunkCount(int chunkCount) { this.chunkCount = chunkCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getImagekitFileId() { return imagekitFileId; }
    public void setImagekitFileId(String imagekitFileId) { this.imagekitFileId = imagekitFileId; }
    public String getImagekitUrl() { return imagekitUrl; }
    public void setImagekitUrl(String imagekitUrl) { this.imagekitUrl = imagekitUrl; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
