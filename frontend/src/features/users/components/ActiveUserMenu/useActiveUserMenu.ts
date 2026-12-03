import { useCallback, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useClickOutside } from '@/shared/hooks/useClickOutside';
import { useActiveUser } from '../../context/ActiveUserContext';

export function useActiveUserMenu() {
  const [open, setOpen] = useState(false);
  const containerRef = useRef<HTMLDivElement>(null);
  const navigate = useNavigate();
  const { activeUser, users, setActiveUserId } = useActiveUser();

  const close = useCallback(() => setOpen(false), []);
  useClickOutside(containerRef, close, open);

  const handleSelectUser = useCallback(
    (userId: number) => {
      setActiveUserId(userId);
      setOpen(false);
    },
    [setActiveUserId],
  );

  const handleOpenProfile = useCallback(() => {
    if (!activeUser) return;
    setOpen(false);
    navigate(`/users/${activeUser.id}`);
  }, [activeUser, navigate]);

  return {
    containerRef,
    open,
    toggleOpen: () => setOpen((prev) => !prev),
    activeUser,
    users,
    handleSelectUser,
    handleOpenProfile,
  };
}
