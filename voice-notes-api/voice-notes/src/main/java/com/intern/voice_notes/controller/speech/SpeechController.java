package com.intern.voice_notes.controller.speech;

import com.intern.voice_notes.service.speech.SpeechSessionManager;
import com.intern.voice_notes.util.AudioCodec;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@Slf4j
public class SpeechController {

    private final SimpMessagingTemplate messagingTemplate;
    private final SpeechSessionManager sessionManager;

    public SpeechController(SimpMessagingTemplate messagingTemplate, SpeechSessionManager sessionManager) {
        this.messagingTemplate = messagingTemplate;
        this.sessionManager = sessionManager;
    }

    @MessageMapping("/speech")
    public void receiveAudio(@Payload String base64Pcm, Principal principal) {
        byte[] pcm = AudioCodec.decodeBase64(base64Pcm);
        sessionManager.handleAudio(principal.getName(), pcm);
    }

    @MessageMapping("/speech/stop")
    public void stopSpeech(Principal principal) {
        log.info("Stop speech requested by {}", principal.getName());
        sessionManager.stopSession(principal.getName());
        messagingTemplate.convertAndSendToUser(principal.getName(), "/topic/speech", "STOP:graceful stop requested");
    }

    @MessageMapping("/echo")
    public void echo(@Payload String message, Principal principal) {
        log.info("Echoing message from {}: {}", principal.getName(), message);
        messagingTemplate.convertAndSendToUser(principal.getName(), "/topic/speech", "TEST: connection ok - " + message);
    }
}