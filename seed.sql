-- Typy kwalifikatorów
INSERT INTO qualifier_type (name) VALUES
  ('SUBJECT'), ('LECTURER'), ('EDITION'), ('SEMESTER');

-- Kwalifikatory
INSERT INTO qualifier (name, qualifier_type_id)
SELECT v.name, t.id
FROM (VALUES
  ('Wstęp do informatyki', 'SUBJECT'),
  ('Programowanie w C++', 'SUBJECT'),
  ('Algorytmy i struktury danych', 'SUBJECT'),
  ('Architektura komputerów', 'SUBJECT'),
  ('Bazy danych', 'SUBJECT'),
  ('Systemy operacyjne', 'SUBJECT'),
  ('Technologie Obiektowe', 'SUBJECT'),
  ('Sieci komputerowe', 'SUBJECT'),
  ('Inżynieria oprogramowania', 'SUBJECT'),
  ('Adam Kowalczyk', 'LECTURER'),
  ('Ewa Mazur', 'LECTURER'),
  ('Tomasz Lewandowski', 'LECTURER'),
  ('Marek Kamiński', 'LECTURER'),
  ('Magdalena Wójcik', 'LECTURER'),
  ('2021', 'EDITION'),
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
  ('Semestr 7', 'SEMESTER')
) AS v(name, type_name)
JOIN qualifier_type t ON t.name = v.type_name;

-- Użytkownicy
INSERT INTO app_user (first_name, last_name, edition_id, current_semester_id)
SELECT v.first_name, v.last_name, e.id, s.id
FROM (VALUES
  ('Jan', 'Kowalski', '2023', 'Semestr 5'),
  ('Anna', 'Nowak', '2023', 'Semestr 5'),
  ('Piotr', 'Wiśniewski', '2024', 'Semestr 3'),
  ('Katarzyna', 'Zielińska', '2025', 'Semestr 1'),
  ('Michał', 'Kaczmarek', '2022', 'Semestr 7'),
  ('Zofia', 'Dąbrowska', '2024', 'Semestr 3')
) AS v(first_name, last_name, edition, semester)
JOIN qualifier e ON e.name = v.edition  AND e.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'EDITION')
JOIN qualifier s ON s.name = v.semester AND s.qualifier_type_id = (SELECT id FROM qualifier_type WHERE name = 'SEMESTER');

