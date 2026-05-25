"use client"

import { useNotes, useDeleteNote } from '@/hooks/use-notes'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from '@/components/ui/card'
import { Mic, Trash2, FileText, Plus, LogOut } from 'lucide-react'
import Link from 'next/link'
import { toast } from 'sonner'
import { api } from '@/lib/api'
import { useRouter } from 'next/navigation'

export default function NotesPage() {
  const { data, isLoading, error } = useNotes()
  const deleteMutation = useDeleteNote()
  const router = useRouter()

  const handleDelete = async (id: number) => {
    if (confirm('Are you sure you want to delete this note?')) {
      try {
        await deleteMutation.mutateAsync(id)
        toast.success('Note deleted')
      } catch (err) {
        toast.error('Failed to delete note')
      }
    }
  }

  const handleLogout = async () => {
    try {
      await api.post('/auth/logout')
      router.push('/login')
    } catch (err) {
      toast.error('Logout failed')
    }
  }

  if (isLoading) return <div className="p-8 text-center">Loading notes...</div>
  if (error) return <div className="p-8 text-center text-destructive">Failed to load notes</div>

  const notes = data?.content || []

  return (
    <div className="min-h-screen bg-slate-50 p-8">
      <div className="max-w-4xl mx-auto">
        <header className="flex justify-between items-center mb-8">
          <div>
            <h1 className="text-3xl font-bold text-slate-900">My Notes</h1>
            <p className="text-slate-500">Manage your voice-to-text transcriptions</p>
          </div>
          <div className="flex gap-2">
            <Button variant="ghost" onClick={handleLogout} className="gap-2">
              <LogOut className="size-4" /> Logout
            </Button>
            <Link href="/record">
              <Button className="gap-2 rounded-full px-6">
                <Plus className="size-4" /> New Note
              </Button>
            </Link>
          </div>
        </header>

        {notes.length === 0 ? (
          <Card className="border-dashed border-2 bg-transparent">
            <CardContent className="flex flex-col items-center justify-center py-20 gap-4">
              <div className="bg-slate-100 p-4 rounded-full">
                <FileText className="size-10 text-slate-400" />
              </div>
              <p className="text-slate-500 font-medium text-lg">No notes found yet</p>
              <Link href="/record">
                <Button variant="outline" className="mt-2">Start your first recording</Button>
              </Link>
            </CardContent>
          </Card>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {notes.map((note: any) => (
              <Card key={note.id} className="group hover:shadow-md transition-all border-none">
                <CardHeader className="pb-2">
                  <div className="flex justify-between items-start">
                    <Link href={`/notes/${note.id}`} className="flex-1">
                      <CardTitle className="text-lg font-semibold hover:text-primary transition-colors cursor-pointer line-clamp-1">
                        {note.title}
                      </CardTitle>
                    </Link>
                    <Button 
                      variant="ghost" 
                      size="icon-sm" 
                      onClick={() => handleDelete(note.id)}
                      className="text-slate-400 hover:text-destructive transition-colors"
                    >
                      <Trash2 className="size-4" />
                    </Button>
                  </div>
                  <CardDescription className="flex items-center gap-2">
                    {new Date(note.createdAt).toLocaleDateString()} • {note.languageCode}
                  </CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-slate-600 line-clamp-3 text-sm leading-relaxed">
                    {note.transcriptText}
                  </p>
                </CardContent>
              </Card>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}