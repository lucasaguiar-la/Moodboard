package com.moodboard.app.controller;

import com.moodboard.app.dto.NoteRequest;
import com.moodboard.app.dto.NoteUpdateRequest;
import com.moodboard.app.model.NotesForm;
import com.moodboard.app.security.AccessGuard;
import com.moodboard.app.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    @Autowired
    private NoteService noteService;

    @PostMapping
    public ResponseEntity<NotesForm> createNote(@Valid @RequestBody NoteRequest noteRequest,
                                                @RequestAttribute("userId") Integer authUserId) {
        noteRequest.setUserId(authUserId.longValue());
        return new ResponseEntity<>(noteService.saveNote(noteRequest), HttpStatus.CREATED);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotesForm>> getNotesByUser(@PathVariable int userId,
                                                          @RequestAttribute("userId") Integer authUserId) {
        AccessGuard.requireSelf(userId, authUserId);
        return ResponseEntity.ok(noteService.getNotesByUser(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotesForm> getNoteById(@PathVariable Long id,
                                                 @RequestAttribute("userId") Integer authUserId) {
        return ResponseEntity.ok(noteService.getNoteById(id, authUserId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotesForm> updateNote(@PathVariable Long id,
                                                @Valid @RequestBody NoteUpdateRequest request,
                                                @RequestAttribute("userId") Integer authUserId) {
        return ResponseEntity.ok(noteService.updateNote(id, request, authUserId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id,
                                           @RequestAttribute("userId") Integer authUserId) {
        noteService.deleteNote(id, authUserId);
        return ResponseEntity.noContent().build();
    }
}
