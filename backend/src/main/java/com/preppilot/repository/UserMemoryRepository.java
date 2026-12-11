package com.preppilot.repository;

import com.preppilot.entity.UserMemory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserMemoryRepository extends JpaRepository<UserMemory, Long> {
    List<UserMemory> findByUserIdAndIsActiveTrueOrderByUpdatedAtDesc(Long userId);
    List<UserMemory> findByUserIdOrderByUpdatedAtDesc(Long userId);
    Optional<UserMemory> findByIdAndUserId(Long id, Long userId);
    Optional<UserMemory> findByUserIdAndMemoryKey(Long userId, String memoryKey);
    void deleteByUserId(Long userId);
    List<UserMemory> findByUserIdAndIsActiveTrueOrderByConfidenceScoreDesc(Long userId);
}
