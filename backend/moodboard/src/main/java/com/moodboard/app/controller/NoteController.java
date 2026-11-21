package com.moodboard.app.controller;

import com.moodboard.app.dto.NoteRequest;
import com.moodboard.app.dto.NoteUpdateRequest;
import com.moodboard.app.model.NotesForm;
import com.moodboard.app.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin(origins = "*")
public class NoteController {

    @Autowired
    private NoteService noteService;

    @PostMapping
    public ResponseEntity<NotesForm> createNote(@RequestBody NoteRequest noteRequest) {
        NotesForm savedNote = noteService.saveNote(noteRequest);
        return new ResponseEntity<>(savedNote, HttpStatus.CREATED);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotesForm>> getNotesByUser(@PathVariable int userId) {
        return ResponseEntity.ok(noteService.getNotesByUser(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotesForm> getNoteById(@PathVariable Long id) {
        return ResponseEntity.ok(noteService.getNoteById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotesForm> updateNote(@PathVariable Long id, @RequestBody NoteUpdateRequest request) {
        return ResponseEntity.ok(noteService.updateNote(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
        noteService.deleteNote(id);
        return ResponseEntity.noContent().build();
    }

}
