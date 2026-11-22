package com.uas.meetingtracker.service;

import com.uas.meetingtracker.domain.Meeting;
import com.uas.meetingtracker.domain.User;
import com.uas.meetingtracker.repository.MeetingRepository;
import com.uas.meetingtracker.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Operasi bisnis seputar Meeting. Tanpa autentikasi, semua meeting diasosiasikan
 * ke satu User default ("Pengguna Demo") yang dibuat otomatis saat pertama dibutuhkan.
 */
@Service
public class MeetingService {

    private static final String DEFAULT_EMAIL = "demo@meetingtracker.local";

    private final MeetingRepository meetingRepository;
    private final UserRepository userRepository;

    public MeetingService(MeetingRepository meetingRepository, UserRepository userRepository) {
        this.meetingRepository = meetingRepository;
        this.userRepository = userRepository;
    }

    /**
     * Seed User default saat startup (single-threaded), agar request pertama tidak
     * pernah perlu membuat user on-the-fly — mencegah race check-then-insert.
     */
    @PostConstruct
    void seedDefaultUser() {
        if (userRepository.count() == 0) {
            userRepository.save(new User("Pengguna Demo", DEFAULT_EMAIL));
        }
    }

    /** User default untuk semua meeting. */
    @Transactional(readOnly = true)
    public User defaultUser() {
        return userRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("User default tidak ditemukan"));
    }

    @Transactional
    public Meeting save(Meeting meeting) {
        if (meeting.getUser() == null) {
            meeting.setUser(defaultUser());
        }
        return meetingRepository.save(meeting);
    }

    @Transactional(readOnly = true)
    public List<Meeting> listAll() {
        return meetingRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Optional<Meeting> findById(Long id) {
        return meetingRepository.findById(id);
    }
}