ALTER TABLE events ADD COLUMN IF NOT EXISTS finished boolean DEFAULT false NOT NULL;
ALTER TABLE travel_groups ADD COLUMN IF NOT EXISTS finished boolean DEFAULT false NOT NULL;

INSERT INTO users (original_id, first_name, last_name, birthday, program, email, role, is_active, is_suspended, is_blocked, created_at)
VALUES ('mock-alex',  'Alexander', 'Orodoc',   '2003-05-10', 'Applied Informatics', 'alexander.orodoc@student.kdg.be', 'USER', true, false, false, '2025-03-18 10:00:00'),
       ('mock-maxim', 'Maxim',     'Cepoi',    '2005-05-10', 'Applied Informatics', 'maxim.cepoi@student.kdg.be',      'ADMIN',true, false, false, '2025-03-18 10:00:00'),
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

-- select * from group_chats;
-- select * from group_chat_members;
-- select * from messages;
-- insert into messages(sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at)
-- values (1, 1, 'as', 'TEXT', false, current_timestamp);
