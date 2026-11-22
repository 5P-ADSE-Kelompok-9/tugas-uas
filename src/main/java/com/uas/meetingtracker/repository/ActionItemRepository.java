package com.uas.meetingtracker.repository;

import com.uas.meetingtracker.domain.ActionItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActionItemRepository extends JpaRepository<ActionItem, Long> {
}