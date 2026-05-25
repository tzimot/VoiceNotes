import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { api } from '@/lib/api';

export interface Note {
  id: number;
  title: string;
  transcriptText: string;
  durationMs: number;
  languageCode: string;
  createdAt: string;
  updatedAt: string;
}

export function useNotes(page = 0, size = 10) {
  return useQuery({
    queryKey: ['notes', page, size],
    queryFn: async () => {
      const { data } = await api.get(`/notes?page=${page}&size=${size}`);
      return data;
    },
  });
}

export function useNote(id: string | number) {
  return useQuery({
    queryKey: ['note', id],
    queryFn: async () => {
      const { data } = await api.get(`/notes/${id}`);
      return data as Note;
    },
    enabled: !!id,
  });
}

export function useRenameNote() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async ({ id, title }: { id: number; title: string }) => {
      const { data } = await api.patch(`/notes/${id}`, { title });
      return data;
    },
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: ['notes'] });
      queryClient.invalidateQueries({ queryKey: ['note', variables.id] });
    },
  });
}

export function useDeleteNote() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (id: number) => {
      await api.delete(`/notes/${id}`);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['notes'] });
    },
  });
}