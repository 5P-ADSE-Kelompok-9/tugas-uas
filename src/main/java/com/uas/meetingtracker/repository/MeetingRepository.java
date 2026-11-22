package com.uas.meetingtracker.repository;

import com.uas.meetingtracker.domain.Meeting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {

    /** Riwayat rapat milik user, terbaru di atas. */
    List<Meeting> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Meeting> findAllByOrderByCreatedAtDesc();
}