-- Posty
INSERT INTO post (user_id, title, body, created_at)
SELECT u.id, v.title, v.body, now() - v.age
FROM (VALUES
  ('Kowalski', 'Wzorzec Strategy – przykład użycia w projekcie z zajęć',
   'Zastanawiam się, kiedy lepiej użyć interfejsu funkcyjnego i lambdy zamiast osobnych klas strategii. Ktoś ma dobry przykład zastosowania wzorca Strategy w projekcie z Technologii Obiektowych?',
   interval '4 hours'),

  ('Dąbrowska', 'Deadlock przy dwóch muteksach w C++ — jak go uniknąć?',
   'Na laboratoriach z Systemów Operacyjnych mam dwa wątki, które blokują `mutexA` i `mutexB` w odwrotnej kolejności. Czasem program wisi na amen. Czy `std::scoped_lock` załatwia sprawę od ręki?' || E'\n\n```cpp\nstd::scoped_lock lock(mutexA, mutexB);\n```',
   interval '10 hours'),

  ('Zielińska', 'Dlaczego quicksort ma O(n²) w najgorszym przypadku?',
   'Rozumiem średni przypadek, ale nie widzę, skąd bierze się pesymistyczna złożoność `O(n^2)` i jak jej uniknąć przy implementacji na laboratoriach z AiSD.',
   interval '1 day'),

  ('Wiśniewski', 'Kiedy indeks w PostgreSQL faktycznie pomaga?',
   'Czy indeks na każdej kolumnie ma sens? Jak to wpływa na `INSERT` i `UPDATE` przy większych tabelach oraz kiedy planner w ogóle ignoruje indeks B-tree?',
   interval '2 days'),

  ('Nowak', 'Jak policzyć zakres hostów dla 192.168.10.0/26?',
   'Potrzebuję krok po kroku: adres sieci, broadcast i pierwszy/ostatni host. Na kolokwium z Sieci Komputerowych zawsze się gubię przy maskach podsieci.',
   interval '3 days'),

  ('Kaczmarek', 'Różnica między klasą abstrakcyjną a interfejsem w Java 21',
   'Odkąd interfejsy w Javie wspierają metody `default`, granica między interfejsem a klasą abstrakcyjną trochę mi się zaciera. Mam poniższy fragment z laboratorium — czy `Shape` powinno zostać klasą abstrakcyjną?' || E'\n\n```java\npublic abstract class Shape {\n    protected final String color;\n\n    protected Shape(String color) {\n        this.color = color;\n    }\n\n    public abstract double area();\n}\n```',
   interval '4 days'),

  ('Zielińska', 'Wskaźnik na wskaźnik (int**) w C++ — kiedy tego używać?',
   'Na wykładzie pojawiło się przekazywanie `Node** head` do funkcji modyfikującej początek listy jednokierunkowej. Dlaczego zwykłe `Node* head` nie wystarcza i czy w C++ nie lepiej użyć referencji `Node*&`?',
   interval '5 days'),

  ('Kowalski', 'Normalizacja bazy do 3NF — przykład z tabelą zamówień',
   'Mam tabelę `orders(id, client_id, client_city, product_id, product_price)`. Czy samo przeniesienie `client_city` do `clients` wystarczy do spełnienia 3NF?',
   interval '6 days'),

  ('Wiśniewski', 'Jak działa stos wywołań przy rekurencji ogonowej w asemblerze?',
   'Prowadzący wspomniał, że kompilator potrafi zamienić rekurencję ogonową na zwykły skok `jmp` zamiast `call`. Co dokładnie dzieje się wtedy ze wskaźnikiem `RSP`?',
   interval '8 days'),

  ('Nowak', 'Diagram sekwencji UML — kiedy strzałka przerywana, a kiedy ciągła?',
   'Przygotowujemy dokumentację do projektu z Inżynierii Oprogramowania. Czy odpowiedź zwrotna (`return message`) zawsze musi być przerywana, czy można ją pominąć przy prostych getterach?',
   interval '10 days'),

  ('Kaczmarek', 'Różnica między procesem a wątkiem w kontekście przestrzeni adresowej',
   'Dlaczego przełączenie kontekstu między wątkami tego samego procesu jest tańsze niż między dwoma osobnymi procesami? Chodzi głównie o TLB i tablice stron?',
   interval '12 days'),

  ('Zielińska', 'Jak działa reprezentacja liczb zmiennoprzecinkowych IEEE 754 (float)?',
   'Dlaczego `0.1 + 0.2 != 0.3` w C i Pythonie? Próbuję rozpisać mantysę i wykładnik dla `0.1` w zapisie binarnym, ale wychodzi mi ułamek okresowy.',
   interval '14 days')
) AS v(last_name, title, body, age)
JOIN app_user u ON u.last_name = v.last_name;

