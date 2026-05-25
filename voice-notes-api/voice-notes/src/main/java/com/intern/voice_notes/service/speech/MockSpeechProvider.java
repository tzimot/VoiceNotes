package com.intern.voice_notes.service.speech;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Service
@Profile("!prod")
@Slf4j
public class MockSpeechProvider implements SpeechProvider {

    private ScheduledExecutorService executor;
    private Consumer<String> callback;

    @Override
    public void start(Consumer<String> eventCallback) {
        this.callback = eventCallback;
        this.executor = Executors.newSingleThreadScheduledExecutor();
        log.info("MockSpeechProvider started");
        
        // Simulate interim results
        executor.schedule(() -> callback.accept("INTERIM:Hello"), 1, TimeUnit.SECONDS);
        executor.schedule(() -> callback.accept("INTERIM:Hello world"), 2, TimeUnit.SECONDS);
        
        // Simulate final result
        executor.schedule(() -> callback.accept("FINAL:Hello world."), 3, TimeUnit.SECONDS);
    }

    @Override
    public void submit(byte[] pcm) {
        // No-op for mock
    }

    @Override
    public void stop() {
        if (executor != null) {
            executor.shutdown();
        }
        log.info("MockSpeechProvider stopped");
    }
}