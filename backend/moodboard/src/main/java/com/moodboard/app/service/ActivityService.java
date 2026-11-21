package com.moodboard.app.service;

import com.moodboard.app.dto.ActivityRequest;
import com.moodboard.app.dto.ActivityResponse;
import com.moodboard.app.dto.CompletedActivityResponse;
import com.moodboard.app.model.Activity;
import com.moodboard.app.model.ActivityCompletion;
import com.moodboard.app.model.User;
import com.moodboard.app.repository.ActivityCompletionRepository;
import com.moodboard.app.repository.ActivityRepository;
import com.moodboard.app.repository.UserRepository;
import com.moodboard.app.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ActivityService {

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private ActivityCompletionRepository completionRepository;

    @Autowired
    private UserRepository userRepository;

    public List<ActivityResponse> getActivitiesByUser(int userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado com o id: " + userId));
        LocalDate today = LocalDate.now();
        return activityRepository.findByUser_Id(userId).stream()
                .map(a -> new ActivityResponse(
                        a.getId(),
                        a.getTitle(),
                        a.getCreatedAt(),
                        completionRepository.existsByActivity_IdAndUser_IdAndCompletedDate(a.getId(), userId, today)
                ))
                .toList();
    }

    public Activity createActivity(ActivityRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado com o id: " + request.getUserId()));
        Activity activity = new Activity();
        activity.setTitle(request.getTitle());
        activity.setUser(user);
        return activityRepository.save(activity);
    }

    public void deleteActivity(Long id, int authUserId) {
        activityRepository.delete(findOwned(id, authUserId));
    }

    /** Atividade de outro usuário é tratada como inexistente. */
    private Activity findOwned(Long id, int authUserId) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Atividade não encontrada com o id: " + id));
        if (activity.getUser().getId() != authUserId) {
            throw ApiException.notFound("Atividade não encontrada com o id: " + id);
        }
        return activity;
    }

    public void completeActivity(Long activityId, int userId) {
        Activity activity = findOwned(activityId, userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado com o id: " + userId));
        LocalDate today = LocalDate.now();
        if (!completionRepository.existsByActivity_IdAndUser_IdAndCompletedDate(activityId, userId, today)) {
            ActivityCompletion completion = new ActivityCompletion();
            completion.setActivity(activity);
            completion.setUser(user);
            completion.setCompletedDate(today);
            completionRepository.save(completion);
        }
    }

    public void uncompleteActivity(Long activityId, int userId) {
        LocalDate today = LocalDate.now();
        completionRepository.findByActivity_IdAndUser_IdAndCompletedDate(activityId, userId, today)
                .ifPresent(completionRepository::delete);
    }

    public int getStreak(int userId) {
        List<LocalDate> dates = completionRepository.findDistinctCompletedDatesByUserId(userId);
        if (dates.isEmpty()) return 0;

        LocalDate mostRecent = dates.get(0);
        LocalDate today = LocalDate.now();

        if (mostRecent.isBefore(today.minusDays(1))) return 0;

        int streak = 0;
        LocalDate expected = mostRecent;
        for (LocalDate date : dates) {
            if (date.equals(expected)) {
                streak++;
                expected = expected.minusDays(1);
            } else {
                break;
            }
        }
        return streak;
    }

    public List<CompletedActivityResponse> getCompletionsByMonth(int userId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        return completionRepository.findCompletionsByUserIdAndDateBetween(userId, start, end);
    }

    public List<LocalDate> getCompletedDatesByMonth(int userId, int year, int month) {
        return completionRepository.findDistinctCompletedDatesByUserId(userId).stream()
                .filter(date -> date.getYear() == year && date.getMonthValue() == month)
                .toList();
    }
}
