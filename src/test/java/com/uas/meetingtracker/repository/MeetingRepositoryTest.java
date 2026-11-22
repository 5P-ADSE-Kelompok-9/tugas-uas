package com.uas.meetingtracker.repository;

import com.uas.meetingtracker.domain.ActionItem;
import com.uas.meetingtracker.domain.Decision;
import com.uas.meetingtracker.domain.Meeting;
import com.uas.meetingtracker.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Menguji pemetaan JPA dan relasi antar entitas terhadap H2 in-memory.
 */
@DataJpaTest
class MeetingRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private MeetingRepository meetingRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void saveMeetingWithActionsAndDecisionsCascadesAndLinks() {
        User user = userRepository.save(new User("Budi", "budi@example.com"));

        Meeting meeting = new Meeting("Rapat Sprint Planning", "Transkrip rapat...", user);
        meeting.addActionItem(new ActionItem("Buat ERD", "Budi"));
        meeting.addActionItem(new ActionItem("Setel API key Gemini", null));
        meeting.addDecision(new Decision("Pakai model gemini-2.5-flash"));

        em.persistAndFlush(meeting);
        em.clear(); // reload dari DB

        Meeting loaded = meetingRepository.findById(meeting.getId()).orElseThrow();

        assertThat(loaded.getCreatedAt()).isNotNull();
        assertThat(loaded.getUser().getEmail()).isEqualTo("budi@example.com");
        assertThat(loaded.getActionItems()).hasSize(2);
        assertThat(loaded.getDecisions()).hasSize(1);
        assertThat(loaded.getActionItems().get(0).getMeeting().getId()).isEqualTo(loaded.getId());
        assertThat(loaded.getDecisions().get(0).getDescription()).contains("gemini");
    }

    @Test
    void findByUserIdReturnsNewestFirst() {
        User user = userRepository.save(new User("Sari", "sari@example.com"));
        Meeting first = new Meeting("Pertama", "t1", user);
        Meeting second = new Meeting("Kedua", "t2", user);
        em.persist(first);
        em.persist(second);
        em.flush();
        em.clear();

        List<Meeting> result = meetingRepository.findByUserIdOrderByCreatedAtDesc(user.getId());

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getCreatedAt())
                .isAfterOrEqualTo(result.get(result.size() - 1).getCreatedAt());
    }
}