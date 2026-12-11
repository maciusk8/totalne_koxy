import { useState, type FormEvent } from 'react';
import { Link, NavLink, useNavigate, useSearchParams } from 'react-router-dom';
import { Button, SearchIcon } from '@/shared/ui';
import { ActiveUserMenu, useActiveUser } from '@/features/users';
import styles from './TopBar.module.css';

export function TopBar() {
  const { activeUser } = useActiveUser();
  const [searchParams] = useSearchParams();
  const [query, setQuery] = useState(searchParams.get('q') ?? '');
  const navigate = useNavigate();

  function handleSearchSubmit(event: FormEvent) {
    event.preventDefault();
    const trimmed = query.trim();
    navigate(trimmed ? `/?q=${encodeURIComponent(trimmed)}` : '/');
  }

  const profilePath = activeUser ? `/users/${activeUser.id}` : '/users/1';

  return (
    <header className={styles.topbar}>
      <div className={styles.inner}>
        <Link to="/" className={styles.wordmark}>
          Student <em>Overflow</em>
        </Link>

        <nav className={styles.nav} aria-label="Główna nawigacja">
          <NavLink
            to="/"
            end
            className={({ isActive }) => `${styles.navLink} ${isActive ? styles.active : ''}`}
          >
            Pytania
          </NavLink>
          <NavLink
            to={profilePath}
            className={({ isActive }) => `${styles.navLink} ${isActive ? styles.active : ''}`}
          >
            Studenci
          </NavLink>
        </nav>

        <div className={styles.right}>
          <form className={styles.search} role="search" onSubmit={handleSearchSubmit}>
            <SearchIcon />
            <input
              type="search"
              className={styles.searchInput}
              placeholder="Szukaj"
              aria-label="Szukaj pytań"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
            />
          </form>

          <Link to="/qualifier-type">
            <Button variant="outline">Dodaj tag</Button>
          </Link>

          <Link to="/ask">
            <Button variant="primary">Zadaj pytanie</Button>
          </Link>

          <ActiveUserMenu />
        </div>
      </div>
    </header>
  );
}
