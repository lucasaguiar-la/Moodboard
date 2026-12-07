package com.moodboard.app.service;

import com.moodboard.app.dto.CalendarEventRequest;
import com.moodboard.app.dto.CalendarEventUpdateRequest;
import com.moodboard.app.model.CalendarEvent;
import com.moodboard.app.model.User;
import com.moodboard.app.repository.CalendarEventRepository;
import com.moodboard.app.repository.UserRepository;
import com.moodboard.app.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CalendarEventService {

    @Autowired
    private CalendarEventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    public List<CalendarEvent> getEventsByMonth(int userId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        return eventRepository.findByUser_IdAndEventDateBetweenOrderByEventDateAscSortOrderAscEventTimeAsc(userId, start, end);
    }

    public CalendarEvent createEvent(CalendarEventRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado com o id: " + request.getUserId()));
        CalendarEvent event = new CalendarEvent();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setEventDate(request.getEventDate());
        event.setEventTime(request.getEventTime());
        event.setUser(user);
        return eventRepository.save(event);
    }

    public CalendarEvent updateEvent(Long id, CalendarEventUpdateRequest request, int authUserId) {
        CalendarEvent event = findOwned(id, authUserId);
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setEventDate(request.getEventDate());
        event.setEventTime(request.getEventTime());
        return eventRepository.save(event);
    }

    public CalendarEvent setCompleted(Long id, boolean completed, int authUserId) {
        CalendarEvent event = findOwned(id, authUserId);
        event.setCompleted(completed);
        return eventRepository.save(event);
    }

    @Transactional
    public void reorderEvents(List<Long> eventIds, int authUserId) {
        if (eventIds == null || eventIds.isEmpty()) return;
        Map<Long, CalendarEvent> byId = eventRepository.findAllById(eventIds).stream()
                .collect(Collectors.toMap(CalendarEvent::getId, Function.identity()));
        for (int i = 0; i < eventIds.size(); i++) {
            CalendarEvent event = byId.get(eventIds.get(i));
            if (event == null || event.getUser().getId() != authUserId) {
                throw ApiException.notFound("Evento não encontrado com o id: " + eventIds.get(i));
            }
            event.setSortOrder(i);
        }
        eventRepository.saveAll(byId.values());
    }

    public void deleteEvent(Long id, int authUserId) {
        eventRepository.delete(findOwned(id, authUserId));
    }

    /** Evento de outro usuário é tratado como inexistente. */
    private CalendarEvent findOwned(Long id, int authUserId) {
        CalendarEvent event = eventRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Evento não encontrado com o id: " + id));
        if (event.getUser().getId() != authUserId) {
            throw ApiException.notFound("Evento não encontrado com o id: " + id);
        }
        return event;
    }
}
