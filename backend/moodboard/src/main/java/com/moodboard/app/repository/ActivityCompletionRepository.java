package com.moodboard.app.repository;

import com.moodboard.app.dto.CompletedActivityResponse;
import com.moodboard.app.model.ActivityCompletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ActivityCompletionRepository extends JpaRepository<ActivityCompletion, Long> {

    boolean existsByActivity_IdAndUser_IdAndCompletedDate(Long activityId, int userId, LocalDate date);

    Optional<ActivityCompletion> findByActivity_IdAndUser_IdAndCompletedDate(Long activityId, int userId, LocalDate date);

    @Query("SELECT new com.moodboard.app.dto.CompletedActivityResponse(" +
           "ac.completedDate, a.id, a.title) " +
           "FROM ActivityCompletion ac JOIN ac.activity a " +
           "WHERE ac.user.id = :userId AND ac.completedDate BETWEEN :start AND :end " +
           "ORDER BY ac.completedDate ASC, ac.id ASC")
    List<CompletedActivityResponse> findCompletionsByUserIdAndDateBetween(
            @Param("userId") int userId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    @Query("SELECT DISTINCT ac.completedDate FROM ActivityCompletion ac WHERE ac.user.id = :userId ORDER BY ac.completedDate DESC")
    List<LocalDate> findDistinctCompletedDatesByUserId(@Param("userId") int userId);
}
