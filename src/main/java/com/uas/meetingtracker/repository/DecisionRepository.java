package com.uas.meetingtracker.repository;

import com.uas.meetingtracker.domain.Decision;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DecisionRepository extends JpaRepository<Decision, Long> {
}