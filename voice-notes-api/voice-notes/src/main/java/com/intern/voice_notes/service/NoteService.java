package com.intern.voice_notes.service;

import com.intern.voice_notes.dto.note.NoteRequest;
import com.intern.voice_notes.dto.note.NoteResponse;
import com.intern.voice_notes.dto.note.RenameNoteRequest;
import com.intern.voice_notes.entity.Note;
import com.intern.voice_notes.entity.User;
import com.intern.voice_notes.exception.DataNotFoundException;
import com.intern.voice_notes.exception.UnauthorizedException;
import com.intern.voice_notes.repository.NoteRepository;
import com.intern.voice_notes.repository.UserRepository;
import com.intern.voice_notes.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final SecurityUtil securityUtil;

    @Transactional(readOnly = true)
    public Page<NoteResponse> getAllNotes(Pageable pageable) {
        Long userId = securityUtil.getCurrentUserId();
        return noteRepository.findByUserId(userId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public NoteResponse getNoteById(Long id) {
        Note note = getNoteEntity(id);
        return mapToResponse(note);
    }

    @Transactional
    public NoteResponse createNote(NoteRequest request) {
        Long userId = securityUtil.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        Note note = Note.builder()
                .user(user)
                .title(request.getTitle())
                .transcriptText(request.getTranscriptText())
                .durationMs(request.getDurationMs())
                .languageCode(request.getLanguageCode() != null ? request.getLanguageCode() : "en-US")
                .build();

        return mapToResponse(noteRepository.save(note));
    }

    @Transactional
    public NoteResponse renameNote(Long id, RenameNoteRequest request) {
        Note note = getNoteEntity(id);
        note.setTitle(request.getTitle());
        return mapToResponse(noteRepository.save(note));
    }

    @Transactional
    public void deleteNote(Long id) {
        Note note = getNoteEntity(id);
        noteRepository.delete(note);
    }

    private Note getNoteEntity(Long id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Note not found"));

        Long currentUserId = securityUtil.getCurrentUserId();
        if (!note.getUser().getId().equals(currentUserId)) {
            throw new UnauthorizedException("You do not have permission to access this note");
        }
        return note;
    }

    private NoteResponse mapToResponse(Note note) {
        return NoteResponse.builder()
                .id(note.getId())
                .title(note.getTitle())
                .transcriptText(note.getTranscriptText())
                .durationMs(note.getDurationMs())
                .languageCode(note.getLanguageCode())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
}