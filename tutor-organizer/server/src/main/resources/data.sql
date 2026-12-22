-- Тестовые данные. Каждая вставка выполняется, только если таблица пустая,
-- поэтому при повторных запусках сервера записи не дублируются.

INSERT INTO student (full_name, contact, grade, goal)
SELECT * FROM (VALUES
    ('Иван Петров', '+7 900 111-22-33', '11 класс', 'ЕГЭ по информатике'),
    ('Мария Соколова', '@maria_sokolova', 'B1', 'Разговорный английский'),
    ('Алексей Смирнов', '+7 900 444-55-66', '9 класс', 'ОГЭ по математике')
) AS v(full_name, contact, grade, goal)
WHERE NOT EXISTS (SELECT 1 FROM student);

INSERT INTO topic (title, description, material_url, difficulty)
SELECT * FROM (VALUES
    ('Циклы в Java', 'Циклы for и while', 'https://example.com/loops', 'EASY'),
    ('Массивы', 'Одномерные и двумерные массивы', 'https://example.com/arrays', 'MEDIUM'),
    ('Present Perfect', 'Образование и употребление времени', 'https://example.com/perfect', 'MEDIUM'),
    ('Квадратные уравнения', 'Дискриминант и теорема Виета', 'https://example.com/quadratic', 'HARD')
) AS v(title, description, material_url, difficulty)
WHERE NOT EXISTS (SELECT 1 FROM topic);

INSERT INTO lesson (student_id, topic_id, date_time, duration_minutes, status, note)
SELECT s.id, t.id, v.dt, v.dur, v.st, v.note
FROM (VALUES
    ('Иван Петров', 'Циклы в Java', TIMESTAMP '2026-12-14 16:00:00', 60, 'COMPLETED', 'Разобрали for и while'),
    ('Мария Соколова', 'Present Perfect', TIMESTAMP '2026-12-17 18:00:00', 90, 'COMPLETED', 'Нужно повторить неправильные глаголы'),
    ('Иван Петров', 'Массивы', TIMESTAMP '2026-12-22 16:00:00', 60, 'PLANNED', ''),
    ('Алексей Смирнов', 'Квадратные уравнения', TIMESTAMP '2026-12-23 15:00:00', 60, 'PLANNED', ''),
    ('Мария Соколова', 'Present Perfect', TIMESTAMP '2026-12-24 18:00:00', 90, 'CANCELLED', 'Ученица заболела')
) AS v(student_name, topic_title, dt, dur, st, note)
JOIN student s ON s.full_name = v.student_name
JOIN topic t ON t.title = v.topic_title
WHERE NOT EXISTS (SELECT 1 FROM lesson);

INSERT INTO homework (lesson_id, description, deadline, status, grade)
SELECT l.id, v.descr, v.dl, v.st, v.gr
FROM (VALUES
    (TIMESTAMP '2026-12-14 16:00:00', 'Решить 5 задач на циклы', DATE '2026-12-18', 'DONE', '5'),
    (TIMESTAMP '2026-12-17 18:00:00', 'Выучить 20 неправильных глаголов', DATE '2026-12-20', 'ASSIGNED', ''),
    (TIMESTAMP '2026-12-22 16:00:00', 'Прочитать конспект по массивам', DATE '2027-01-10', 'ASSIGNED', '')
) AS v(lesson_dt, descr, dl, st, gr)
JOIN lesson l ON l.date_time = v.lesson_dt
WHERE NOT EXISTS (SELECT 1 FROM homework);

INSERT INTO payment (lesson_id, amount, payment_date, method)
SELECT l.id, v.amount, v.pd, v.method
FROM (VALUES
    (TIMESTAMP '2026-12-14 16:00:00', 1500.00, DATE '2026-12-14', 'CASH'),
    (TIMESTAMP '2026-12-17 18:00:00', 2200.00, DATE '2026-12-17', 'TRANSFER')
) AS v(lesson_dt, amount, pd, method)
JOIN lesson l ON l.date_time = v.lesson_dt
WHERE NOT EXISTS (SELECT 1 FROM payment);
