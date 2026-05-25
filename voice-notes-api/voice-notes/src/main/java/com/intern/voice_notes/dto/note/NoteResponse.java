package com.intern.voice_notes.dto.note;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoteResponse {
    private Long id;
    private String title;
    private String transcriptText;
    private Long durationMs;
    private String languageCode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
