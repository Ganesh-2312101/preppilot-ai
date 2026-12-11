package com.preppilot.repository;

import com.preppilot.entity.RoadmapItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RoadmapItemRepository extends JpaRepository<RoadmapItem, Long> {
    List<RoadmapItem> findByUserIdOrderByWeekNumberAscDayNumberAsc(Long userId);
    Optional<RoadmapItem> findByIdAndUserId(Long id, Long userId);
}
