package com.moodboard.app.service;

import com.moodboard.app.dto.MoodHistoryResponse;
import com.moodboard.app.model.MoodTag;
import com.moodboard.app.repository.MoodTagRepository;
import com.moodboard.app.repository.NoteRepository;
import com.moodboard.app.repository.UserRepository;
import com.moodboard.app.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MoodService {

    @Autowired
    private MoodTagRepository moodTagRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    public List<MoodTag> getAllMoodTags() {
        return moodTagRepository.findAll();
    }

    public List<MoodHistoryResponse> getMoodHistory(int userId) {
        return getMoodHistory(userId, null, null);
    }

    public List<MoodHistoryResponse> getMoodHistory(int userId, Integer year, Integer month) {
        userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado com o id: " + userId));
        return noteRepository.findByUser_Id(userId).stream()
                .filter(note -> !note.getMoods().isEmpty())
                .filter(note -> year == null || note.getCreatedAt().getYear() == year)
                .filter(note -> month == null || note.getCreatedAt().getMonthValue() == month)
                .map(note -> new MoodHistoryResponse(note.getId(), note.getTitle(), note.getCreatedAt(), note.getMoods()))
                .toList();
    }
}
