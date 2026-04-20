
INSERT INTO events (event_type, hosted_by, description, address, latitude, longitude, verified)
VALUES ('LECTURE', 'KdG', 'Software Architecture Guest Lecture', 'Nationalestraat 5, Antwerp', 51.2194, 4.4025, true),
       ('COUNCIL', 'Student Council', 'Student Council Monthly Meeting', 'Nationalestraat 5, Antwerp', 51.2194, 4.4025, true),
       ('OTHER', 'Emma Peeters', 'Boardgame Night', 'Parkstraat 10, Antwerp', 51.2133, 4.4146, false),
       ('OTHER', 'Lucas Willems', 'After Exam Drinks', 'Ossenmarkt 12, Antwerp', 51.2211, 4.4103, false);

-- INSERT INTO group_chats (group_title)
-- VALUES ('Train to Lecture'),
--        ('Bike Squad'),
--        ('Tram Riders'),
--        ('Walking Group'),
--        ('Carpool Crew'),
--        ('Dev Test Chat');
--
-- INSERT INTO travel_groups (event_event_id, transport_type, co2_usage, start_address, end_address,
--                            group_chat_group_chat_id)
-- VALUES (1, 'TRAIN', 2.1, 'Mechelen Station', 'Nationalestraat 5, Antwerp', 1),
--        (1, 'BICYCLE', 0.0, 'Berchem', 'Nationalestraat 5, Antwerp', 2),
--        (2, 'TRAM', 1.5, 'Antwerp Central Station', 'Nationalestraat 5, Antwerp', 3),
--        (3, 'WALK', 0.0, 'Antwerp South', 'Parkstraat 10, Antwerp', 4),
--        (4, 'CAR', 6.0, 'Kontich', 'Ossenmarkt 12, Antwerp', 5);
--
-- INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, latitude, longitude)
-- VALUES (1, 1, 51.0282, 4.4803),
--        (1, 2, 51.0283, 4.4805),
--        (2, 3, 51.2100, 4.4000),
--        (2, 4, 51.2111, 4.4012),
--        (3, 5, 51.2172, 4.4210),
--        (3, 6, 51.2180, 4.4202),
--        (4, 1, 51.2060, 4.3950),
--        (4, 8, 51.2055, 4.3960),
--        (5, 7, 51.1320, 4.4440),
--        (5, 5, 51.1325, 4.4435);
--
-- INSERT INTO group_chat_members (user_id, group_chat_id, is_admin, joined_at)
-- VALUES (1, 6, true,  '2026-03-16 00:00:00'),
--        (2, 6, false, '2026-03-16 00:00:00'),
--        (1, 1, false, '2025-03-01 10:00:00'),
--        (2, 1, false, '2025-03-01 10:00:00'),
--        (3, 2, false, '2025-03-02 09:00:00'),
--        (4, 2, false, '2025-03-02 09:00:00'),
--        (5, 3, false, '2025-03-03 08:50:00'),
--        (6, 3, false, '2025-03-03 08:50:00'),
--        (1, 4, false, '2025-03-04 18:00:00'),
--        (8, 4, false, '2025-03-04 18:00:00'),
--        (7, 5, false, '2025-03-05 19:00:00'),
--        (5, 5, false, '2025-03-05 19:00:00');
--
-- INSERT INTO messages (content, sent_at, sender_id, group_chat_group_chat_id, deleted)
-- VALUES ('Hey, what time does the train leave?', '2025-03-01 10:05:00', 1, 1, false),
--        ('10:30 from platform 3!', '2025-03-01 10:06:00', 2, 1, false),
--        ('Anyone bringing snacks for the ride?', '2025-03-01 10:07:00', 1, 1, false),
--        ('Let''s meet near the bike parking.', '2025-03-02 09:05:00', 3, 2, false),
--        ('Good idea, I''ll be there in 10 minutes.', '2025-03-02 09:06:00', 4, 2, false),
--        ('Tram 7 should be fastest.', '2025-03-03 08:56:00', 5, 3, false),
--        ('Perfect, I''ll take that one too.', '2025-03-03 08:57:00', 6, 3, false),
--        ('I''m already near Parkstraat.', '2025-03-04 18:10:00', 1, 4, false),
--        ('Same here, see you in 5 minutes.', '2025-03-04 18:11:00', 8, 4, false),
--        ('Leaving Kontich now!', '2025-03-05 19:10:00', 7, 5, false),
--        ('I''ll be waiting at the parking lot.', '2025-03-05 19:11:00', 5, 5, false);
--
-- INSERT INTO reports (reported_by, reported_user, description, status, message_message_id)
-- VALUES (1, 2, 'User used inappropriate language', 'PENDING', 2),
--        (3, 4, 'Spam message in chat', 'REVIEWED', 5),
--        (8, 1, 'Off-topic discussion', 'RESOLVED', 8);


