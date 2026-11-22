package com.uas.meetingtracker.repository;

import com.uas.meetingtracker.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}