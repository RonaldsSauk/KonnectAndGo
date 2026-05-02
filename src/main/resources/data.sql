INSERT INTO events (event_id, event_type, hosted_by, description, address, verified)
VALUES (1, 'LECTURE', 'KdG', 'Software Architecture Guest Lecture', 'Nationalestraat 5, Antwerp', true),
       (2, 'COUNCIL', 'Student Council', 'Student Council Monthly Meeting', 'Nationalestraat 5, Antwerp', true),
       (3, 'OTHER', 'Emma Peeters', 'Boardgame Night', 'Parkstraat 10, Antwerp', false),
       (4, 'OTHER', 'Lucas Willems', 'After Exam Drinks', 'Ossenmarkt 12, Antwerp', false)
    ON CONFLICT (event_id) DO NOTHING;

INSERT INTO users (user_id, original_id, first_name, last_name, birthday, program, email, role, created_at)
VALUES (1, 'mock-alex',  'Alexander', 'Orodoc',   '2003-05-10', 'Applied Informatics', 'alexander.orodoc@student.kdg.be', 'USER', '2025-03-18 10:00:00'),
       (2, 'mock-emma',  'Emma',      'Peeters',  '2002-08-22', 'Business IT',         'emma.peeters@student.kdg.be',     'USER', '2025-06-01 10:00:00'),
       (3, 'mock-lucas', 'Lucas',     'Willems',  '2003-01-05', 'Applied Informatics', 'lucas.willems@student.kdg.be',    'USER', '2025-07-10 10:00:00'),
       (4, 'mock-sofie', 'Sofie',     'Janssens', '2002-11-11', 'Multimedia',          'sofie.janssens@student.kdg.be',   'USER', '2025-08-20 10:00:00')
    ON CONFLICT (user_id) DO NOTHING;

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

INSERT INTO travel_group_members (travel_group_member_id, travel_group_travel_group_id, user_id, latitude, longitude)
VALUES (1,  1,  1, 51.2100, 4.4000),
       (2,  2,  1, 51.0282, 4.4803),
       (3,  2,  2, 51.0283, 4.4805),
       (4,  3,  1, 51.2172, 4.4210),
       (5,  3,  3, 51.2175, 4.4215),
       (6,  3,  4, 51.2180, 4.4218),
       (7,  4,  1, 51.2060, 4.3950),
       (8,  5,  1, 51.1320, 4.4440),
       (9,  5,  2, 51.1325, 4.4435),
       (10, 5,  3, 51.1322, 4.4438),
       (11, 6,  1, 51.1760, 4.3430),
       (12, 6,  4, 51.1762, 4.3432),
       (13, 7,  1, 51.1650, 4.3950),
       (14, 8,  1, 51.0282, 4.4803),
       (15, 8,  2, 51.0283, 4.4805),
       (16, 9,  1, 51.2172, 4.4210),
       (17, 9,  3, 51.2175, 4.4215),
       (18, 10, 1, 51.2100, 4.4000),
       (19, 10, 4, 51.2105, 4.4002),
       (20, 11, 2, 51.1310, 4.5700),
       (21, 11, 1, 51.1315, 4.5703),
       (22, 12, 3, 51.3140, 4.4360),
       (23, 12, 1, 51.3145, 4.4362),
       (24, 12, 4, 51.3148, 4.4365),
       (25, 13, 4, 51.2230, 4.4560),
       (26, 13, 1, 51.2232, 4.4562),
       (27, 13, 2, 51.2235, 4.4565),
       (28, 14, 2, 51.2210, 4.3300),
       (29, 14, 1, 51.2212, 4.3302),
       (30, 14, 3, 51.2215, 4.3305)
    ON CONFLICT (travel_group_member_id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('users', 'user_id'), coalesce(max(user_id), 0) + 1, false) FROM users;
SELECT setval(pg_get_serial_sequence('events', 'event_id'), coalesce(max(event_id), 0) + 1, false) FROM events;
SELECT setval(pg_get_serial_sequence('travel_groups', 'travel_group_id'), coalesce(max(travel_group_id), 0) + 1, false) FROM travel_groups;
SELECT setval(pg_get_serial_sequence('travel_group_members', 'travel_group_member_id'), coalesce(max(travel_group_member_id), 0) + 1, false) FROM travel_group_members;