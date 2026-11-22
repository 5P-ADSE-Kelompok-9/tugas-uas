package com.uas.meetingtracker.ai;

/**
 * Kumpulan prompt terpusat. Semua output dalam Bahasa Indonesia.
 */
public final class Prompts {

    private Prompts() {
    }

    /**
     * Prompt tunggal (satu panggilan AI) untuk menghasilkan ringkasan, keputusan,
     * dan action item sekaligus. Respons harus berupa JSON dengan skema tetap.
     */
    public static String buildGenerateNotesPrompt(String transcript) {
        return """
            Anda adalah asisten notulen rapat berbahasa Indonesia.
            Tugas Anda membaca transkrip rapat berikut dan menghasilkan:
              1. "summary": ringkasan singkat rapat (1 paragraf) dalam Bahasa Indonesia.
              2. "decisions": array keputusan penting yang diambil (setiap item berupa teks).
              3. "actionItems": array tindak lanjut; setiap item berisi "description" (teks) dan
                 "pic" (penanggung jawab; null jika tidak disebutkan).

            Aturan ketat:
              - Jawab HANYA dalam Bahasa Indonesia.
              - JANGAN mengarang informasi yang tidak ada di transkrip.
              - Jika tidak ada keputusan atau action item, kembalikan array kosong [].
              - Balas HANYA dengan JSON valid (tanpa penjelasan, tanpa ```json).
                Skema:
                {
                  "summary": "string",
                  "decisions": ["string"],
                  "actionItems": [ {"description": "string", "pic": "string atau null"} ]
                }

            Transkrip rapat:
            ---
            """ + transcript + "\n---";
    }
}