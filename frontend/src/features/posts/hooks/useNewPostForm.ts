import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { useActiveUser } from '@/features/users';
import { useCreatePostMutation } from '../api/usePostsQuery';

export function useNewPostForm() {
  const { activeUser } = useActiveUser();
  const navigate = useNavigate();
  const createPost = useCreatePostMutation();

  const [title, setTitle] = useState('');
  const [body, setBody] = useState('');
  const [qualifierIds, setQualifierIds] = useState<number[]>([]);
  const [initializedForUser, setInitializedForUser] = useState<number | null>(null);

  // Pre-fill active student's edition & current semester as sensible defaults
  useEffect(() => {
    if (!activeUser || initializedForUser === activeUser.id) return;
    const defaults = [activeUser.editionId, activeUser.currentSemesterId].filter(
      (id): id is number => id !== null,
    );
    setQualifierIds(defaults);
    setInitializedForUser(activeUser.id);
  }, [activeUser, initializedForUser]);

  const toggleQualifier = useCallback((id: number) => {
    setQualifierIds((prev) => (prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]));
  }, []);

  const canSubmit = Boolean(
    activeUser && title.trim().length >= 5 && body.trim().length >= 10 && qualifierIds.length >= 1,
  );

  const handleSubmit = useCallback(
    async (event: FormEvent) => {
      event.preventDefault();
      if (!activeUser || !canSubmit) return;
      const created = await createPost.mutateAsync({
        userId: activeUser.id,
        title,
        data: body,
        qualifierIds,
      });
      navigate(`/posts/${created.id}`);
    },
    [activeUser, canSubmit, createPost, title, body, qualifierIds, navigate],
  );

  return {
    activeUser,
    title,
    setTitle,
    body,
    setBody,
    qualifierIds,
    toggleQualifier,
    canSubmit,
    isSubmitting: createPost.isPending,
    handleSubmit,
  };
}
