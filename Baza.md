# Baza danych

Wymagany uruchomiony Docker Desktop.

## Uruchomienie

```bash
docker compose up -d
```

## Sprawdzenie

```bash
        docker exec -it peerlearning-db psql -U postgres -d peerlearning -c "\dt"
```

## Reset bazy (po zmianie `schema.sql`)

```bash
docker compose down -v && docker compose up -d
```

## Dane połączenia

| Host | Port | Baza | Użytkownik | Hasło |
|---|---|---|---|---|
| `localhost` | `5432` | `peerlearning` | `postgres` | `haslo` |
