package com.emergency.response_system.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.emergency.response_system.model.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {
    List<Location> findByPanicTriggeredTrue();
    long countByPanicTriggeredTrueAndTriggeredAtAfter(LocalDateTime since);
    List<Location> findTop10ByOrderByTriggeredAtDesc();
}
