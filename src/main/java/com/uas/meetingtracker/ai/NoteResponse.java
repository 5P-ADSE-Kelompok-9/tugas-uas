package com.uas.meetingtracker.ai;

import java.util.ArrayList;
import java.util.List;

/**
 * Hasil terstruktur dari model AI (dipetakan dari JSON melalui Jackson).
 * Semua field defensif: null dianggap kosong agar aman terhadap respons tak lengkap.
 */
public class NoteResponse {

    private String summary;
    private List<String> decisions = new ArrayList<>();
    private List<ActionItemDto> actionItems = new ArrayList<>();

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<String> getDecisions() {
        return decisions == null ? new ArrayList<>() : decisions;
    }

    public void setDecisions(List<String> decisions) {
        this.decisions = decisions;
    }

    public List<ActionItemDto> getActionItems() {
        return actionItems == null ? new ArrayList<>() : actionItems;
    }

    public void setActionItems(List<ActionItemDto> actionItems) {
        this.actionItems = actionItems;
    }

    /** Satu tindak lanjut dari AI. */
    public static class ActionItemDto {
        private String description;
        private String pic;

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
    }
}