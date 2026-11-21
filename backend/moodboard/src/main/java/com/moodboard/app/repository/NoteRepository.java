package com.moodboard.app.repository;

import com.moodboard.app.model.NotesForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NoteRepository extends JpaRepository<NotesForm, Long> {

    List<NotesForm> findByUser_Id(int userId);

}
