package com.moodboard.app.service;

import com.moodboard.app.dto.NoteRequest;
import com.moodboard.app.dto.NoteUpdateRequest;
import com.moodboard.app.model.NotesForm;
import com.moodboard.app.model.User;
import com.moodboard.app.repository.MoodTagRepository;
import com.moodboard.app.repository.NoteRepository;
import com.moodboard.app.repository.UserRepository;
import com.moodboard.app.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteService {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MoodTagRepository moodTagRepository;

    public NotesForm saveNote(NoteRequest noteRequest) {

        User user = userRepository.findById(Math.toIntExact(noteRequest.getUserId()))
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado com o ID: " + noteRequest.getUserId()));

        NotesForm newNote = new NotesForm();

        newNote.setTitle(noteRequest.getTitle());
        newNote.setContent(noteRequest.getContent());
        newNote.setUser(user);

        if (noteRequest.getMoodIds() != null && !noteRequest.getMoodIds().isEmpty()) {
            newNote.setMoods(moodTagRepository.findAllById(noteRequest.getMoodIds()));
        }

        if (noteRequest.getCreatedAt() != null) {
            newNote.setCreatedAt(noteRequest.getCreatedAt());
        }

        return noteRepository.save(newNote);
    }

    public List<NotesForm> getNotesByUser(int userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado com o id: " + userId));
        return noteRepository.findByUser_Id(userId);
    }

    public NotesForm getNoteById(Long id, int authUserId) {
        return findOwned(id, authUserId);
    }

    public NotesForm updateNote(Long id, NoteUpdateRequest request, int authUserId) {
        NotesForm note = findOwned(id, authUserId);
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        return noteRepository.save(note);
    }

    public void deleteNote(Long id, int authUserId) {
        noteRepository.delete(findOwned(id, authUserId));
    }

    /** Nota de outro usuário é tratada como inexistente. */
    private NotesForm findOwned(Long id, int authUserId) {
        NotesForm note = noteRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Nota não encontrada com o id: " + id));
        if (note.getUser().getId() != authUserId) {
            throw ApiException.notFound("Nota não encontrada com o id: " + id);
        }
        return note;
    }

}
