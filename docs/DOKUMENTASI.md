# Dokumentasi — AI Meeting Note Tracker

Aplikasi web untuk mengubah transkrip rapat menjadi **ringkasan**, **keputusan**, dan
**action item (dengan PIC)** dalam Bahasa Indonesia menggunakan **Spring AI + Google Gemini**.

Dokumen ini memenuhi persyaratan dokumentasi (5W+1H, UML, ERD) sebagaimana diminta pada
`inswal.md`. Sumber kebenaran fungsional ada di `PLAN.md`.

Daftar isi:
1. [5W+1H Spring AI](#1-5w1h-spring-ai)
2. [Diagram UML](#2-diagram-uml)
3. [ERD & Model Data](#3-erd--model-data)
4. [Catatan Eksperimen & Konfigurasi](#4-catatan-eksperimen--konfigurasi)

---

## 1. 5W+1H Spring AI

**What (Apa).** Spring AI adalah kerangka kerja (framework) dari Spring yang menyediakan
abstraksi untuk membangun aplikasi berbasis AI generatif. Inti-nya adalah `ChatClient` —
API yang seragam untuk berinteraksi dengan berbagai penyedia model (OpenAI, Google Gemini,
dll.) tanpa mengubah kode aplikasi.

**Why (Mengapa).** Pada proyek ini Spring AI dipakai agar:
- integrasi ke Gemini cukup lewat konfigurasi (`application.properties`), bukan SDK mentah;
- kode tetap mengikuti konvensi Spring (bean, auto-configurasi, injeksi dependensi);
- penyedia/model mudah diganti tanpa mengubah logika bisnis.

**Who (Siapa).** Komponen dan aktor terkait:
- `ChatClient` (bean di `config/AiConfig`) — pintu masuk memanggil model.
- `AiNoteService` — logika bisnis AI: membangun prompt, memanggil model, mem-parse JSON.
- `Prompts` — menyimpan prompt terpusat.
- `MeetingController` — memicu proses dari UI.
- Aktor pengguna (mahasiswa) — menempel transkrip lewat peramban.

**When (Kapan).** Dipanggil saat pengguna menekan **"Buat Notulen dengan AI"** (`POST /meetings`):
transkrip disimpan **sekali** setelah notulen (ringkasan/keputusan/action item) dibuat di memori,
lalu `AiNoteService.generateNotes()` memanggil Gemini satu kali.

**Where (Di mana).** Seluruhnya berjalan di sisi server (self-host, satu proses Spring Boot).
Panggilan keluar menuju **Google Gemini Developer API** (free tier) via `gemini-2.5-flash`.

**How (Bagaimana).** Alur satu panggilan:
1. `Prompts.buildGenerateNotesPrompt(transkrip)` membentuk prompt berbahasa Indonesia yang
   meminta output JSON: `{summary, decisions[], actionItems[]}`.
2. `chatClient.prompt().user(prompt).call().content()` memanggil Gemini. Properti
   `response-mime-type=application/json` memaksa output JSON.
3. `ObjectMapper` mem-parse JSON ke `NoteResponse`. Pembungkus ```json ... ``` dibersihkan
   lebih dulu. Respons malformed disimpan apa adanya sebagai ringkasan (tidak crash).
4. Hasil (summary, decisions, action items) diisi ke `Meeting` di memori, lalu disimpan
   **sekali** lewat `MeetingService.save`. Bila AI gagal, transkrip tetap disimpan.

---

## 2. Diagram UML

### 2.1 Class Diagram (domain)

```mermaid
classDiagram
    class User {
        +Long id
        +String name
        +String email
        +List~Meeting~ meetings
    }
    class Meeting {
        +Long id
        +String title
        +String transcript
        +String summary
        +LocalDateTime createdAt
        +User user
        +List~ActionItem~ actionItems
        +List~Decision~ decisions
        +addActionItem(ActionItem)
        +addDecision(Decision)
    }
    class ActionItem {
        +Long id
        +String description
        +String pic
        +Meeting meeting
    }
    class Decision {
        +Long id
        +String description
        +Meeting meeting
    }
    User "1" --> "N" Meeting : memiliki
    Meeting "1" --> "N" ActionItem : berisi
    Meeting "1" --> "N" Decision : berisi
```

### 2.2 Use Case Diagram

```mermaid
flowchart LR
    actor([Pengguna])
    UC1[("Buat Notulen dari Transkrip")]
    UC2[("Lihat Riwayat Rapat")]
    UC3[("Lihat Detail Rapat")]
    AI{{"Google Gemini (Spring AI)"}}
    actor --> UC1
    actor --> UC2
    actor --> UC3
    UC1 -.-> AI
    UC2 --- UC3
```

### 2.3 Sequence Diagram (buat notulen)

```mermaid
sequenceDiagram
    participant U as Pengguna
    participant C as MeetingController
    participant MS as MeetingService
    participant AI as AiNoteService
    participant G as Gemini (Spring AI)

    U->>C: POST /meetings {title, transcript}
    C->>C: validasi (@Valid)
    alt input kosong
        C-->>U: kembali ke form + pesan error
    else input valid
        C->>AI: generateNotes(meeting)  (isi di memori)
        AI->>G: prompt (minta JSON)
        G-->>AI: JSON {summary, decisions, actionItems}
        AI->>AI: parse & isi meeting
        AI-->>C: NoteResult(success, message)
        C->>MS: save(meeting)  (sekali: transkrip + hasil AI)
        MS-->>C: Meeting tersimpan (id)
        C-->>U: redirect /meetings/{id}
    end
```

---

## 3. ERD & Model Data

### 3.1 ERD

```mermaid
erDiagram
    USERS ||--o{ MEETINGS : "memiliki"
    MEETINGS ||--o{ ACTION_ITEMS : "berisi"
    MEETINGS ||--o{ DECISIONS : "berisi"

    USERS {
        bigint id PK
        varchar name
        varchar email UK
    }
    MEETINGS {
        bigint id PK
        bigint user_id FK
        varchar title
        clob transcript
        clob summary
        timestamp created_at
    }
    ACTION_ITEMS {
        bigint id PK
        bigint meeting_id FK
        varchar description
        varchar pic
    }
    DECISIONS {
        bigint id PK
        bigint meeting_id FK
        varchar description
    }
```

### 3.2 Model Data Logis

| Entitas | Atribut | Keterangan |
|---|---|---|
| User | id, name, email | email unik; disederhanakan (tanpa autentikasi) |
| Meeting | id, title, transcript, summary, createdAt | milik 1 User; createdAt otomatis (`@PrePersist`) |
| ActionItem | id, description, pic (opsional) | bagian dari 1 Meeting |
| Decision | id, description | bagian dari 1 Meeting |

Relasi:
- User **1 : N** Meeting
- Meeting **1 : N** ActionItem
- Meeting **1 : N** Decision
- Cascade `ALL` + `orphanRemoval` dari Meeting ke ActionItem/Decision.

### 3.3 Model Data Fisik (H2)

Tabel: `users`, `meetings`, `action_items`, `decisions`. Foreign key: `meetings.user_id`,
`action_items.meeting_id`, `decisions.meeting_id`. Kolom panjang (`transcript`, `summary`)
dipetakan sebagai `CLOB`. `ddl-auto=update` (Hibernate membuat/memperbarui skema otomatis).
DB file: `./data/meetingdb.mv.db`.

---

## 4. Catatan Eksperimen & Konfigurasi

### 4.1 Konfigurasi Gemini

```properties
spring.ai.google.genai.api-key=${GEMINI_API_KEY:not-configured}
spring.ai.google.genai.chat.options.model=gemini-2.5-flash
spring.ai.google.genai.chat.options.temperature=0.2
spring.ai.google.genai.chat.response-mime-type=application/json
```

API key diambil dari environment variable `GEMINI_API_KEY` (gratis via
<https://aistudio.google.com/apikey>). Bila tidak diisi, dipakai placeholder `not-configured`
agar aplikasi tetap dapat di-start; pemanggilan AI lalu menghasilkan pesan ramah (bukan crash).

### 4.2 Pemilihan model & artefak (eksperimen)

| Hal | Hasil / Catatan |
|---|---|
| `gemini-1.5-flash` (PLAN) | Deprecated oleh Google. |
| `gemini-2.0-flash` | **Di-shutdown 1 Juni 2026** — tidak dipakai. |
| `gemini-2.5-flash` (dipakai) | Free tier aktif (tanpa kartu), default resmi Spring AI. Mudah diganti via property. |
| Artefak starter | `spring-ai-starter-model-google-genai` baru ada mulai **Spring AI 1.1.7**; 1.0.0 hanya punya Vertex AI (butuh GCP). Dipakai **Spring AI 1.1.8**. |

### 4.3 Kompatibilitas JDK 25 (temuan penting)

Lingkungan memakai **JDK 25** (Microsoft OpenJDK 25) dengan **Spring Boot 3.4.5**:
- **Lombok dihapus.** Versi bawaan (1.18.36) tidak berfungsi pada JDK 25 (annotation
  processor diam-diam gagal) → getter/setter ditulis manual.
- **ByteBuddy dinaikkan ke 1.17.8.** Versi bawaan (1.15.x) membuat Mockito gagal mem-mock
  kelas konkret pada JDK 25. Override properti `byte-buddy.version`.
- **URL datasource H2** diganti dari `...;AUTO_SERVER=TRUE;DB_CLOSE_ON_EXIT=FALSE` menjadi
  `...;DB_CLOSE_ON_EXIT=FALSE` karena H2 2.x menolak kombinasi `AUTO_SERVER=TRUE &&
  DB_CLOSE_ON_EXIT=FALSE` (menggagalkan DDL).

### 4.4 Cara menjalankan

```bash
# Windows
set GEMINI_API_KEY=xxxx
mvnw.cmd spring-boot:run
# lalu buka http://localhost:8080

# Linux/macOS
export GEMINI_API_KEY=xxxx
./mvnw spring-boot:run
```

### 4.5 Hasil test

`mvnw test` → **19 test, 0 gagal**:
- `AiNoteServiceTest` (6): JSON valid, markdown fence, malformed→fallback, field hilang,
  error API, respons kosong.
- `MeetingRepositoryTest` (1): cascade & relasi dua arah saat reload dari DB.
- `MeetingControllerTest` (7): form, POST valid→redirect, POST kosong→error, POST saat
  AI gagal→warning flash & tetap simpan, list, detail, detail hilang→redirect.
- `ApplicationStartupTest` (3): konteks naik dengan placeholder key (di-pin & diverifikasi),
  `GET /` & `GET /meetings` = 200.
- `MeetingPersistenceIntegrationTest` (1): hasil AI tersimpan ke DB lewat `MeetingService.save`
  (H2 in-memory) — sekaligus membuktikan koleksi lazy (action items & decisions)
  ter-fetch oleh `@EntityGraph` pada `findById` (mencegah LazyInitializationException di
  halaman detail karena `open-in-view=false`).
- `MeetingFlowIntegrationTest` (1): end-to-end lewat **controller nyata** (hanya `ChatClient`
  yang di-mock) — POST `/meetings` lalu cek summary/keputusan/action item benar-benar
  tersimpan di DB. Regression guard untuk bug "save sebelum generateNotes".