package com.moodboard.app.repository;

import com.moodboard.app.model.Activity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findByUser_Id(int userId);
}
