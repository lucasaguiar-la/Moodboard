package com.moodboard.app.repository;

import com.moodboard.app.model.CalendarEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface CalendarEventRepository extends JpaRepository<CalendarEvent, Long> {
    List<CalendarEvent> findByUser_IdAndEventDateBetweenOrderByEventDateAscSortOrderAscEventTimeAsc(int userId, LocalDate start, LocalDate end);
}