-- Kwalifikatory postów
INSERT INTO post_qualifier (post_id, qualifier_id)
SELECT p.id, q.id
FROM (VALUES
  ('Wzorzec Strategy – przykład użycia w projekcie z zajęć', 'Technologie Obiektowe'),
  ('Wzorzec Strategy – przykład użycia w projekcie z zajęć', 'Adam Kowalczyk'),
  ('Wzorzec Strategy – przykład użycia w projekcie z zajęć', '2023'),
  ('Wzorzec Strategy – przykład użycia w projekcie z zajęć', 'Semestr 5'),

  ('Deadlock przy dwóch muteksach w C++ — jak go uniknąć?', 'Systemy operacyjne'),
  ('Deadlock przy dwóch muteksach w C++ — jak go uniknąć?', 'Marek Kamiński'),
  ('Deadlock przy dwóch muteksach w C++ — jak go uniknąć?', '2024'),
  ('Deadlock przy dwóch muteksach w C++ — jak go uniknąć?', 'Semestr 4'),

  ('Dlaczego quicksort ma O(n²) w najgorszym przypadku?', 'Algorytmy i struktury danych'),
  ('Dlaczego quicksort ma O(n²) w najgorszym przypadku?', 'Tomasz Lewandowski'),
  ('Dlaczego quicksort ma O(n²) w najgorszym przypadku?', '2025'),
  ('Dlaczego quicksort ma O(n²) w najgorszym przypadku?', 'Semestr 2'),

  ('Kiedy indeks w PostgreSQL faktycznie pomaga?', 'Bazy danych'),
  ('Kiedy indeks w PostgreSQL faktycznie pomaga?', 'Magdalena Wójcik'),
  ('Kiedy indeks w PostgreSQL faktycznie pomaga?', '2024'),
  ('Kiedy indeks w PostgreSQL faktycznie pomaga?', 'Semestr 3'),

  ('Jak policzyć zakres hostów dla 192.168.10.0/26?', 'Sieci komputerowe'),
  ('Jak policzyć zakres hostów dla 192.168.10.0/26?', 'Ewa Mazur'),
  ('Jak policzyć zakres hostów dla 192.168.10.0/26?', '2023'),
  ('Jak policzyć zakres hostów dla 192.168.10.0/26?', 'Semestr 5'),

  ('Różnica między klasą abstrakcyjną a interfejsem w Java 21', 'Technologie Obiektowe'),
  ('Różnica między klasą abstrakcyjną a interfejsem w Java 21', 'Adam Kowalczyk'),
  ('Różnica między klasą abstrakcyjną a interfejsem w Java 21', '2022'),
  ('Różnica między klasą abstrakcyjną a interfejsem w Java 21', 'Semestr 5'),

  ('Wskaźnik na wskaźnik (int**) w C++ — kiedy tego używać?', 'Programowanie w C++'),
  ('Wskaźnik na wskaźnik (int**) w C++ — kiedy tego używać?', 'Tomasz Lewandowski'),
  ('Wskaźnik na wskaźnik (int**) w C++ — kiedy tego używać?', '2025'),
  ('Wskaźnik na wskaźnik (int**) w C++ — kiedy tego używać?', 'Semestr 1'),

  ('Normalizacja bazy do 3NF — przykład z tabelą zamówień', 'Bazy danych'),
  ('Normalizacja bazy do 3NF — przykład z tabelą zamówień', 'Magdalena Wójcik'),
  ('Normalizacja bazy do 3NF — przykład z tabelą zamówień', '2023'),
  ('Normalizacja bazy do 3NF — przykład z tabelą zamówień', 'Semestr 3'),

  ('Jak działa stos wywołań przy rekurencji ogonowej w asemblerze?', 'Architektura komputerów'),
  ('Jak działa stos wywołań przy rekurencji ogonowej w asemblerze?', 'Marek Kamiński'),
  ('Jak działa stos wywołań przy rekurencji ogonowej w asemblerze?', '2024'),
  ('Jak działa stos wywołań przy rekurencji ogonowej w asemblerze?', 'Semestr 2'),

  ('Diagram sekwencji UML — kiedy strzałka przerywana, a kiedy ciągła?', 'Inżynieria oprogramowania'),
  ('Diagram sekwencji UML — kiedy strzałka przerywana, a kiedy ciągła?', 'Adam Kowalczyk'),
  ('Diagram sekwencji UML — kiedy strzałka przerywana, a kiedy ciągła?', '2023'),
  ('Diagram sekwencji UML — kiedy strzałka przerywana, a kiedy ciągła?', 'Semestr 6'),

  ('Różnica między procesem a wątkiem w kontekście przestrzeni adresowej', 'Systemy operacyjne'),
  ('Różnica między procesem a wątkiem w kontekście przestrzeni adresowej', 'Marek Kamiński'),
  ('Różnica między procesem a wątkiem w kontekście przestrzeni adresowej', '2022'),
  ('Różnica między procesem a wątkiem w kontekście przestrzeni adresowej', 'Semestr 4'),

  ('Jak działa reprezentacja liczb zmiennoprzecinkowych IEEE 754 (float)?', 'Wstęp do informatyki'),
  ('Jak działa reprezentacja liczb zmiennoprzecinkowych IEEE 754 (float)?', '2025'),
  ('Jak działa reprezentacja liczb zmiennoprzecinkowych IEEE 754 (float)?', 'Semestr 1')
) AS v(post_title, qualifier_name)
JOIN post p ON p.title = v.post_title
JOIN qualifier q ON q.name = v.qualifier_name;

