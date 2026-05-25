import { Note } from '@/hooks/use-notes';

export type TranscriptEvent = {
  type: 'INTERIM' | 'FINAL' | 'ERROR' | 'STREAM_CLOSED' | 'STOP' | 'TEST';
  text?: string;
  message?: string;
};

export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
}

export type { Note };