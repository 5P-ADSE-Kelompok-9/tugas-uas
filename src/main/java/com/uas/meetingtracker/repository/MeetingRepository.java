package com.uas.meetingtracker.repository;

import com.uas.meetingtracker.domain.Meeting;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {

    /** Riwayat rapat milik user, terbaru di atas. */
    List<Meeting> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Meeting> findAllByOrderByCreatedAtDesc();

    /**
     * Ambil meeting beserta action item & keputusan dalam satu query.
     *
     * <p>Koleksi dipetakan LAZY dan {@code spring.jpa.open-in-view=false}, sehingga
     * tanpa eager-fetch di sini, halaman detail akan gagal (LazyInitializationException)
     * saat merender collection di luar transaksi.
     */
    @Override
    @EntityGraph(attributePaths = {"actionItems", "decisions"})
    Optional<Meeting> findById(Long id);
}