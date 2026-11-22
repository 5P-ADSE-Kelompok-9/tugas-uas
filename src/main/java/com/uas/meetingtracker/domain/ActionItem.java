package com.uas.meetingtracker.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Tindak lanjut rapat: deskripsi tugas + PIC (penanggung jawab) + status selesai.
 */
@Entity
@Table(name = "action_items")
public class ActionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 500)
    private String description;

    /** Penanggung jawab; boleh kosong jika AI tidak menemukan PIC eksplisit. */
    @Column(length = 150)
    private String pic;

    @Column(nullable = false)
    private boolean done;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meeting_id", nullable = false)
    private Meeting meeting;

    public ActionItem() {
    }

    public ActionItem(String description, String pic) {
        this.description = description;
        this.pic = pic;
        this.done = false;
    }

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public Meeting getMeeting() {
        return meeting;
    }

    public void setMeeting(Meeting meeting) {
        this.meeting = meeting;
    }
}