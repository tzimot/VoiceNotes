import { useState, useCallback } from 'react';
import { useSpeechToText } from './use-speech-to-text';

interface UseSpeechToTextInputProps {
  onTranscript?: (text: string) => void;
  initialValue?: string;
}

export function useSpeechToTextInput({ onTranscript, initialValue = '' }: UseSpeechToTextInputProps = {}) {
  const [value, setValue] = useState(initialValue);
  const { 
    isRecording, 
    transcript, 
    interimTranscript, 
    startSpeechRecording, 
    stopSpeechRecording 
  } = useSpeechToText();

  const toggleRecording = useCallback(() => {
    if (isRecording) {
      stopSpeechRecording();
      if (transcript) {
        const newValue = value + (value ? ' ' : '') + transcript;
        setValue(newValue);
        onTranscript?.(newValue);
      }
    } else {
      startSpeechRecording();
    }
  }, [isRecording, transcript, value, startSpeechRecording, stopSpeechRecording, onTranscript]);

  return {
    value,
    setValue,
    isRecording,
    interimTranscript,
    toggleRecording,
    currentTranscript: transcript
  };
}