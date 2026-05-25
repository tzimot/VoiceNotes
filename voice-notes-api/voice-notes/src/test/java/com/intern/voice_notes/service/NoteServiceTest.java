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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SecurityUtil securityUtil;

    @InjectMocks
    private NoteService noteService;

    private User testUser;
    private Note testNote;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(1L).email("test@example.com").build();
        testNote = Note.builder()
                .id(1L)
                .user(testUser)
                .title("Test Note")
                .transcriptText("Hello world")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void getAllNotes_ShouldReturnUserNotes() {
        when(securityUtil.getCurrentUserId()).thenReturn(1L);
        Page<Note> page = new PageImpl<>(List.of(testNote));
        when(noteRepository.findByUserId(eq(1L), any(Pageable.class))).thenReturn(page);

        Page<NoteResponse> result = noteService.getAllNotes(Pageable.unpaged());

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Test Note");
    }

    @Test
    void getNoteById_ShouldReturnNote_WhenOwnedByUser() {
        when(noteRepository.findById(1L)).thenReturn(Optional.of(testNote));
        when(securityUtil.getCurrentUserId()).thenReturn(1L);

        NoteResponse result = noteService.getNoteById(1L);

        assertThat(result.getTitle()).isEqualTo("Test Note");
    }

    @Test
    void getNoteById_ShouldThrowUnauthorized_WhenOwnedByOtherUser() {
        when(noteRepository.findById(1L)).thenReturn(Optional.of(testNote));
        when(securityUtil.getCurrentUserId()).thenReturn(2L);

        assertThatThrownBy(() -> noteService.getNoteById(1L))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void createNote_ShouldSaveNote() {
        when(securityUtil.getCurrentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(noteRepository.save(any(Note.class))).thenReturn(testNote);

        NoteRequest request = NoteRequest.builder().title("New Note").build();
        NoteResponse result = noteService.createNote(request);

        assertThat(result).isNotNull();
        verify(noteRepository).save(any(Note.class));
    }

    @Test
    void renameNote_ShouldUpdateTitle() {
        when(noteRepository.findById(1L)).thenReturn(Optional.of(testNote));
        when(securityUtil.getCurrentUserId()).thenReturn(1L);
        when(noteRepository.save(any(Note.class))).thenReturn(testNote);

        RenameNoteRequest request = RenameNoteRequest.builder().title("Updated Title").build();
        noteService.renameNote(1L, request);

        assertThat(testNote.getTitle()).isEqualTo("Updated Title");
    }

    @Test
    void deleteNote_ShouldRemoveNote() {
        when(noteRepository.findById(1L)).thenReturn(Optional.of(testNote));
        when(securityUtil.getCurrentUserId()).thenReturn(1L);

        noteService.deleteNote(1L);

        verify(noteRepository).delete(testNote);
    }
}