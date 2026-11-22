package com.uas.meetingtracker.web;

import com.uas.meetingtracker.domain.Meeting;
import com.uas.meetingtracker.service.AiNoteService;
import com.uas.meetingtracker.service.MeetingService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MeetingController {

    private final MeetingService meetingService;
    private final AiNoteService aiNoteService;

    public MeetingController(MeetingService meetingService, AiNoteService aiNoteService) {
        this.meetingService = meetingService;
        this.aiNoteService = aiNoteService;
    }

    /** Halaman utama: form + daftar riwayat. */
    @GetMapping("/")
    public String index(Model model,
                        @ModelAttribute("meetingForm") MeetingForm form) {
        model.addAttribute("meetings", meetingService.listAll());
        return "index";
    }

    /** Susun notulen via AI, lalu simpan meeting sekali (termasuk hasil AI). */
    @PostMapping("/meetings")
    public String create(@Valid @ModelAttribute("meetingForm") MeetingForm form,
                         BindingResult binding,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (binding.hasErrors()) {
            model.addAttribute("meetings", meetingService.listAll());
            return "index";
        }

        Meeting meeting = new Meeting(form.getTitle(), form.getTranscript(), null);

        // Isi ringkasan/keputusan/action item di memori; generateNotes tidak melempar exception.
        AiNoteService.NoteResult result = aiNoteService.generateNotes(meeting);

        // Simpan sekali: transkrip + hasil AI dalam satu langkah (hindari meeting "hantu").
        meeting = meetingService.save(meeting);

        if (result.success()) {
            redirectAttributes.addFlashAttribute("success", result.message());
        } else {
            redirectAttributes.addFlashAttribute("warning", result.message());
        }
        return "redirect:/meetings/" + meeting.getId();
    }

    /** Daftar riwayat semua meeting. */
    @GetMapping("/meetings")
    public String list(Model model) {
        model.addAttribute("meetings", meetingService.listAll());
        return "meetings";
    }

    /** Detail satu meeting. */
    @GetMapping("/meetings/{id}")
    public String detail(@PathVariable Long id, Model model) {
        return meetingService.findById(id)
                .map(meeting -> {
                    model.addAttribute("meeting", meeting);
                    return "meeting-detail";
                })
                .orElse("redirect:/meetings");
    }
}