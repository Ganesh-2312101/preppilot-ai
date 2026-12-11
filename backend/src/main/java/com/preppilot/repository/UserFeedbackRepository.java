package com.preppilot.repository;

import com.preppilot.entity.UserFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserFeedbackRepository extends JpaRepository<UserFeedback, Long> {
    List<UserFeedback> findByUserIdOrderByCreatedAtDesc(Long userId);
}
