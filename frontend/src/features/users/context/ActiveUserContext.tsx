import { createContext, useCallback, useContext, useMemo, useState, type ReactNode } from 'react';
import type { AppUser } from '@/shared/types/domain';
import { useUsersQuery } from '@/features/users/api/useUsersQuery';

interface ActiveUserContextValue {
  activeUser: AppUser | null;
  users: AppUser[];
  setActiveUserId: (id: number) => void;
}

const STORAGE_KEY = 'student_overflow_active_user_id';
const ActiveUserContext = createContext<ActiveUserContextValue | null>(null);

export function ActiveUserProvider({ children }: { children: ReactNode }) {
  const { data: users = [] } = useUsersQuery();
  const [storedId, setStoredId] = useState<number>(() => {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? Number(raw) : 1;
  });

  const setActiveUserId = useCallback((id: number) => {
    setStoredId(id);
    localStorage.setItem(STORAGE_KEY, String(id));
  }, []);

  const activeUser = useMemo(
    () => users.find((u) => u.id === storedId) ?? users[0] ?? null,
    [users, storedId],
  );

  const value = useMemo(
    () => ({ activeUser, users, setActiveUserId }),
    [activeUser, users, setActiveUserId],
  );

  return <ActiveUserContext.Provider value={value}>{children}</ActiveUserContext.Provider>;
}

export function useActiveUser(): ActiveUserContextValue {
  const ctx = useContext(ActiveUserContext);
  if (!ctx) throw new Error('useActiveUser must be used within ActiveUserProvider');
  return ctx;
}
