package com.uas.meetingtracker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uas.meetingtracker.ai.NoteResponse;
import com.uas.meetingtracker.ai.Prompts;
import com.uas.meetingtracker.domain.ActionItem;
import com.uas.meetingtracker.domain.Decision;
import com.uas.meetingtracker.domain.Meeting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Menghasilkan notulen (ringkasan, keputusan, action item) dari transkrip rapat
 * menggunakan satu panggilan AI (hemat kuota). Semua output Bahasa Indonesia.
 *
 * <p>Menangani respons malformed / field hilang / error API dengan aman, dan
 * tidak pernah melempar exception mentah ke lapisan UI.
 */
@Service
public class AiNoteService {

    private static final Logger log = LoggerFactory.getLogger(AiNoteService.class);

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public AiNoteService(ChatClient chatClient, ObjectMapper objectMapper) {
        this.chatClient = chatClient;
        this.objectMapper = objectMapper;
    }

    /**
     * Hasil pemanggilan AI: apakah berhasil, plus pesan ramah untuk ditampilkan.
     */
    public record NoteResult(boolean success, String message) {
        public static NoteResult ok() {
            return new NoteResult(true, "Notulen berhasil dibuat.");
        }

        public static NoteResult fail(String message) {
            return new NoteResult(false, message);
        }
    }

    /**
     * Mengisi meeting (summary, decisions, actionItems) dari transkripnya.
     *
     * @return hasil dengan status & pesan yang aman ditampilkan ke UI.
     */
    public NoteResult generateNotes(Meeting meeting) {
        String prompt = Prompts.buildGenerateNotesPrompt(meeting.getTranscript());

        String raw;
        try {
            raw = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception ex) {
            // Mencakup API key kosong, error jaringan, kuota habis, dll.
            log.warn("Pemanggilan AI gagal: {}", ex.getMessage());
            return NoteResult.fail(
                    "Layanan AI tidak dapat dihubungi. Periksa GEMINI_API_KEY dan koneksi internet. "
                            + "Transkrip tetap tersimpan.");
        }

        if (raw == null || raw.isBlank()) {
            return NoteResult.fail("AI mengembalikan respons kosong. Transkrip tetap tersimpan.");
        }

        NoteResponse parsed;
        try {
            parsed = objectMapper.readValue(cleanJson(raw), NoteResponse.class);
        } catch (Exception ex) {
            // JSON malformed / bukan JSON: simpan mentah sebagai ringkasan, jangan crash.
            log.warn("Respons AI bukan JSON valid: {}", ex.getMessage());
            meeting.setSummary(raw.trim());
            return NoteResult.fail(
                    "Format respons AI tidak terbaca, sehingga ringkasan disimpan apa adanya. "
                            + "Action item & keputusan tidak diekstrak.");
        }

        meeting.setSummary(parsed.getSummary() != null ? truncate(parsed.getSummary().trim(), 100000) : "");

        for (String decision : parsed.getDecisions()) {
            if (decision != null && !decision.isBlank()) {
                meeting.addDecision(new Decision(truncate(decision.trim(), 1000)));
            }
        }

        for (NoteResponse.ActionItemDto item : parsed.getActionItems()) {
            if (item != null && item.getDescription() != null && !item.getDescription().isBlank()) {
                String pic = (item.getPic() != null && !item.getPic().isBlank())
                        ? truncate(item.getPic().trim(), 150)
                        : null;
                meeting.addActionItem(new ActionItem(truncate(item.getDescription().trim(), 500), pic));
            }
        }

        return NoteResult.ok();
    }

    /** Potong teks agar tidak melebihi batas kolom DB (cegah DataIntegrityViolation). */
    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }

    /**
     * Membersihkan pembungkus markdown (```json ... ```) yang kadang dikembalikan model,
     * meski response-mime-type sudah di-set application/json.
     */
    String cleanJson(String raw) {
        String s = raw.trim();
        if (s.startsWith("```")) {
            int firstNewline = s.indexOf('\n');
            if (firstNewline > 0) {
                s = s.substring(firstNewline + 1);
            }
            if (s.endsWith("```")) {
                s = s.substring(0, s.length() - 3);
            }
        }
        return s.trim();
    }
}