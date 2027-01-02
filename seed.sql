-- Typy kwalifikatorów
INSERT INTO qualifier_type (name) VALUES
  ('SUBJECT'), ('LECTURER'), ('EDITION'), ('SEMESTER'), ('LAB');

-- Kwalifikatory
INSERT INTO qualifier (name, qualifier_type_id)
SELECT v.name, t.id
FROM (VALUES
  ('Technologie Obiektowe', 'SUBJECT'),
  ('Sieci komputerowe', 'SUBJECT'),
  ('Bazy danych', 'SUBJECT'),
  ('Algorytmy i struktury danych', 'SUBJECT'),
  ('Adam Kowalczyk', 'LECTURER'),
  ('Ewa Mazur', 'LECTURER'),
  ('Tomasz Lewandowski', 'LECTURER'),
  ('Michał Idzik', 'LECTURER'),
  ('2022', 'EDITION'),
  ('2023', 'EDITION'),
  ('2024', 'EDITION'),
  ('2025', 'EDITION'),
  ('Semestr 1', 'SEMESTER'),
  ('Semestr 2', 'SEMESTER'),
  ('Semestr 3', 'SEMESTER'),
  ('Semestr 4', 'SEMESTER'),
  ('Semestr 5', 'SEMESTER'),
  ('Semestr 6', 'SEMESTER'),
  ('Semestr 7', 'SEMESTER'),
  ('Lab 1', 'LAB'),
  ('Lab 2', 'LAB'),
  ('Lab 3', 'LAB')
) AS v(name, type_name)
JOIN qualifier_type t ON t.name = v.type_name;

-- Drzewiasta struktura kategorii (semestr -> przedmiot -> edycja -> prowadzący / laby)
-- Poziom 1: Semestry (korzenie)
INSERT INTO category_node (parent_id, qualifier_id)
SELECT NULL::integer, q.id
FROM (VALUES
  ('Semestr 1'),
  ('Semestr 3'),
  ('Semestr 5')
) AS v(semester_name)
JOIN qualifier q ON q.name = v.semester_name
  AND q.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'SEMESTER');

-- Poziom 2: Przedmioty pod semestrami
INSERT INTO category_node (parent_id, qualifier_id)
SELECT sem_node.id, sub.id
FROM (VALUES
  ('Semestr 5', 'Technologie Obiektowe'),
  ('Semestr 5', 'Sieci komputerowe'),
  ('Semestr 3', 'Bazy danych'),
  ('Semestr 1', 'Algorytmy i struktury danych')
) AS v(semester_name, subject_name)
JOIN qualifier sem ON sem.name = v.semester_name
  AND sem.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'SEMESTER')
JOIN category_node sem_node ON sem_node.qualifier_id = sem.id AND sem_node.parent_id IS NULL
JOIN qualifier sub ON sub.name = v.subject_name
  AND sub.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'SUBJECT');

-- Poziom 3: Edycje pod przedmiotami
INSERT INTO category_node (parent_id, qualifier_id)
SELECT sub_node.id, ed.id
FROM (VALUES
  ('Semestr 5', 'Technologie Obiektowe', '2023'),
  ('Semestr 5', 'Sieci komputerowe', '2023'),
  ('Semestr 3', 'Bazy danych', '2024'),
  ('Semestr 1', 'Algorytmy i struktury danych', '2025')
) AS v(semester_name, subject_name, edition_name)
JOIN qualifier sem ON sem.name = v.semester_name
  AND sem.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'SEMESTER')
JOIN category_node sem_node ON sem_node.qualifier_id = sem.id AND sem_node.parent_id IS NULL
JOIN qualifier sub ON sub.name = v.subject_name
  AND sub.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'SUBJECT')
JOIN category_node sub_node ON sub_node.qualifier_id = sub.id AND sub_node.parent_id = sem_node.id
JOIN qualifier ed ON ed.name = v.edition_name
  AND ed.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'EDITION');

