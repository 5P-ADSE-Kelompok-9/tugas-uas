package com.uas.meetingtracker.service;

import com.uas.meetingtracker.domain.ActionItem;
import com.uas.meetingtracker.domain.Decision;
import com.uas.meetingtracker.domain.Meeting;
import com.uas.meetingtracker.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Membuktikan hasil AI (ringkasan, keputusan, action item) benar-benar tersimpan
 * ke database lewat MeetingService.save (jalur nyata, bukan mock), dengan H2 in-memory.
 * Meniru alur controller: susun meeting -> (AI mengisi) -> save sekali -> reload.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:meetingpersist;DB_CLOSE_DELAY=-1"
})
class MeetingPersistenceIntegrationTest {

    @Autowired
    private MeetingService meetingService;

    @Test
    void savePersistsSummaryDecisionsAndActionItems() {
        Meeting meeting = new Meeting("Rapat UAS", "Transkrip rapat...", null);
        // Simulasi hasil AiNoteService:
        meeting.setSummary("Ringkasan rapat.");
        meeting.addDecision(new Decision("Pakai Gemini"));
        meeting.addActionItem(new ActionItem("Buat ERD", "Sari"));
        meeting.addActionItem(new ActionItem("Setel API key", null));

        Meeting saved = meetingService.save(meeting);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getUser()).isNotNull(); // user default terisi
        assertThat(saved.getCreatedAt()).isNotNull();

        Meeting reloaded = meetingService.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getSummary()).isEqualTo("Ringkasan rapat.");
        assertThat(reloaded.getDecisions()).hasSize(1);
        assertThat(reloaded.getActionItems()).hasSize(2);
        assertThat(reloaded.getActionItems().get(0).getPic()).isEqualTo("Sari");
        assertThat(reloaded.getActionItems().get(1).getPic()).isNull();
        assertThat(reloaded.getTranscript()).isEqualTo("Transkrip rapat...");
    }
}