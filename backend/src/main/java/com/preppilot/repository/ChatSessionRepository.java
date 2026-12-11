package com.preppilot.repository;

import com.preppilot.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
    List<ChatSession> findByUserIdOrderBySessionNumberAsc(Long userId);
    Optional<ChatSession> findByIdAndUserId(Long id, Long userId);
    Optional<ChatSession> findTopByUserIdOrderBySessionNumberDesc(Long userId);
    List<ChatSession> findByUserIdOrderBySessionNumberDesc(Long userId);
}
