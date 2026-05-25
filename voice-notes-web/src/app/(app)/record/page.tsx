"use client"

import { useState } from 'react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Mic, Square, Save, ArrowLeft } from 'lucide-react'
import { useSpeechToText } from '@/hooks/use-speech-to-text'
import { toast } from 'sonner'
import { api } from '@/lib/api'
import { useRouter } from 'next/navigation'
import Link from 'next/link'

export default function RecordPage() {
  const { 
    isRecording, 
    transcript, 
    interimTranscript, 
    startSpeechRecording, 
    stopSpeechRecording 
  } = useSpeechToText()
  
  const [isSaving, setIsRecording] = useState(false)
  const router = useRouter()

  const saveNote = async () => {
    if (!transcript.trim()) {
      toast.error('No transcript to save');
      return;
    }

    try {
      setIsRecording(true);
      await api.post('/notes', {
        title: `Note ${new Date().toLocaleString()}`,
        transcriptText: transcript.trim(),
        durationMs: 0,
        languageCode: 'en-US'
      });
      toast.success('Note saved successfully');
      router.push('/notes');
    } catch (error) {
      toast.error('Failed to save note');
    } finally {
      setIsRecording(false);
    }
  }

  return (
    <div className="flex min-h-screen flex-col items-center bg-slate-50 p-8">
      <div className="w-full max-w-2xl mb-4">
        <Link href="/notes" className="text-sm flex items-center gap-1 text-slate-500 hover:text-primary transition-colors">
          <ArrowLeft className="size-4" /> Back to Notes
        </Link>
      </div>

      <Card className="w-full max-w-2xl shadow-lg border-none">
        <CardHeader>
          <CardTitle className="text-2xl font-bold flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Mic className={isRecording ? 'text-destructive animate-pulse' : 'text-slate-400'} />
              Record Note
            </div>
            {isRecording && (
              <span className="text-xs bg-destructive/10 text-destructive px-2 py-1 rounded-full animate-pulse uppercase tracking-wider">
                Live
              </span>
            )}
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-6">
          <div className="min-h-[300px] p-6 bg-white rounded-xl border border-slate-100 text-lg leading-relaxed text-slate-800 shadow-inner overflow-y-auto">
            {transcript}
            <span className="text-slate-400">{interimTranscript}</span>
            {!transcript && !interimTranscript && !isRecording && (
              <p className="text-slate-300 italic flex items-center justify-center h-full">
                Tap the button below to start dictating...
              </p>
            )}
          </div>

          <div className="flex justify-center gap-4 py-4">
            {!isRecording ? (
              <Button size="lg" onClick={startSpeechRecording} className="gap-2 h-14 px-8 rounded-full shadow-md hover:shadow-lg transition-all">
                <Mic className="size-6" /> Start Recording
              </Button>
            ) : (
              <Button size="lg" variant="destructive" onClick={stopSpeechRecording} className="gap-2 h-14 px-8 rounded-full shadow-md hover:shadow-lg transition-all animate-in fade-in zoom-in duration-300">
                <Square className="size-6" /> Stop Recording
              </Button>
            )}
            
            {(transcript || interimTranscript) && !isRecording && (
              <Button size="lg" variant="outline" onClick={saveNote} disabled={isSaving} className="gap-2 h-14 px-8 rounded-full shadow-sm hover:bg-slate-50 transition-all">
                <Save className="size-6" /> {isSaving ? 'Saving...' : 'Save Note'}
              </Button>
            )}
          </div>
        </CardContent>
      </Card>
    </div>
  )
}