# AI Meeting Note Tracker

Aplikasi web untuk mengubah transkrip rapat menjadi **ringkasan**, **keputusan**,
dan **action item (dengan PIC)** dalam Bahasa Indonesia menggunakan
**Spring AI + Google Gemini**.

## Teknologi

| Komponen | Versi |
|---|---|
| Bahasa | Java 21 (dikompilasi dengan JDK 25, target `release 21`) |
| Framework | Spring Boot 3.4.5 |
| AI | Spring AI 1.1.8 — Google Gemini Developer API |
| Model | `gemini-2.5-flash` (free tier) |
| ORM | Hibernate / Spring Data JPA |
| Database | H2 file-based (`./data/meetingdb`) |
| View | Thymeleaf |
| Build | Maven Wrapper (`./mvnw`, Maven tidak perlu diinstal) |
| Test | JUnit 5, Mockito, MockMvc, AssertJ |

## Prasyarat

- **JDK 21+** (proyek ini diuji dengan JDK 25).
- **API key Gemini** (gratis): <https://aistudio.google.com/apikey>.

## Konfigurasi

API key dibaca dari environment variable `GEMINI_API_KEY` (tidak pernah di-hardcode):

```bash
# Linux / macOS
export GEMINI_API_KEY="xxxx"

# Windows PowerShell
setx GEMINI_API_KEY "xxxx"
```

Model dan parameter lain dapat diubah tanpa menyentuh kode di `application.properties`:

```properties
spring.ai.google.genai.chat.options.model=gemini-2.5-flash
spring.ai.google.genai.chat.options.temperature=0.2
```

## Menjalankan

```bash
./mvnw spring-boot:run          # Linux/macOS
mvnw.cmd spring-boot:run        # Windows

# buka http://localhost:8080
```

Jika `GEMINI_API_KEY` tidak diisi, aplikasi tetap berjalan dan fitur AI
menampilkan pesan yang jelas (tidak crash).

## Pengujian

```bash
./mvnw test                            # seluruh test (19)
./mvnw -Dtest=AiNoteServiceTest test   # satu kelas test
```

## Struktur Proyek

```text
src/main/java/com/uas/meetingtracker/
├── MeetingTrackerApplication.java
├── ai/           # Prompts, NoteResponse (DTO JSON)
├── config/       # AiConfig (bean ChatClient)
├── domain/       # User, Meeting, ActionItem, Decision
├── repository/   # UserRepository, MeetingRepository, ActionItemRepository, DecisionRepository
├── service/      # AiNoteService, MeetingService
└── web/          # MeetingController, MeetingForm

src/main/resources/
├── application.properties
└── templates/    # index, meetings, meeting-detail, error, fragments/layout

src/test/java/com/uas/meetingtracker/   # 6 kelas test
docs/DOKUMENTASI.md                     # 5W+1H, UML, ERD, catatan konfigurasi
```

## Status

Selesai — aplikasi fungsional untuk self-host dengan **19 test hijau**.
Dokumentasi lengkap ada di [`docs/DOKUMENTASI.md`](docs/DOKUMENTASI.md).