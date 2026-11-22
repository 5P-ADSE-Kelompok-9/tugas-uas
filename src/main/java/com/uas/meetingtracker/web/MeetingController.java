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

    /** Simpan meeting, lalu hasilkan notulen via AI. */
    @PostMapping("/meetings")
    public String create(@Valid @ModelAttribute("meetingForm") MeetingForm form,
                         BindingResult binding,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (binding.hasErrors()) {
            model.addAttribute("meetings", meetingService.listAll());
            return "index";
        }

        Meeting meeting = meetingService.save(new Meeting(form.getTitle(), form.getTranscript(), null));

        AiNoteService.NoteResult result = aiNoteService.generateNotes(meeting);
        meetingService.save(meeting); // simpan hasil AI (ringkasan, keputusan, action item)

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