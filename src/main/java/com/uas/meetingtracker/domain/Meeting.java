package com.uas.meetingtracker.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Notulen rapat: menyimpan transkrip asli, ringkasan, dan keputusan yang dihasilkan AI,
 * serta daftar action item.
 */
@Entity
@Table(name = "meetings")
public class Meeting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 200)
    private String title;

    /** Transkrip asli yang ditempel pengguna. */
    @NotBlank
    @Lob
    @Column(nullable = false, columnDefinition = "CLOB")
    private String transcript;

    /** Ringkasan + keputusan hasil AI (teks). */
    @Lob
    @Column(columnDefinition = "CLOB")
    private String summary;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "meeting", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ActionItem> actionItems = new ArrayList<>();

    @OneToMany(mappedBy = "meeting", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Decision> decisions = new ArrayList<>();

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public Meeting() {
    }

    public Meeting(String title, String transcript, User user) {
        this.title = title;
        this.transcript = transcript;
        this.user = user;
    }

    /** Tambah action item dan jaga konsistensi dua arah. */
    public void addActionItem(ActionItem item) {
        item.setMeeting(this);
        this.actionItems.add(item);
    }

    /** Tambah keputusan dan jaga konsistensi dua arah. */
    public void addDecision(Decision decision) {
        decision.setMeeting(this);
        this.decisions.add(decision);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTranscript() {
        return transcript;
    }

    public void setTranscript(String transcript) {
        this.transcript = transcript;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<ActionItem> getActionItems() {
        return actionItems;
    }

    public void setActionItems(List<ActionItem> actionItems) {
        this.actionItems = actionItems;
    }

    public List<Decision> getDecisions() {
        return decisions;
    }

    public void setDecisions(List<Decision> decisions) {
        this.decisions = decisions;
    }
}