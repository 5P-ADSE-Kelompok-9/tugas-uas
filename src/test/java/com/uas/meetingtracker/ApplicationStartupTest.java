package com.uas.meetingtracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Skenario self-host: aplikasi harus tetap start & melayani halaman meski
 * GEMINI_API_KEY tidak diisi (memakai placeholder default). Tidak memanggil
 * Gemini sungguhan (tidak memakai kuota) — hanya memastikan konteks naik
 * dan halaman read-only dapat diakses.
 */
@SpringBootTest(properties = {
        // Pakai H2 in-memory agar test tidak menyentuh DB file (./data).
        "spring.datasource.url=jdbc:h2:mem:meetingtest;DB_CLOSE_DELAY=-1",
        // Pin placeholder: jangan ambil key asli dari environment runner.
        "spring.ai.google.genai.api-key=not-configured"
})
@AutoConfigureMockMvc
class ApplicationStartupTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Environment env;

    @Test
    void contextLoadsWithDefaultPlaceholderKey() {
        // Konteks naik dengan placeholder; pastikan nilainya benar-benar placeholder,
        // bukan key asli dari environment runner.
        assertThat(env.getProperty("spring.ai.google.genai.api-key")).isEqualTo("not-configured");
    }

    @Test
    void historyPageAccessibleWithoutApiKey() throws Exception {
        mockMvc.perform(get("/meetings"))
                .andExpect(status().isOk());
    }

    @Test
    void indexPageAccessibleWithoutApiKey() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }
}