-- Poziom 4: Prowadzący i laby pod edycjami
INSERT INTO category_node (parent_id, qualifier_id)
SELECT ed_node.id, leaf.id
FROM (VALUES
  ('Semestr 5', 'Technologie Obiektowe', '2023', 'Michał Idzik', 'LECTURER'),
  ('Semestr 5', 'Technologie Obiektowe', '2023', 'Adam Kowalczyk', 'LECTURER'),
  ('Semestr 5', 'Technologie Obiektowe', '2023', 'Lab 1', 'LAB'),
  ('Semestr 5', 'Technologie Obiektowe', '2023', 'Lab 2', 'LAB'),
  ('Semestr 5', 'Sieci komputerowe', '2023', 'Ewa Mazur', 'LECTURER'),
  ('Semestr 5', 'Sieci komputerowe', '2023', 'Lab 1', 'LAB'),
  ('Semestr 5', 'Sieci komputerowe', '2023', 'Lab 2', 'LAB'),
  ('Semestr 5', 'Sieci komputerowe', '2023', 'Lab 3', 'LAB'),
  ('Semestr 3', 'Bazy danych', '2024', 'Ewa Mazur', 'LECTURER'),
  ('Semestr 3', 'Bazy danych', '2024', 'Tomasz Lewandowski', 'LECTURER'),
  ('Semestr 3', 'Bazy danych', '2024', 'Lab 1', 'LAB'),
  ('Semestr 3', 'Bazy danych', '2024', 'Lab 2', 'LAB'),
  ('Semestr 1', 'Algorytmy i struktury danych', '2025', 'Tomasz Lewandowski', 'LECTURER'),
  ('Semestr 1', 'Algorytmy i struktury danych', '2025', 'Lab 1', 'LAB'),
  ('Semestr 1', 'Algorytmy i struktury danych', '2025', 'Lab 2', 'LAB')
) AS v(semester_name, subject_name, edition_name, leaf_name, leaf_type)
JOIN qualifier sem ON sem.name = v.semester_name
  AND sem.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'SEMESTER')
JOIN category_node sem_node ON sem_node.qualifier_id = sem.id AND sem_node.parent_id IS NULL
JOIN qualifier sub ON sub.name = v.subject_name
  AND sub.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'SUBJECT')
JOIN category_node sub_node ON sub_node.qualifier_id = sub.id AND sub_node.parent_id = sem_node.id
JOIN qualifier ed ON ed.name = v.edition_name
  AND ed.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'EDITION')
JOIN category_node ed_node ON ed_node.qualifier_id = ed.id AND ed_node.parent_id = sub_node.id
JOIN qualifier leaf ON leaf.name = v.leaf_name
  AND leaf.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = v.leaf_type);

-- Użytkownicy
INSERT INTO app_user (first_name, last_name, edition_id, current_semester_id)
SELECT v.first_name, v.last_name, e.id, s.id
FROM (VALUES
  ('Jan', 'Kowalski', '2023', 'Semestr 5'),
  ('Anna', 'Nowak', '2023', 'Semestr 5'),
  ('Piotr', 'Wiśniewski', '2024', 'Semestr 3'),
  ('Katarzyna', 'Zielińska', '2025', 'Semestr 1')
) AS v(first_name, last_name, edition, semester)
JOIN qualifier e ON e.name = v.edition  AND e.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'EDITION')
JOIN qualifier s ON s.name = v.semester AND s.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'SEMESTER');