-- Odpowiedzi
INSERT INTO answer (post_id, user_id, data, created_at)
SELECT p.id, u.id, v.data, now() - v.age
FROM (VALUES
  ('Deadlock przy dwóch muteksach w C++ — jak go uniknąć?', 'Kaczmarek',
   'Tak, `std::scoped_lock(mutexA, mutexB)` używa wewnętrznie algorytmu unikania zakleszczeń (odpowiednika `std::lock`), więc kolejność podania muteksów nie powoduje już deadlocka.', interval '8 hours'),

  ('Dlaczego quicksort ma O(n²) w najgorszym przypadku?', 'Kowalski',
   'Pesymistyczne `O(n^2)` pojawia się, gdy pivot za każdym razem dzieli tablicę skrajnie nierówno (np. 0 i `n-1` elementów — tak dzieje się przy wyborze pierwszego elementu na już posortowanych danych). Losowy pivot albo mediana z trzech w praktyce rozwiązują problem.', interval '20 hours'),

  ('Kiedy indeks w PostgreSQL faktycznie pomaga?', 'Nowak',
   'Indeksuj kolumny używane w `WHERE`, `JOIN` i `ORDER BY`. Każdy indeks trzeba aktualizować przy `INSERT`/`UPDATE`, a przy bardzo małych tabelach planner i tak wybierze `Seq Scan`, bo jest tańszy niż skakanie po B-drzewie.', interval '1 day'),

  ('Jak policzyć zakres hostów dla 192.168.10.0/26?', 'Kowalski',
   '`/26` zostawia 6 bitów na hosty (`2^6 = 64` adresy), z czego 62 są użyteczne. Adres sieci to `192.168.10.0`, broadcast `192.168.10.63`, więc hosty to `192.168.10.1 – 192.168.10.62`.', interval '2 days'),

  ('Różnica między klasą abstrakcyjną a interfejsem w Java 21', 'Nowak',
   'Interfejs opisuje kontrakt (co obiekt potrafi robić, np. `Drawable`, `Comparable`), a klasa abstrakcyjna może dodatkowo trzymać stan (pola jak `color` w Twoim przykładzie), konstruktor i wspólną logikę bazową.', interval '3 days'),

  ('Różnica między klasą abstrakcyjną a interfejsem w Java 21', 'Wiśniewski',
   'Klasę możesz dziedziczyć tylko jedną, a interfejsów zaimplementować wiele. Zazwyczaj definiujemy interfejs jako typ publiczny, a klasę abstrakcyjną zostawiamy opcjonalnie jako bazę (np. `AbstractList` w JDK).', interval '3 days'),

  ('Wskaźnik na wskaźnik (int**) w C++ — kiedy tego używać?', 'Kaczmarek',
   'Gdy przekazujesz `Node* head` przez wartość, funkcja dostaje lokalną kopię wskaźnika i zmiana `head = newNode` nie jest widoczna na zewnątrz. W C++ faktycznie czyściej użyć referencji do wskaźnika `Node*& head`, a `Node**` zostawić do API w czystym C.', interval '4 days'),

  ('Normalizacja bazy do 3NF — przykład z tabelą zamówień', 'Wiśniewski',
   'Jeszcze nie — masz tam również zależność przechodnią `product_id -> product_price` (albo zależność częściową w pozycjach zamówienia). Warto wydzielić `products(id, price)` i osobną tabelę `order_items`.', interval '5 days'),

  ('Jak działa stos wywołań przy rekurencji ogonowej w asemblerze?', 'Kowalski',
   'Przy TCO (tail call optimization) kompilator nadpisuje bieżące argumenty w rejestrach/na stosie i wykonuje `jmp` zamiast `call`, więc `RSP` nie rośnie i nie odkłada się nowy adres powrotu.', interval '7 days'),

  ('Różnica między procesem a wątkiem w kontekście przestrzeni adresowej', 'Nowak',
   'Dokładnie tak — wątki tego samego procesu dzielą tę samą przestrzeń adresową, więc przełączenie nie wymaga przeładowania rejestru `CR3` ani unieważniania wpisów TLB dla pamięci wirtualnej.', interval '11 days'),

  ('Jak działa reprezentacja liczb zmiennoprzecinkowych IEEE 754 (float)?', 'Kowalski',
   'W systemie dwójkowym `0.1` to nieskończony ułamek `0.0001100110011...₂`, tak jak `1/3` w dziesiętnym. Po zaokrągleniu do 23 bitów mantysy powstaje drobny błąd reprezentacji.', interval '13 days')
) AS v(post_title, last_name, data, age)
JOIN post p ON p.title = v.post_title
JOIN app_user u ON u.last_name = v.last_name;

-- Aktualizacja licznika odpowiedzi
UPDATE post SET answer_count = (SELECT COUNT(*) FROM answer a WHERE a.post_id = post.id);
