package com.uas.meetingtracker.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Form input pembuatan meeting dari UI.
 */
public class MeetingForm {

    @NotBlank(message = "Judul wajib diisi")
    @Size(max = 200, message = "Judul maksimal 200 karakter")
    private String title;

    @NotBlank(message = "Transkrip wajib diisi")
    @Size(max = 50000, message = "Transkrip maksimal 50.000 karakter")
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