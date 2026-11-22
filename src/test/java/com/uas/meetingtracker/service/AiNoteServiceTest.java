package com.uas.meetingtracker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uas.meetingtracker.domain.ActionItem;
import com.uas.meetingtracker.domain.Meeting;
import com.uas.meetingtracker.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit test AiNoteService dengan ChatClient di-mock:
 * respons JSON valid, malformed, field hilang, dan error API.
 */
class AiNoteServiceTest {

    private ChatClient chatClient;
    private AiNoteService service;

    @BeforeEach
    void setUp() {
        chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        service = new AiNoteService(chatClient, new ObjectMapper());
    }

    private Meeting newMeeting() {
        return new Meeting("Rapat UAS", "Budi: kita setuju pakai Gemini. Sari: saya buat ERD minggu ini.", new User());
    }

    private void stubContent(String content) {
        when(chatClient.prompt().user(anyString()).call().content()).thenReturn(content);
    }

    @Test
    void validJsonFillsSummaryDecisionsAndActions() {
        stubContent("""
            {
              "summary": "Rapat menyetujui penggunaan Gemini.",
              "decisions": ["Pakai model gratis"],
              "actionItems": [
                {"description": "Buat ERD", "pic": "Sari"},
                {"description": "Setel API key", "pic": null}
              ]
            }
            """);

        Meeting meeting = newMeeting();
        AiNoteService.NoteResult result = service.generateNotes(meeting);

        assertThat(result.success()).isTrue();
        assertThat(meeting.getSummary()).contains("Gemini");
        assertThat(meeting.getDecisions()).hasSize(1);
        assertThat(meeting.getActionItems()).hasSize(2);
        assertThat(meeting.getActionItems().get(0).getPic()).isEqualTo("Sari");
        assertThat(meeting.getActionItems().get(1).getPic()).isNull();
        assertThat(meeting.getActionItems().get(0).getDescription()).isEqualTo("Buat ERD");
    }

    @Test
    void jsonWrappedInMarkdownFenceIsParsed() {
        stubContent("```json\n{\"summary\":\"Ringkas\",\"decisions\":[],\"actionItems\":[]}\n```");

        Meeting meeting = newMeeting();
        AiNoteService.NoteResult result = service.generateNotes(meeting);

        assertThat(result.success()).isTrue();
        assertThat(meeting.getSummary()).isEqualTo("Ringkas");
    }

    @Test
    void malformedJsonFallsBackToRawSummaryWithoutCrashing() {
        stubContent("Ini bukan JSON, hanya teks biasa.");

        Meeting meeting = newMeeting();
        AiNoteService.NoteResult result = service.generateNotes(meeting);

        assertThat(result.success()).isFalse();
        assertThat(meeting.getSummary()).isEqualTo("Ini bukan JSON, hanya teks biasa.");
        assertThat(meeting.getActionItems()).isEmpty();
        assertThat(meeting.getDecisions()).isEmpty();
    }

    @Test
    void missingFieldsAreTolerated() {
        stubContent("{\"summary\":\"Hanya ringkasan\"}");

        Meeting meeting = newMeeting();
        AiNoteService.NoteResult result = service.generateNotes(meeting);

        assertThat(result.success()).isTrue();
        assertThat(meeting.getSummary()).isEqualTo("Hanya ringkasan");
        assertThat(meeting.getDecisions()).isEmpty();
        assertThat(meeting.getActionItems()).isEmpty();
    }

    @Test
    void apiErrorReturnsFriendlyFailureMessage() {
        when(chatClient.prompt().user(anyString()).call().content())
                .thenThrow(new RuntimeException("401 API key not valid"));

        Meeting meeting = newMeeting();
        AiNoteService.NoteResult result = service.generateNotes(meeting);

        assertThat(result.success()).isFalse();
        assertThat(result.message()).contains("GEMINI_API_KEY");
        assertThat(meeting.getSummary()).isNull();
    }

    @Test
    void emptyAiResponseReturnsFailure() {
        stubContent("   ");

        Meeting meeting = newMeeting();
        AiNoteService.NoteResult result = service.generateNotes(meeting);

        assertThat(result.success()).isFalse();
    }
}