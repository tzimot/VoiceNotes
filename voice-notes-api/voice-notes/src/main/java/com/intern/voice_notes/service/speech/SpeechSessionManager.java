package com.intern.voice_notes.service.speech;

import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@Slf4j
public class SpeechSessionManager {

    private final Map<String, SpeechSession> sessions = new ConcurrentHashMap<>();
    private final SpeechProvider speechProvider;
    private final SimpMessagingTemplate messagingTemplate;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public SpeechSessionManager(SpeechProvider speechProvider, SimpMessagingTemplate messagingTemplate) {
        this.speechProvider = speechProvider;
        this.messagingTemplate = messagingTemplate;
    }

    public void handleAudio(String userEmail, byte[] pcm) {
        SpeechSession session = sessions.computeIfAbsent(userEmail, email -> {
            log.info("Creating new speech session for {}", email);
            SpeechSession newSession = new SpeechSession(email);
            newSession.start();
            return newSession;
        });
        session.submit(pcm);
    }

    public void stopSession(String userEmail) {
        SpeechSession session = sessions.remove(userEmail);
        if (session != null) {
            session.stop();
        }
    }

    private class SpeechSession {
        private final String userEmail;
        private final AtomicBoolean isRunning = new AtomicBoolean(false);
        private long lastAudioReceivedAt;
        private ScheduledFuture<?> idleCheckFuture;
        private ScheduledFuture<?> rolloverFuture;

        public SpeechSession(String userEmail) {
            this.userEmail = userEmail;
        }

        public void start() {
            if (isRunning.compareAndSet(false, true)) {
                speechProvider.start(event -> {
                    messagingTemplate.convertAndSendToUser(userEmail, "/topic/speech", event);
                });
                
                this.lastAudioReceivedAt = System.currentTimeMillis();
                
                // 8s idle timeout
                this.idleCheckFuture = scheduler.scheduleAtFixedRate(() -> {
                    if (System.currentTimeMillis() - lastAudioReceivedAt > 8000) {
                        log.info("Idle timeout for session {}", userEmail);
                        messagingTemplate.convertAndSendToUser(userEmail, "/topic/speech", "STREAM_CLOSED:idle");
                        stopSession(userEmail);
                    }
                }, 1, 1, TimeUnit.SECONDS);

                // 5-minute rollover
                this.rolloverFuture = scheduler.schedule(() -> {
                    log.info("Rolling over session for {}", userEmail);
                    speechProvider.stop();
                    speechProvider.start(event -> {
                        messagingTemplate.convertAndSendToUser(userEmail, "/topic/speech", event);
                    });
                }, 5, TimeUnit.MINUTES);
            }
        }

        public void submit(byte[] pcm) {
            if (isRunning.get()) {
                this.lastAudioReceivedAt = System.currentTimeMillis();
                speechProvider.submit(pcm);
            }
        }

        public void stop() {
            if (isRunning.compareAndSet(true, false)) {
                if (idleCheckFuture != null) idleCheckFuture.cancel(false);
                if (rolloverFuture != null) rolloverFuture.cancel(false);
                speechProvider.stop();
                log.info("Session stopped for {}", userEmail);
            }
        }
    }
}