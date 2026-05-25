package com.intern.voice_notes.service.speech;

import com.google.api.gax.rpc.ClientStream;
import com.google.api.gax.rpc.ResponseObserver;
import com.google.api.gax.rpc.StreamController;
import com.google.cloud.speech.v1.*;
import com.google.protobuf.ByteString;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.function.Consumer;

@Service
@Profile("prod")
@Slf4j
public class GoogleSpeechProvider implements SpeechProvider {

    private SpeechClient speechClient;
    private ClientStream<StreamingRecognizeRequest> clientStream;
    private Consumer<String> callback;

    @Override
    public void start(Consumer<String> eventCallback) {
        this.callback = eventCallback;
        try {
            this.speechClient = SpeechClient.create();
            
            ResponseObserver<StreamingRecognizeResponse> responseObserver = new ResponseObserver<>() {
                @Override
                public void onStart(StreamController controller) {}

                @Override
                public void onResponse(StreamingRecognizeResponse response) {
                    for (StreamingRecognitionResult result : response.getResultsList()) {
                        String transcript = result.getAlternatives(0).getTranscript();
                        if (result.getIsFinal()) {
                            callback.accept("FINAL:" + transcript);
                        } else {
                            callback.accept("INTERIM:" + transcript);
                        }
                    }
                }

                @Override
                public void onError(Throwable t) {
                    log.error("Google Speech error", t);
                    callback.accept("ERROR:" + t.getMessage());
                }

                @Override
                public void onComplete() {
                    callback.accept("STREAM_CLOSED:google complete");
                }
            };

            this.clientStream = speechClient.streamingRecognizeCallable().splitCall(responseObserver);

            RecognitionConfig recognitionConfig = RecognitionConfig.newBuilder()
                    .setEncoding(RecognitionConfig.AudioEncoding.LINEAR16)
                    .setLanguageCode("en-US")
                    .setSampleRateHertz(16000)
                    .setEnableAutomaticPunctuation(true)
                    .build();

            StreamingRecognitionConfig streamingRecognitionConfig = StreamingRecognitionConfig.newBuilder()
                    .setConfig(recognitionConfig)
                    .setInterimResults(true)
                    .build();

            clientStream.send(StreamingRecognizeRequest.newBuilder()
                    .setStreamingConfig(streamingRecognitionConfig)
                    .build());

        } catch (IOException e) {
            log.error("Failed to start Google Speech client", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void submit(byte[] pcm) {
        if (clientStream != null) {
            clientStream.send(StreamingRecognizeRequest.newBuilder()
                    .setAudioContent(ByteString.copyFrom(pcm))
                    .build());
        }
    }

    @Override
    public void stop() {
        if (clientStream != null) {
            clientStream.closeSend();
        }
        if (speechClient != null) {
            speechClient.close();
        }
    }
}