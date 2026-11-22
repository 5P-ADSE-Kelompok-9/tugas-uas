# AI Meeting Note Tracker

Aplikasi web **AI Meeting Note Tracker**: tempel transkrip rapat, aplikasi akan
menghasilkan **ringkasan**, **action item (dengan PIC)**, dan **keputusan** dalam
**Bahasa Indonesia** menggunakan **Google Gemini** lewat **Spring AI**.

> Tugas UAS — Spring AI (Java/J2EE). Lihat `inswal.md` dan `PLAN.md`.

## Teknologi

| Komponen | Versi / Pilihan |
|---|---|
| Bahasa | Java 21 (dikompilasi via JDK 25, target `release 21`) |
| Framework | Spring Boot 3.4.x |
| AI | Spring AI 1.0.x — Google Gemini Developer API |
| Model | `gemini-2.5-flash` (free tier, dapat diganti via property) |
| ORM | Hibernate / Spring Data JPA |
| Database | H2 (file-based `./data/meetingdb`) |
| View | Thymeleaf |
| Build | Maven (via Maven Wrapper `./mvnw`) |
| Test | JUnit 5, Mockito, MockMvc |

## Prasyarat

- **JDK 21+** (proyek ini diuji dengan JDK 25, target bytecode 21).
- **API key Gemini** (gratis): ambil di <https://aistudio.google.com/apikey>.
- Maven **tidak perlu diinstal** — gunakan `./mvnw` (Windows: `mvnw.cmd`).

## Konfigurasi

Set environment variable berikut (jangan hardcode / commit API key):

```bash
# Linux / macOS
export GEMINI_API_KEY="xxxxx"

# Windows PowerShell
setx GEMINI_API_KEY "xxxxx"
```

Model dapat diganti tanpa mengubah kode melalui `application.properties`:
`spring.ai.google.genai.chat.options.model=gemini-2.5-flash`.

## Menjalankan

```bash
./mvnw spring-boot:run
# lalu buka http://localhost:8080
```

Jika `GEMINI_API_KEY` kosong, aplikasi tetap berjalan; fitur AI menampilkan
pesan yang jelas (tidak crash).

## Pengujian

```bash
./mvnw test           # seluruh test
./mvnw -Dtest=AiNoteServiceTest test   # test terfokus
```

## Struktur Proyek

```
src/main/java/com/uas/meetingtracker/
├── MeetingTrackerApplication.java
├── config/       # konfigurasi ChatClient
├── domain/       # User, Meeting, ActionItem, Decision
├── repository/   # Spring Data JPA repositories
├── service/      # AiNoteService, MeetingService
├── web/          # MeetingController, MeetingForm
├── ai/           # prompt & DTO respons JSON
src/main/resources/
├── templates/    # Thymeleaf: index, meetings, meeting-detail
├── prompts/      # template prompt
└── application.properties
```

## Status

Selesai — aplikasi fungsional (self-host), 17 test hijau. Lihat `docs/DOKUMENTASI.md`
untuk dokumentasi lengkap (5W+1H Spring AI, UML, ERD, catatan eksperimen).