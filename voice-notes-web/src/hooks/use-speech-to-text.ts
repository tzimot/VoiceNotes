import { useState, useEffect, useRef, useCallback } from 'react';
import { StompClient } from '@/lib/websocket/stompClient';
import { getAudioStream } from '@/lib/audio/audioStream';
import { pcmWorkletCode } from '@/lib/audio/pcmWorklet';
import { toast } from 'sonner';
import { api } from '@/lib/api';

export function useSpeechToText() {
  const [isRecording, setIsRecording] = useState(false);
  const [transcript, setTranscript] = useState('');
  const [interimTranscript, setInterimTranscript] = useState('');
  
  const stompClientRef = useRef<StompClient | null>(null);
  const audioContextRef = useRef<AudioContext | null>(null);
  const streamRef = useRef<MediaStream | null>(null);

  const cleanup = useCallback(() => {
    stompClientRef.current?.disconnect();
    stompClientRef.current = null;
    
    if (audioContextRef.current) {
      audioContextRef.current.close();
      audioContextRef.current = null;
    }
    
    if (streamRef.current) {
      streamRef.current.getTracks().forEach(track => track.stop());
      streamRef.current = null;
    }
    
    setIsRecording(false);
  }, []);

  const startSpeechRecording = async () => {
    try {
      const { data } = await api.get('/auth/token');
      const { token } = data;
      if (!token) throw new Error('Unauthorized');

      const baseUrl = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api/v1';
      const wsUrl = baseUrl.replace('/api/v1', '/ws');
      
      const client = new StompClient(wsUrl, token);
      client.onMessage((msg) => {
        if (msg.startsWith('INTERIM:')) {
          setInterimTranscript(msg.replace('INTERIM:', ''));
        } else if (msg.startsWith('FINAL:')) {
          setTranscript(prev => prev + (prev ? ' ' : '') + msg.replace('FINAL:', ''));
          setInterimTranscript('');
        } else if (msg.startsWith('ERROR:')) {
          toast.error('Speech error: ' + msg.replace('ERROR:', ''));
          cleanup();
        } else if (msg.startsWith('STREAM_CLOSED:')) {
          console.log('Stream closed:', msg);
          cleanup();
        }
      });
      
      client.connect();
      stompClientRef.current = client;

      const stream = await getAudioStream();
      streamRef.current = stream;
      
      const audioContext = new AudioContext({ sampleRate: 16000 });
      audioContextRef.current = audioContext;

      const blob = new Blob([pcmWorkletCode], { type: 'application/javascript' });
      const workletUrl = URL.createObjectURL(blob);
      await audioContext.audioWorklet.addModule(workletUrl);

      const source = audioContext.createMediaStreamSource(stream);
      const processor = new AudioWorkletNode(audioContext, 'pcm-processor');

      processor.port.onmessage = (event) => {
        const pcmData = event.data;
        const base64 = btoa(String.fromCharCode(...new Uint8Array(pcmData.buffer)));
        client.send('/app/speech', base64);
      };

      source.connect(processor);
      processor.connect(audioContext.destination);

      setIsRecording(true);
      setTranscript('');
      setInterimTranscript('');
    } catch (error) {
      console.error('Failed to start recording:', error);
      toast.error('Could not access microphone');
      cleanup();
    }
  };

  const stopSpeechRecording = () => {
    stompClientRef.current?.send('/app/speech/stop', 'stop');
    cleanup();
  };

  useEffect(() => {
    return cleanup;
  }, [cleanup]);

  return {
    isRecording,
    transcript,
    interimTranscript,
    startSpeechRecording,
    stopSpeechRecording,
  };
}