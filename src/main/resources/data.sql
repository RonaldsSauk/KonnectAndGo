INSERT INTO events (event_id, event_type, hosted_by, description, address, verified)
VALUES (1, 'LECTURE', 'KdG', 'Software Architecture Guest Lecture', 'Nationalestraat 5, Antwerp', true),
       (2, 'COUNCIL', 'Student Council', 'Student Council Monthly Meeting', 'Nationalestraat 5, Antwerp', true),
       (3, 'OTHER', 'Emma Peeters', 'Boardgame Night', 'Parkstraat 10, Antwerp', false),
       (4, 'OTHER', 'Lucas Willems', 'After Exam Drinks', 'Ossenmarkt 12, Antwerp', false)
    ON CONFLICT (event_id) DO NOTHING;
SELECT setval('events_event_id_seq', (SELECT MAX(event_id) FROM events));

INSERT INTO users (original_id, first_name, last_name, birthday, program, email, role, is_active, is_suspended, is_blocked, created_at)
VALUES ('mock-alex',  'Alexander', 'Orodoc',   '2003-05-10', 'Applied Informatics', 'alexander.orodoc@student.kdg.be', 'USER', true, false, false, '2025-03-18 10:00:00'),
       ('mock-emma',  'Emma',      'Peeters',  '2002-08-22', 'Business IT',         'emma.peeters@student.kdg.be',     'USER', true, false, false, '2025-06-01 10:00:00'),
       ('mock-lucas', 'Lucas',     'Willems',  '2003-01-05', 'Applied Informatics', 'lucas.willems@student.kdg.be',    'USER', true, false, false, '2025-07-10 10:00:00'),
       ('mock-sofie', 'Sofie',     'Janssens', '2002-11-11', 'Multimedia',          'sofie.janssens@student.kdg.be',   'USER', true, false, false, '2025-08-20 10:00:00');

INSERT INTO travel_groups (travel_group_id, event_event_id, host_id, transport_type, co2_usage, start_address, end_address, created_at)
VALUES (1,  1, 1, 'BICYCLE', 0.00, 'Berchem',               'Nationalestraat 5, Antwerp', '2025-11-12 08:30:00'),
       (2,  1, 1, 'TRAIN',   0.05, 'Mechelen Station',      'Nationalestraat 5, Antwerp', '2025-12-05 08:15:00'),
       (3,  2, 1, 'TRAM',    0.06, 'Antwerp Central',       'Nationalestraat 5, Antwerp', '2025-12-18 09:00:00'),
       (4,  3, 1, 'WALK',    0.00, 'Antwerp South',         'Parkstraat 10, Antwerp',     '2026-01-14 18:45:00'),
       (5,  4, 1, 'CAR',     0.25, 'Kontich',               'Ossenmarkt 12, Antwerp',     '2026-01-28 19:30:00'),
       (6,  2, 1, 'BUS',     0.06, 'Hoboken',               'Nationalestraat 5, Antwerp', '2026-02-10 08:50:00'),
       (7,  1, 1, 'BICYCLE', 0.00, 'Wilrijk',               'Nationalestraat 5, Antwerp', '2026-02-22 09:10:00'),
       (8,  3, 1, 'TRAIN',   0.05, 'Mechelen Station',      'Parkstraat 10, Antwerp',     '2026-03-08 17:40:00'),
       (9,  4, 1, 'TRAM',    0.06, 'Antwerp Central',       'Ossenmarkt 12, Antwerp',     '2026-03-25 20:00:00'),
       (10, 1, 1, 'BICYCLE', 0.00, 'Berchem',               'Nationalestraat 5, Antwerp', '2026-04-05 08:30:00'),
       (11, 1, 2, 'TRAIN',   0.05, 'Lier',                  'Nationalestraat 5, Antwerp', '2025-11-25 08:20:00'),
       (12, 3, 3, 'CAR',     0.25, 'Kapellen',              'Parkstraat 10, Antwerp',     '2026-01-08 19:00:00'),
       (13, 2, 4, 'BUS',     0.06, 'Deurne',                'Nationalestraat 5, Antwerp', '2026-03-12 09:15:00'),
       (14, 1, 2, 'BICYCLE', 0.00, 'Zwijndrecht',           'Nationalestraat 5, Antwerp', '2026-04-15 08:40:00')
    ON CONFLICT (travel_group_id) DO NOTHING;
SELECT setval('travel_groups_travel_group_id_seq', (SELECT MAX(travel_group_id) FROM travel_groups));

INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, created_at)
VALUES (2, 1, 4, 'DRIVER',    '2026-01-15 10:00:00'),
       (3, 1, 5, 'DRIVER',    '2026-02-20 11:00:00'),
       (4, 1, 4, 'DRIVER',    '2026-03-10 09:30:00'),
       (2, 1, 5, 'TRAVELLER', '2026-01-16 14:00:00'),
       (3, 1, 4, 'TRAVELLER', '2026-02-21 15:30:00'),
       (4, 1, 5, 'TRAVELLER', '2026-03-11 08:45:00');

INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, latitude, longitude)
VALUES (1,  1, 51.2100, 4.4000),
       (2,  1, 51.0282, 4.4803), (2, 2, 51.0283, 4.4805),
       (3,  1, 51.2172, 4.4210), (3, 3, 51.2175, 4.4215), (3, 4, 51.2180, 4.4218),
       (4,  1, 51.2060, 4.3950),
       (5,  1, 51.1320, 4.4440), (5, 2, 51.1325, 4.4435), (5, 3, 51.1322, 4.4438),
       (6,  1, 51.1760, 4.3430), (6, 4, 51.1762, 4.3432),
       (7,  1, 51.1650, 4.3950),
       (8,  1, 51.0282, 4.4803), (8, 2, 51.0283, 4.4805),
       (9,  1, 51.2172, 4.4210), (9, 3, 51.2175, 4.4215),
       (10, 1, 51.2100, 4.4000), (10, 4, 51.2105, 4.4002),
       (11, 2, 51.1310, 4.5700), (11, 1, 51.1315, 4.5703),
       (12, 3, 51.3140, 4.4360), (12, 1, 51.3145, 4.4362), (12, 4, 51.3148, 4.4365),
       (13, 4, 51.2230, 4.4560), (13, 1, 51.2232, 4.4562), (13, 2, 51.2235, 4.4565),
       (14, 2, 51.2210, 4.3300), (14, 1, 51.2212, 4.3302), (14, 3, 51.2215, 4.3305);

UPDATE users SET role='ADMIN' WHERE email='maxim.cepoi@student.kdg.be';
UPDATE users SET role='ADMIN' WHERE email='alexander.orodoc@student.kdg.be';

INSERT INTO reports (description, status, reported_by, reported_user)
VALUES ('Inappropriate language in chat', 'PENDING', 1, 2),
       ('Spam messages', 'PENDING', 2, 3),
       ('Offensive comments towards other users', 'REVIEWED', 3, 1),
       ('Disruptive behavior in group', 'REVIEWED', 4, 2),
       ('Harassment of fellow traveler', 'RESOLVED', 1, 4),
       ('Abuse of group moderation features', 'REJECTED', 2, 1);

