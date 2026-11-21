package com.moodboard.app.repository;

import com.moodboard.app.model.SharedList;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SharedListRepository extends JpaRepository<SharedList, Long> {
    List<SharedList> findByGroup_Id(Long groupId);
}
