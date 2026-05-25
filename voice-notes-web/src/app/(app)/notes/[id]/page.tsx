"use client"

import { useNote, useRenameNote, useDeleteNote } from '@/hooks/use-notes'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { ArrowLeft, Save, Trash2, Edit2, Check, X } from 'lucide-react'
import Link from 'next/link'
import { useParams, useRouter } from 'next/navigation'
import { useState, useEffect } from 'react'
import { toast } from 'sonner'

export default function NoteDetailPage() {
  const { id } = useParams()
  const router = useRouter()
  const { data: note, isLoading, error } = useNote(id as string)
  const renameMutation = useRenameNote()
  const deleteMutation = useDeleteNote()

  const [isEditing, setIsEditing] = useState(false)
  const [title, setTitle] = useState('')

  useEffect(() => {
    if (note) {
      setTitle(note.title)
    }
  }, [note])

  const handleRename = async () => {
    if (!title.trim()) return
    try {
      await renameMutation.mutateAsync({ id: note!.id, title })
      setIsEditing(false)
      toast.success('Note renamed')
    } catch (err) {
      toast.error('Failed to rename note')
    }
  }

  const handleDelete = async () => {
    if (confirm('Are you sure you want to delete this note?')) {
      try {
        await deleteMutation.mutateAsync(note!.id)
        toast.success('Note deleted')
        router.push('/notes')
      } catch (err) {
        toast.error('Failed to delete note')
      }
    }
  }

  if (isLoading) return <div className="p-8 text-center">Loading note...</div>
  if (error || !note) return <div className="p-8 text-center text-destructive">Note not found</div>

  return (
    <div className="min-h-screen bg-slate-50 p-8">
      <div className="max-w-3xl mx-auto">
        <Link href="/notes" className="inline-flex items-center gap-1 text-sm text-slate-500 hover:text-primary mb-6 transition-colors">
          <ArrowLeft className="size-4" /> Back to Notes
        </Link>

        <Card className="border-none shadow-sm">
          <CardHeader className="border-b bg-white rounded-t-xl py-6">
            <div className="flex justify-between items-center">
              {isEditing ? (
                <div className="flex items-center gap-2 flex-1 mr-4">
                  <Input 
                    value={title} 
                    onChange={(e) => setTitle(e.target.value)}
                    className="text-xl font-bold h-10"
                    autoFocus
                  />
                  <Button size="icon-sm" onClick={handleRename} className="shrink-0">
                    <Check className="size-4" />
                  </Button>
                  <Button size="icon-sm" variant="ghost" onClick={() => { setIsEditing(false); setTitle(note.title); }} className="shrink-0">
                    <X className="size-4" />
                  </Button>
                </div>
              ) : (
                <div className="flex items-center gap-3">
                  <CardTitle className="text-2xl font-bold text-slate-900">{note.title}</CardTitle>
                  <Button variant="ghost" size="icon-xs" onClick={() => setIsEditing(true)}>
                    <Edit2 className="size-4 text-slate-400" />
                  </Button>
                </div>
              )}
              <Button variant="ghost" size="icon-sm" onClick={handleDelete} className="text-slate-400 hover:text-destructive transition-colors">
                <Trash2 className="size-5" />
              </Button>
            </div>
            <div className="flex items-center gap-4 mt-2 text-sm text-slate-500">
              <span>{new Date(note.createdAt).toLocaleString()}</span>
              <span>•</span>
              <span>{note.languageCode}</span>
            </div>
          </CardHeader>
          <CardContent className="p-8 bg-white rounded-b-xl">
            <div className="prose prose-slate max-w-none">
              <p className="text-lg leading-relaxed text-slate-800 whitespace-pre-wrap">
                {note.transcriptText}
              </p>
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}