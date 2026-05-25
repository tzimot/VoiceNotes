package com.intern.voice_notes.service.speech;

import java.util.function.Consumer;

public interface SpeechProvider {
    void start(Consumer<String> eventCallback);
    void submit(byte[] pcm);
    void stop();
}