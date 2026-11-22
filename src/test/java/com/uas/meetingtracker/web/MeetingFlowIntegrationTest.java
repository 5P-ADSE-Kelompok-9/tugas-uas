package com.uas.meetingtracker.web;

import com.uas.meetingtracker.domain.Meeting;
import com.uas.meetingtracker.service.MeetingService;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integrasi end-to-end lewat controller NYATA + AiNoteService nyata +
 * MeetingService nyata + H2 in-memory. Hanya ChatClient (Gemini) yang di-mock,
 * sehingga jalur simpan-poster-benar (bukan mock MeetingService) teruji:
 * action item & keputusan dari output AI harus benar-benar tersimpan ke DB.
 *
 * <p>Serve as regression guard untuk bug "save sebelum generateNotes".
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:meetingflow;DB_CLOSE_DELAY=-1",
        "spring.ai.google.genai.api-key=not-configured"
})
@AutoConfigureMockMvc
class MeetingFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MeetingService meetingService;

    @MockBean(answer = Answers.RETURNS_DEEP_STUBS)
    private ChatClient chatClient;

    @Test
    void postThroughRealStackPersistsAiOutputToDatabase() throws Exception {
        String aiJson = """
            {
              "summary": "Rapat menyetujui penggunaan Gemini.",
              "decisions": ["Pakai model gratis"],
              "actionItems": [
                {"description": "Buat ERD", "pic": "Sari"}
              ]
            }
            """;
        when(chatClient.prompt().user(anyString()).call().content()).thenReturn(aiJson);

        mockMvc.perform(post("/meetings")
                        .param("title", "Rapat Integrasi")
                        .param("transcript", "Budi setuju pakai Gemini. Sari buat ERD."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/meetings/*"));

        List<Meeting> all = meetingService.listAll();
        assertThat(all).hasSize(1);
        Meeting saved = meetingService.findById(all.get(0).getId()).orElseThrow();
        assertThat(saved.getTitle()).isEqualTo("Rapat Integrasi");
        assertThat(saved.getUser()).isNotNull();
        assertThat(saved.getSummary()).contains("Gemini");
        assertThat(saved.getDecisions()).hasSize(1);
        assertThat(saved.getDecisions().get(0).getDescription()).contains("gratis");
        assertThat(saved.getActionItems()).hasSize(1);
        assertThat(saved.getActionItems().get(0).getDescription()).isEqualTo("Buat ERD");
        assertThat(saved.getActionItems().get(0).getPic()).isEqualTo("Sari");
    }
}