-- Posty
INSERT INTO post (user_id, title, body, created_at)
SELECT u.id, v.title, v.body, now() - v.age
FROM (VALUES
  ('Kowalski', 'Różnica między klasą abstrakcyjną a interfejsem',
   'Kiedy w praktyce wybierać interfejs, a kiedy klasę abstrakcyjną? Na zajęciach nie było to jasno wyjaśnione.', interval '5 days'),
  ('Nowak', 'Jak policzyć maskę podsieci?',
   'Mam adres 192.168.10.0/26. Jak krok po kroku wyznaczyć zakres adresów hostów?', interval '3 days'),
  ('Wiśniewski', 'Kiedy stosować indeksy w bazie danych?',
   'Czy indeks na każdej kolumnie ma sens? Jak to wpływa na INSERT?', interval '2 days'),
  ('Zielińska', 'Złożoność quicksort w najgorszym przypadku',
   'Dlaczego pesymistyczna złożoność wynosi O(n^2) i jak jej uniknąć?', interval '1 day'),
  ('Kowalski', 'Wzorzec Strategy – przykład użycia',
   'Czy ktoś ma dobry przykład zastosowania wzorca Strategy w projekcie z zajęć?', interval '6 hours')
) AS v(last_name, title, body, age)
JOIN app_user u ON u.last_name = v.last_name;

-- Kwalifikatory postów
INSERT INTO post_qualifier (post_id, qualifier_id)
SELECT p.id, q.id
FROM (VALUES
  ('Różnica między klasą abstrakcyjną a interfejsem', 'Technologie Obiektowe'),
  ('Różnica między klasą abstrakcyjną a interfejsem', 'Adam Kowalczyk'),
  ('Różnica między klasą abstrakcyjną a interfejsem', '2023'),
  ('Jak policzyć maskę podsieci?', 'Sieci komputerowe'),
  ('Jak policzyć maskę podsieci?', 'Ewa Mazur'),
  ('Jak policzyć maskę podsieci?', 'Semestr 5'),
  ('Kiedy stosować indeksy w bazie danych?', 'Bazy danych'),
  ('Kiedy stosować indeksy w bazie danych?', '2024'),
  ('Złożoność quicksort w najgorszym przypadku', 'Algorytmy i struktury danych'),
  ('Złożoność quicksort w najgorszym przypadku', 'Tomasz Lewandowski'),
  ('Wzorzec Strategy – przykład użycia', 'Technologie Obiektowe'),
  ('Wzorzec Strategy – przykład użycia', '2023'),
  ('Wzorzec Strategy – przykład użycia', 'Semestr 5'),
  ('Jak policzyć maskę podsieci?', 'Lab 1'),
  ('Wzorzec Strategy – przykład użycia', 'Lab 2')
) AS v(post_title, qualifier_name)
JOIN post p ON p.title = v.post_title
JOIN qualifier q ON q.name = v.qualifier_name;

-- Odpowiedzi
INSERT INTO answer (post_id, user_id, content, created_at)
SELECT p.id, u.id, v.content, now() - v.age
FROM (VALUES
  ('Różnica między klasą abstrakcyjną a interfejsem', 'Nowak',
   'Interfejs opisuje kontrakt, a klasa abstrakcyjna może dodatkowo trzymać stan i wspólną implementację.', interval '4 days'),
  ('Różnica między klasą abstrakcyjną a interfejsem', 'Wiśniewski',
   'Klasę możesz dziedziczyć tylko jedną, a interfejsów zaimplementować wiele. To często rozstrzyga wybór.', interval '4 days'),
  ('Jak policzyć maskę podsieci?', 'Kowalski',
   '/26 to 64 adresy, z czego 62 dla hostów. Zakres to 192.168.10.1 – 192.168.10.62.', interval '2 days'),
  ('Kiedy stosować indeksy w bazie danych?', 'Nowak',
   'Indeksuj kolumny używane w WHERE i JOIN. Każdy indeks spowalnia zapisy, więc nie dodawaj ich wszędzie.', interval '1 day'),
  ('Złożoność quicksort w najgorszym przypadku', 'Kowalski',
   'Dzieje się tak przy złym wyborze pivota (np. dane już posortowane). Losowy pivot lub mediana z trzech to rozwiązują.', interval '20 hours')
) AS v(post_title, last_name, content, age)
JOIN post p ON p.title = v.post_title
JOIN app_user u ON u.last_name = v.last_name;

-- Aktualizacja licznika odpowiedzi
UPDATE post SET answer_count = (SELECT COUNT(*) FROM answer a WHERE a.post_id = post.id);
