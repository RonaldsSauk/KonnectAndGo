INSERT INTO users (original_id, first_name, last_name, birthday, program, email, role, is_active, is_suspended, is_blocked, created_at)
VALUES ('mock-alex',  'Alexander', 'Orodoc',   '2003-05-10', 'Applied Informatics', 'alexander.orodoc@student.kdg.be', 'USER', true, false, false, '2025-03-18 10:00:00'),
       ('mock-emma',  'Emma',      'Peeters',  '2002-08-22', 'Business IT',         'emma.peeters@student.kdg.be',     'USER', true, false, false, '2025-06-01 10:00:00'),
       ('mock-lucas', 'Lucas',     'Willems',  '2003-01-05', 'Applied Informatics', 'lucas.willems@student.kdg.be',    'USER', true, false, false, '2025-07-10 10:00:00'),
       ('mock-sofie', 'Sofie',     'Janssens', '2002-11-11', 'Multimedia',          'sofie.janssens@student.kdg.be',   'USER', true, false, false, '2025-08-20 10:00:00');

INSERT INTO events (event_type, hosted_by, description, address, latitude, longitude, verified)
VALUES ('LECTURE', 'KdG', 'Software Architecture Guest Lecture', 'Nationalestraat 5, Antwerp', 51.2194, 4.4025, true),
       ('COUNCIL', 'Student Council', 'Student Council Monthly Meeting', 'Nationalestraat 5, Antwerp', 51.2194, 4.4025, true),
       ('OTHER', 'Emma Peeters', 'Boardgame Night', 'Parkstraat 10, Antwerp', 51.2133, 4.4146, false),
       ('OTHER', 'Lucas Willems', 'After Exam Drinks', 'Ossenmarkt 12, Antwerp', 51.2211, 4.4103, false);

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

INSERT INTO reports (description, status, reported_by, reported_user)
VALUES ('Inappropriate language in chat', 'PENDING', 1, 2),
       ('Spam messages', 'PENDING', 2, 3),
       ('Offensive comments towards other users', 'REVIEWED', 3, 1),
       ('Disruptive behavior in group', 'REVIEWED', 4, 2),
       ('Harassment of fellow traveler', 'RESOLVED', 1, 4),
       ('Abuse of group moderation features', 'REJECTED', 2, 1);

