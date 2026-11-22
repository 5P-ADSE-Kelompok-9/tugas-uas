package com.uas.meetingtracker.web;

import jakarta.validation.constraints.NotBlank;

/**
 * Form input pembuatan meeting dari UI.
 */
public class MeetingForm {

    @NotBlank(message = "Judul wajib diisi")
    private String title;

    @NotBlank(message = "Transkrip wajib diisi")
    private String transcript;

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
}