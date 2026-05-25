package com.intern.voice_notes.service.speech;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SpeechSessionManagerTest {

    @Mock
    private SpeechProvider speechProvider;
    @Mock
    private SimpMessagingTemplate messagingTemplate;

    private SpeechSessionManager sessionManager;

    @BeforeEach
    void setUp() {
        sessionManager = new SpeechSessionManager(speechProvider, messagingTemplate);
    }

    @Test
    void handleAudio_ShouldStartNewSession_WhenNoneExists() {
        String email = "user@example.com";
        byte[] pcm = new byte[100];

        sessionManager.handleAudio(email, pcm);

        verify(speechProvider).start(any());
        verify(speechProvider).submit(pcm);
    }

    @Test
    void handleAudio_ShouldReuseExistingSession() {
        String email = "user@example.com";
        byte[] pcm = new byte[100];

        sessionManager.handleAudio(email, pcm);
        sessionManager.handleAudio(email, pcm);

        verify(speechProvider, times(1)).start(any());
        verify(speechProvider, times(2)).submit(pcm);
    }

    @Test
    void stopSession_ShouldStopProvider() {
        String email = "user@example.com";
        sessionManager.handleAudio(email, new byte[10]);
        
        sessionManager.stopSession(email);

        verify(speechProvider).stop();
    }
}