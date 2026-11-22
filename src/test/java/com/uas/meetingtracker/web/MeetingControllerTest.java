package com.uas.meetingtracker.web;

import com.uas.meetingtracker.domain.Meeting;
import com.uas.meetingtracker.domain.User;
import com.uas.meetingtracker.service.AiNoteService;
import com.uas.meetingtracker.service.MeetingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MeetingController.class)
class MeetingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MeetingService meetingService;

    @MockBean
    private AiNoteService aiNoteService;

    private Meeting sampleMeeting(long id) {
        Meeting m = new Meeting("Rapat UAS", "Transkrip...", new User("Demo", "d@x"));
        m.setSummary("Ringkasan.");
        m.addActionItem(new com.uas.meetingtracker.domain.ActionItem("Buat ERD", "Sari"));
        m.addDecision(new com.uas.meetingtracker.domain.Decision("Pakai Gemini"));
        m.setCreatedAt(java.time.LocalDateTime.now());
        return m;
    }

    @Test
    void getIndexRendersForm() throws Exception {
        when(meetingService.listAll()).thenReturn(List.of());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("meetingForm"));
    }

    @Test
    void postValidRedirectsToDetail() throws Exception {
        when(meetingService.save(any(Meeting.class))).thenAnswer(inv -> {
            Meeting m = inv.getArgument(0);
            ReflectionTestUtils.setField(m, "id", 7L);
            return m;
        });
        when(aiNoteService.generateNotes(any(Meeting.class)))
                .thenReturn(AiNoteService.NoteResult.ok());

        mockMvc.perform(post("/meetings")
                        .param("title", "Rapat")
                        .param("transcript", "Isi transkrip"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/meetings/7"))
                .andExpect(flash().attributeExists("success"));
    }

    @Test
    void postValidButAiFailsStillSavesAndFlashesWarning() throws Exception {
        when(meetingService.save(any(Meeting.class))).thenAnswer(inv -> {
            Meeting m = inv.getArgument(0);
            ReflectionTestUtils.setField(m, "id", 8L);
            return m;
        });
        when(aiNoteService.generateNotes(any(Meeting.class)))
                .thenReturn(AiNoteService.NoteResult.fail("Layanan AI tidak dapat dihubungi."));

        mockMvc.perform(post("/meetings")
                        .param("title", "Rapat")
                        .param("transcript", "Isi transkrip"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/meetings/8"))
                .andExpect(flash().attributeExists("warning"));

        verify(meetingService).save(any(Meeting.class)); // transkrip tetap disimpan
    }

    @Test
    void postBlankReRendersFormWithErrors() throws Exception {
        when(meetingService.listAll()).thenReturn(List.of());

        mockMvc.perform(post("/meetings")
                        .param("title", "")
                        .param("transcript", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().hasErrors());
    }

    @Test
    void getListRendersMeetings() throws Exception {
        when(meetingService.listAll()).thenReturn(List.of(sampleMeeting(1L)));

        mockMvc.perform(get("/meetings"))
                .andExpect(status().isOk())
                .andExpect(view().name("meetings"))
                .andExpect(model().attributeExists("meetings"));
    }

    @Test
    void getDetailRendersMeeting() throws Exception {
        when(meetingService.findById(3L)).thenReturn(Optional.of(sampleMeeting(3L)));

        mockMvc.perform(get("/meetings/{id}", 3L))
                .andExpect(status().isOk())
                .andExpect(view().name("meeting-detail"))
                .andExpect(model().attributeExists("meeting"));
    }

    @Test
    void getMissingDetailRedirectsToHistory() throws Exception {
        when(meetingService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/meetings/{id}", 99L))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/meetings"));
    }
}