INSERT INTO users (original_id, first_name, last_name, birthday, program, email, role, is_active, is_suspended, is_blocked, created_at)
VALUES ('mock-alex',  'Alexander', 'Orodoc',   '2003-05-10', 'Applied Informatics', 'alexander.orodoc@student.kdg.be', 'USER', true, false, false, '2025-03-18 10:00:00'),
       ('mock-maxim', 'Maxim',     'Cepoi',    '2005-05-10', 'Applied Informatics', 'maxim.cepoi@student.kdg.be',      'USER',true, false, false, '2025-03-18 10:00:00'),
       ('mock-emma',  'Emma',      'Peeters',  '2002-08-22', 'Business IT',         'emma.peeters@student.kdg.be',     'USER', true, false, false, '2025-06-01 10:00:00'),
       ('mock-lucas', 'Lucas',     'Willems',  '2003-01-05', 'Applied Informatics', 'lucas.willems@student.kdg.be',    'USER', true, false, false, '2025-07-10 10:00:00'),
       ('mock-sofie', 'Sofie',     'Janssens', '2002-11-11', 'Multimedia',          'sofie.janssens@student.kdg.be',   'USER', true, false, false, '2025-08-20 10:00:00');

INSERT INTO events (event_type, hosted_by, description, address, latitude, longitude, verified, start_time, end_time, finished)
VALUES ('LECTURE', 'KdG', 'Software Architecture Guest Lecture', 'Nationalestraat 5, Antwerp', 51.2194, 4.4025, true, '2026-05-10 18:00:00', '2026-05-10 20:00:00', true),
       ('COUNCIL', 'Student Council', 'Student Council Monthly Meeting', 'Nationalestraat 5, Antwerp', 51.2194, 4.4025, true, '2026-05-11 10:00:00', '2026-05-11 12:00:00', true),
       ('PARTY', 'Social Committee', 'Weekend Party Night', 'Groenplaats 20, Antwerp', 51.2208, 4.4006, true, '2026-05-15 20:00:00', '2026-05-15 23:00:00', false),
       ('OTHER', 'Emma Peeters', 'Boardgame Night', 'Parkstraat 10, Antwerp', 51.2133, 4.4146, false, '2026-05-20 19:00:00', '2026-05-20 21:00:00', false),
       ('OTHER', 'Lucas Willems', 'After Exam Drinks', 'Ossenmarkt 12, Antwerp', 51.2211, 4.4103, false, '2026-05-21 18:00:00', '2026-05-21 22:00:00', false);

UPDATE users SET role='ADMIN' WHERE email='maxim.cepoi@student.kdg.be';
UPDATE users SET role='SUPERADMIN' WHERE email='alexander.orodoc@student.kdg.be';

INSERT INTO reports (description, status, reported_by, reported_user)
VALUES ('Inappropriate language in chat', 'PENDING', 1, 2),
       ('Spam messages', 'PENDING', 2, 3),
       ('Offensive comments towards other users', 'REVIEWED', 3, 1),
       ('Disruptive behavior in group', 'REVIEWED', 4, 2),
       ('Harassment of fellow traveler', 'RESOLVED', 1, 4),
       ('Abuse of group moderation features', 'REJECTED', 2, 1);

-- Two finished travel groups going to the same event (Lecture, event_id=1).
-- Maxim (user_id=2) is a member of both with confirmed=null,
-- so he sees two conflicting confirmation prompts on /notifications.

-- Group 1: CAR — Alex (user_id=1) is host
WITH tg1 AS (
    INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, departure_time, dest_event_id, finished, created_at)
    VALUES ('CAR', 0.21, 8.5, 'PETROL_DIESEL', '17:45', 1, true, '2026-05-10 17:00:00')
    RETURNING travel_group_id
),
host1 AS (
    INSERT INTO travel_group_members (user_id, travel_group_id, confirmed)
    SELECT 1, travel_group_id, true FROM tg1
    RETURNING travel_group_member_id, travel_group_id
),
member1 AS (
    INSERT INTO travel_group_members (user_id, travel_group_id, confirmed)
    SELECT 2, travel_group_id, null FROM tg1
    RETURNING travel_group_member_id
)
UPDATE travel_groups SET host_id = host1.travel_group_member_id
FROM host1 WHERE travel_groups.travel_group_id = host1.travel_group_id;

-- Group 2: TRAM — Emma (user_id=3) is host — conflicts with Group 1 (same dest_event_id)
WITH tg2 AS (
    INSERT INTO travel_groups (transport_type, co2_usage, distance_km, occupancy_level, departure_time, dest_event_id, finished, created_at)
    VALUES ('TRAM', 0.048, 8.5, 'AVERAGE', '17:50', 1, true, '2026-05-10 17:00:00')
    RETURNING travel_group_id
),
host2 AS (
    INSERT INTO travel_group_members (user_id, travel_group_id, confirmed)
    SELECT 3, travel_group_id, true FROM tg2
    RETURNING travel_group_member_id, travel_group_id
),
member2 AS (
    INSERT INTO travel_group_members (user_id, travel_group_id, confirmed)
    SELECT 2, travel_group_id, null FROM tg2
    RETURNING travel_group_member_id
)
UPDATE travel_groups SET host_id = host2.travel_group_member_id
FROM host2 WHERE travel_groups.travel_group_id = host2.travel_group_id;

-- Notifications for maxim (user_id=2) — one of every type
INSERT INTO notifications (user_id, message, read, created_at)
VALUES
    (2, 'Your event "After Exam Drinks" has been approved!',                                           false, '2026-05-21 10:00:00'),
    (2, 'Your event "Boardgame Night" was not approved.',                                              false, '2026-05-20 14:00:00'),
    (2, 'Your report has been reviewed by a moderator.',                                               false, '2026-05-19 09:00:00'),
    (2, 'Your report has been resolved. Thank you for helping keep the community safe.',               false, '2026-05-18 16:00:00'),
    (2, 'Your report was reviewed but no action was taken.',                                           false, '2026-05-17 11:00:00'),
    (2, 'Your bug report "Map not loading in dark mode" has been resolved. Thanks for the feedback!',  false, '2026-05-16 08:00:00');

-- Travel group confirmation mock data is inserted by DevDataLoader on startup (dev profile only).
-- Raw SQL cannot be used here because startEvent/destEvent FK column names are Hibernate-generated.
