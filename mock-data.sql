
INSERT INTO users (original_id, first_name, last_name, birthday, program, email, role, is_active, is_suspended, is_blocked, created_at)
VALUES
  ('mock-nina',    'Nina',    'Bouchez',    '2002-03-14', 'Applied Informatics', 'nina.bouchez@student.kdg.be',    'MODERATOR', true,  false, false, '2026-01-05 09:00:00+00'),
  ('mock-thomas',  'Thomas',  'Declercq',   '2003-07-22', 'Applied Informatics', 'thomas.declercq@student.kdg.be', 'USER',      true,  false, false, '2026-01-08 10:00:00+00'),
  ('mock-julie',   'Julie',   'Martens',    '2002-11-30', 'Business IT',         'julie.martens@student.kdg.be',   'USER',      true,  false, false, '2026-01-10 11:00:00+00'),
  ('mock-robbe',   'Robbe',   'Claes',      '2003-04-18', 'Applied Informatics', 'robbe.claes@student.kdg.be',     'USER',      true,  false, false, '2026-01-12 09:30:00+00'),
  ('mock-amber',   'Amber',   'De Wolf',    '2002-09-05', 'Multimedia',          'amber.dewolf@student.kdg.be',    'USER',      true,  false, false, '2026-01-15 14:00:00+00'),
  ('mock-finn',    'Finn',    'Hermans',    '2003-12-01', 'Applied Informatics', 'finn.hermans@student.kdg.be',    'USER',      true,  false, false, '2026-02-01 09:00:00+00'),
  ('mock-lena',    'Lena',    'Vos',        '2002-06-17', 'Business IT',         'lena.vos@student.kdg.be',        'USER',      true,  false, false, '2026-02-10 10:00:00+00'),
  ('mock-dries',   'Dries',   'Baerts',     '2003-02-28', 'Applied Informatics', 'dries.baerts@student.kdg.be',    'USER',      true,  false, false, '2026-02-15 08:30:00+00'),
  ('mock-hannah',  'Hannah',  'Pieters',    '2002-08-09', 'Multimedia',          'hannah.pieters@student.kdg.be',  'USER',      false, true,  false, '2026-03-01 11:00:00+00'),
  ('mock-kobe',    'Kobe',    'Vanderberg', '2003-05-25', 'Applied Informatics', 'kobe.vanderberg@student.kdg.be', 'ADMIN',     true,  false, false, '2026-03-05 09:00:00+00');

INSERT INTO events (event_type, hosted_by, description, address, latitude, longitude, verified, start_time, end_time, finished)
VALUES
  ('LECTURE', 'KdG AI Department',      'Spring Seminar: AI in Healthcare',       'Nationalestraat 5, Antwerp',               51.2194, 4.4025,  true,  '2026-06-10 14:00:00', '2026-06-10 16:00:00', false),
  ('LECTURE', 'KdG IT Faculty',         'Blockchain & Distributed Systems Talk',  'Nationalestraat 5, Antwerp',               51.2194, 4.4025,  true,  '2026-06-15 10:00:00', '2026-06-15 12:00:00', false),
  ('LECTURE', 'AWS Belgium',            'Cloud Architecture Masterclass',         'Lange Gasthuisstraat 21, Antwerp',         51.2150, 4.4020,  true,  '2026-06-20 13:00:00', '2026-06-20 15:00:00', false),
  ('LECTURE', 'KdG UX Lab',             'UX Research Methods Workshop',           'Groenplaats 20, Antwerp',                  51.2208, 4.4006,  true,  '2026-06-25 09:00:00', '2026-06-25 11:00:00', false),
  ('LECTURE', 'KdG DevOps Team',        'DevOps & CI/CD Pipeline Workshop',       'Jezusstraat 28, Antwerp',                  51.2183, 4.3962,  true,  '2026-07-02 14:00:00', '2026-07-02 17:00:00', false),
  ('COUNCIL', 'Student Council',        'Student Council Q1 Planning',            'Grote Markt 1, Antwerp',                   51.2211, 4.3997,  true,  '2026-07-05 10:00:00', '2026-07-05 12:00:00', false),
  ('COUNCIL', 'Student Council',        'Budget Planning Session',                'Meir 50, Antwerp',                         51.2172, 4.4083,  true,  '2026-07-10 11:00:00', '2026-07-10 13:00:00', false),
  ('COUNCIL', 'Student Council',        'End of Year Review Meeting',             'Stadspark, Antwerp',                       51.2131, 4.4178,  true,  '2026-07-15 10:00:00', '2026-07-15 12:00:00', false),
  ('PARTY',   'Social Committee',       'Winter Warmup Party',                    'Groenplaats 20, Antwerp',                  51.2208, 4.4006,  true,  '2026-07-19 20:00:00', '2026-07-20 00:00:00', false),
  ('PARTY',   'Social Committee',       'Valentine Social Night',                 'Vlaamse Kaai 81, Antwerp',                 51.2100, 4.3925,  true,  '2026-07-25 19:00:00', '2026-07-25 22:00:00', false),
  ('PARTY',   'Social Committee',       'Spring Bash',                            'Petrol Club, Desguinlei 25, Antwerp',      51.2097, 4.4172,  true,  '2026-08-01 21:00:00', '2026-08-02 01:00:00', false),
  ('PARTY',   'Social Committee',       'Easter Celebration Drinks',              'Wapper 17, Antwerp',                       51.2196, 4.4051,  false, '2026-08-08 18:00:00', '2026-08-08 22:00:00', false),
  ('OTHER',   'KdG Sports Office',      'KdG Sports Day',                         'Sportpaleis, Schijnpoortweg 119, Antwerp', 51.2279, 4.3877,  true,  '2026-08-15 09:00:00', '2026-08-15 17:00:00', false),
  ('OTHER',   'Study Group Initiative', 'Algorithm Study Group Session',          'Jan Van Rijswijcklaan 155, Antwerp',       51.2037, 4.4124,  false, '2026-08-20 14:00:00', '2026-08-20 16:00:00', false),
  ('OTHER',   'Photography Club',       'City Photography Walk',                  'Grote Markt 1, Antwerp',                   51.2211, 4.3997,  false, '2026-08-25 10:00:00', '2026-08-25 13:00:00', false);

INSERT INTO bug_reports (category, title, description, user_email, created_at, resolved)
VALUES
  ('UI_UX',              'Map markers overlap at high zoom',              'When multiple events are close together, their pins overlap and are unclickable.', 'emma.peeters@student.kdg.be',    '2026-01-22 09:15:00', false),
  ('FEATURE_NOT_WORKING','Cannot join a travel group after request sent', 'After sending a join request, clicking "Join" again gives a 500 error.',          'lucas.willems@student.kdg.be',   '2026-02-03 14:30:00', true),
  ('CRASH',              'App crashes on chat open with long history',    'Opening a chat with 100+ messages causes the page to freeze in Firefox.',          'sofie.janssens@student.kdg.be',  '2026-02-10 11:00:00', false),
  ('PERFORMANCE',        'Home page loads very slowly',                   'The home page takes over 8 seconds to load when there are many events.',           'nina.bouchez@student.kdg.be',    '2026-02-18 08:45:00', true),
  ('LOCATION_MAPPING',   'Bicycle route goes through highway',            'The bicycle routing sometimes directs users onto the E19 highway.',               'thomas.declercq@student.kdg.be', '2026-03-05 16:20:00', false),
  ('DATA_SYNC',          'CO2 savings chart shows 0 for past trips',     'The 6-month chart is blank even though I completed several trips last month.',      'robbe.claes@student.kdg.be',     '2026-03-12 10:10:00', true),
  ('AUTHENTICATION',     'Cannot log in after session timeout',           'After the session expires, the login redirect fails with a 403 error.',            'amber.dewolf@student.kdg.be',    '2026-03-20 13:55:00', false),
  ('UI_UX',              'Dark mode text is invisible on profile page',   'In dark mode, the profile description text blends into the background.',           'finn.hermans@student.kdg.be',    '2026-04-02 09:30:00', true),
  ('FEATURE_NOT_WORKING','Chat notifications not appearing',              'I never receive browser notifications for new messages even with permission.',      'lena.vos@student.kdg.be',        '2026-04-08 15:00:00', false),
  ('OTHER',              'Event end time shown in wrong timezone',        'Event end times display in UTC instead of the local Belgium timezone.',            'dries.baerts@student.kdg.be',    '2026-04-15 11:30:00', false),
  ('CRASH',              'Group creation form submits twice on slow wifi', 'On slow connections, clicking Create Group twice creates two identical groups.',   'kobe.vanderberg@student.kdg.be', '2026-05-02 14:00:00', true),
  ('LOCATION_MAPPING',   'Starting location pin stuck at city center',    'The map always shows the starting pin at the city center, ignoring my location.', 'emma.peeters@student.kdg.be',    '2026-05-20 10:45:00', false);

DO $$
DECLARE
  u_alexander bigint; u_maxim bigint; u_emma bigint; u_lucas bigint; u_sofie bigint;
  u_nina bigint; u_thomas bigint; u_julie bigint; u_robbe bigint; u_amber bigint;
  u_finn bigint; u_lena bigint; u_dries bigint; u_hannah bigint; u_kobe bigint;

  e_ai_seminar bigint; e_blockchain bigint; e_cloud bigint; e_ux bigint; e_devops bigint;
  e_council_q1 bigint; e_budget bigint; e_council_eoy bigint;
  e_winter_party bigint; e_valentine bigint; e_spring_bash bigint; e_easter bigint;
  e_sports_day bigint; e_algo_study bigint; e_photo_walk bigint;

  v_gc_id  bigint;
  v_tg_id  bigint;
  v_mem_id bigint;

BEGIN
  SELECT user_id INTO u_alexander FROM users WHERE email = 'alexander.orodoc@student.kdg.be';
  SELECT user_id INTO u_maxim     FROM users WHERE email = 'maxim.cepoi@student.kdg.be';
  SELECT user_id INTO u_emma      FROM users WHERE email = 'emma.peeters@student.kdg.be';
  SELECT user_id INTO u_lucas     FROM users WHERE email = 'lucas.willems@student.kdg.be';
  SELECT user_id INTO u_sofie     FROM users WHERE email = 'sofie.janssens@student.kdg.be';
  SELECT user_id INTO u_nina      FROM users WHERE email = 'nina.bouchez@student.kdg.be';
  SELECT user_id INTO u_thomas    FROM users WHERE email = 'thomas.declercq@student.kdg.be';
  SELECT user_id INTO u_julie     FROM users WHERE email = 'julie.martens@student.kdg.be';
  SELECT user_id INTO u_robbe     FROM users WHERE email = 'robbe.claes@student.kdg.be';
  SELECT user_id INTO u_amber     FROM users WHERE email = 'amber.dewolf@student.kdg.be';
  SELECT user_id INTO u_finn      FROM users WHERE email = 'finn.hermans@student.kdg.be';
  SELECT user_id INTO u_lena      FROM users WHERE email = 'lena.vos@student.kdg.be';
  SELECT user_id INTO u_dries     FROM users WHERE email = 'dries.baerts@student.kdg.be';
  SELECT user_id INTO u_hannah    FROM users WHERE email = 'hannah.pieters@student.kdg.be';
  SELECT user_id INTO u_kobe      FROM users WHERE email = 'kobe.vanderberg@student.kdg.be';

  SELECT event_id INTO e_ai_seminar   FROM events WHERE description = 'Spring Seminar: AI in Healthcare';
  SELECT event_id INTO e_blockchain   FROM events WHERE description = 'Blockchain & Distributed Systems Talk';
  SELECT event_id INTO e_cloud        FROM events WHERE description = 'Cloud Architecture Masterclass';
  SELECT event_id INTO e_ux           FROM events WHERE description = 'UX Research Methods Workshop';
  SELECT event_id INTO e_devops       FROM events WHERE description = 'DevOps & CI/CD Pipeline Workshop';
  SELECT event_id INTO e_council_q1   FROM events WHERE description = 'Student Council Q1 Planning';
  SELECT event_id INTO e_budget       FROM events WHERE description = 'Budget Planning Session';
  SELECT event_id INTO e_council_eoy  FROM events WHERE description = 'End of Year Review Meeting';
  SELECT event_id INTO e_winter_party FROM events WHERE description = 'Winter Warmup Party';
  SELECT event_id INTO e_valentine    FROM events WHERE description = 'Valentine Social Night';
  SELECT event_id INTO e_spring_bash  FROM events WHERE description = 'Spring Bash';
  SELECT event_id INTO e_easter       FROM events WHERE description = 'Easter Celebration Drinks';
  SELECT event_id INTO e_sports_day   FROM events WHERE description = 'KdG Sports Day';
  SELECT event_id INTO e_algo_study   FROM events WHERE description = 'Algorithm Study Group Session';
  SELECT event_id INTO e_photo_walk   FROM events WHERE description = 'City Photography Walk';
  INSERT INTO group_chats (group_title, is_direct) VALUES ('', true) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, false, false, '2026-02-01 09:00:00', '2026-03-10 12:00:00'),
    (v_gc_id, u_emma,      false, false, '2026-02-01 09:00:00', '2026-03-10 11:45:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Hey Emma, are you going to the cloud lecture next week?', 'TEXT', false, '2026-02-10 14:00:00'),
    (u_emma,      v_gc_id, 'Yes! I was thinking of taking the tram. You?',            'TEXT', false, '2026-02-10 14:05:00'),
    (u_alexander, v_gc_id, 'I will drive, I can give you a ride if you want',          'TEXT', false, '2026-02-10 14:08:00'),
    (u_emma,      v_gc_id, 'That would be amazing, thanks!',                           'TEXT', false, '2026-02-10 14:10:00'),
    (u_alexander, v_gc_id, 'Cool, I leave from Berchem at 12:30',                     'TEXT', false, '2026-02-17 09:00:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('', true) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_thomas, false, false, '2026-01-10 10:00:00', '2026-04-01 09:00:00'),
    (v_gc_id, u_nina,   false, false, '2026-01-10 10:00:00', '2026-04-01 08:55:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_nina,   v_gc_id, 'Thomas, did you see the new event on the app?',   'TEXT', false, '2026-01-12 08:30:00'),
    (u_thomas, v_gc_id, 'Yes! Already signed up for the AI seminar. You?', 'TEXT', false, '2026-01-12 08:45:00'),
    (u_nina,   v_gc_id, 'Same! Want to coordinate travel?',                'TEXT', false, '2026-01-12 08:50:00'),
    (u_thomas, v_gc_id, 'Good idea, let me set up a travel group for it',  'TEXT', false, '2026-01-12 09:00:00'),
    (u_nina,   v_gc_id, 'Perfect, add me!',                                'TEXT', false, '2026-01-12 09:05:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('', true) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_lucas, false, false, '2026-03-01 11:00:00', '2026-04-20 17:00:00'),
    (v_gc_id, u_sofie, false, false, '2026-03-01 11:00:00', '2026-04-20 17:30:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_lucas, v_gc_id, 'Sofie, are you cycling to the sports day?',                    'TEXT', false, '2026-02-25 10:00:00'),
    (u_sofie, v_gc_id, 'Yes! It''s only 8 km from my place, perfect for a bike ride', 'TEXT', false, '2026-02-25 10:15:00'),
    (u_lucas, v_gc_id, 'Nice, I''ll join you. Meet at the park at 8:15?',              'TEXT', false, '2026-02-25 10:20:00'),
    (u_sofie, v_gc_id, 'Deal!',                                                         'TEXT', false, '2026-02-25 10:22:00');
  INSERT INTO group_chats (group_title, is_direct) VALUES ('Applied Informatics 2026', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, true,  false, '2026-01-05 09:00:00', '2026-05-01 10:00:00'),
    (v_gc_id, u_thomas,    false, false, '2026-01-05 09:05:00', '2026-05-01 09:55:00'),
    (v_gc_id, u_robbe,     false, false, '2026-01-05 09:10:00', '2026-05-01 09:50:00'),
    (v_gc_id, u_dries,     false, false, '2026-01-05 09:15:00', '2026-04-30 18:00:00'),
    (v_gc_id, u_finn,      false, false, '2026-01-05 09:20:00', '2026-04-30 17:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Welcome everyone to the Applied Informatics 2026 group!',          'TEXT', false, '2026-01-05 09:00:00'),
    (u_thomas,    v_gc_id, 'Great idea to have a group for coordinating travel to KdG events', 'TEXT', false, '2026-01-05 09:10:00'),
    (u_robbe,     v_gc_id, 'Has anyone already seen the new AI seminar event on the app?',     'TEXT', false, '2026-01-15 14:00:00'),
    (u_finn,      v_gc_id, 'Yes! I joined a car pool for it already',                          'TEXT', false, '2026-01-15 14:20:00'),
    (u_dries,     v_gc_id, 'Nice app honestly, the CO2 tracker is a cool feature',             'TEXT', false, '2026-02-01 11:00:00'),
    (u_alexander, v_gc_id, 'Agreed, check your CO2 savings page after a few trips',            'TEXT', false, '2026-02-01 11:30:00'),
    (u_thomas,    v_gc_id, 'Anyone cycling to the sports day? I want to join a bike group',    'TEXT', false, '2026-02-25 09:00:00'),
    (u_robbe,     v_gc_id, 'I am! Let''s set it up',                                           'TEXT', false, '2026-02-25 09:15:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Media & Business Squad', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_julie,  true,  false, '2026-02-15 10:00:00', '2026-04-25 16:00:00'),
    (v_gc_id, u_lena,   false, false, '2026-02-15 10:05:00', '2026-04-25 15:55:00'),
    (v_gc_id, u_sofie,  false, false, '2026-02-15 10:10:00', '2026-04-25 15:50:00'),
    (v_gc_id, u_amber,  false, false, '2026-02-15 10:15:00', '2026-04-20 12:00:00'),
    (v_gc_id, u_hannah, false, false, '2026-02-15 10:20:00', '2026-03-01 09:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_julie,  v_gc_id, 'Hey all! Made this group for us to chat about KdG events',           'TEXT', false, '2026-02-15 10:00:00'),
    (u_lena,   v_gc_id, 'Love it! Are we going to the Valentine social?',                     'TEXT', false, '2026-02-15 10:05:00'),
    (u_sofie,  v_gc_id, 'Definitely. I already joined a tram group',                          'TEXT', false, '2026-02-15 10:10:00'),
    (u_amber,  v_gc_id, 'The Spring Bash is going to be fun too',                             'TEXT', false, '2026-03-10 12:00:00'),
    (u_hannah, v_gc_id, 'Cannot wait for the photography walk',                               'TEXT', false, '2026-03-10 12:30:00'),
    (u_julie,  v_gc_id, 'Let''s all join a bike group for that one, very fitting',            'TEXT', false, '2026-03-10 12:45:00'),
    (u_lena,   v_gc_id, 'Agreed! Who is organising it?',                                      'TEXT', false, '2026-03-10 13:00:00');
  INSERT INTO group_chats (group_title, is_direct) VALUES ('Berchem ➡️ Spring', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('CAR', 0.21, 12.5, 'PETROL_DIESEL', 'AVERAGE', 3, '2026-01-20T13:30', 'Pick-up at Berchem Station', e_ai_seminar, v_gc_id, NULL, true, '2026-01-19 09:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_thomas, 'Berchem, Antwerp', 51.1978, 4.4278) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_emma), (v_tg_id, u_robbe);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_thomas, true,  false, '2026-01-19 09:00:00', '2026-01-20 17:00:00'),
    (v_gc_id, u_emma,   false, false, '2026-01-19 09:30:00', '2026-01-20 17:00:00'),
    (v_gc_id, u_robbe,  false, false, '2026-01-19 10:00:00', '2026-01-20 17:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_thomas, v_gc_id, 'Hey! I''m driving to the AI seminar tomorrow. Room for 2 more!', 'TEXT', false, '2026-01-19 09:00:00'),
    (u_emma,   v_gc_id, 'I''d love a ride! Can you pick me up at Berchem?',               'TEXT', false, '2026-01-19 09:20:00'),
    (u_thomas, v_gc_id, 'Of course! 13:30 sharp',                                          'TEXT', false, '2026-01-19 09:25:00'),
    (u_robbe,  v_gc_id, 'Me too please, I''ll be there',                                   'TEXT', false, '2026-01-19 10:00:00'),
    (u_emma,   v_gc_id, 'Thanks for the ride Thomas!',                                     'TEXT', false, '2026-01-20 16:45:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_emma,  u_thomas, 5, 'TRAVELLER', v_tg_id),
    (u_robbe, u_thomas, 4, 'TRAVELLER', v_tg_id),
    (u_thomas, u_emma,  5, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Centraal ➡️ Blockchain', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('BUS', 0.089, 8.2, 'PETROL_DIESEL', 'PACKED', NULL, '2026-02-05T09:15', 'Bus 23 from Centraal Station', e_blockchain, v_gc_id, NULL, true, '2026-02-04 08:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_nina, 'Centraal Station, Antwerp', 51.2172, 4.4212) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_finn), (v_tg_id, u_lena);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_nina, true,  false, '2026-02-04 08:00:00', '2026-02-05 13:00:00'),
    (v_gc_id, u_finn, false, false, '2026-02-04 08:30:00', '2026-02-05 13:00:00'),
    (v_gc_id, u_lena, false, false, '2026-02-04 09:00:00', '2026-02-05 13:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_nina, v_gc_id, 'Taking bus 23 to the blockchain talk tomorrow. Join me!', 'TEXT', false, '2026-02-04 08:00:00'),
    (u_finn, v_gc_id, 'I''m in, meet at Centraal?',                              'TEXT', false, '2026-02-04 08:30:00'),
    (u_nina, v_gc_id, 'Yes, 09:15 at the bus stop outside',                      'TEXT', false, '2026-02-04 08:35:00'),
    (u_lena, v_gc_id, 'Adding myself too, see you there',                         'TEXT', false, '2026-02-04 09:00:00'),
    (u_finn, v_gc_id, 'Agreed, learned a lot',                                    'TEXT', false, '2026-02-05 12:45:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_finn, u_nina, 5, 'TRAVELLER', v_tg_id),
    (u_lena, u_nina, 5, 'TRAVELLER', v_tg_id),
    (u_nina, u_finn, 4, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Opera ➡️ Cloud', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('TRAM', 0.05, 5.8, 'ELECTRIC', 'AVERAGE', NULL, '2026-02-18T12:20', 'Tram 10 from Opera, departs 12:20', e_cloud, v_gc_id, NULL, true, '2026-02-17 11:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_julie, 'Opera, Antwerp', 51.2167, 4.4071) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_amber), (v_tg_id, u_alexander);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_julie,     true,  false, '2026-02-17 11:00:00', '2026-02-18 16:00:00'),
    (v_gc_id, u_amber,     false, false, '2026-02-17 11:30:00', '2026-02-18 16:00:00'),
    (v_gc_id, u_alexander, false, false, '2026-02-17 12:00:00', '2026-02-18 16:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_julie,     v_gc_id, 'Tram 10 from Opera tomorrow at 12:20 to the cloud lecture', 'TEXT', false, '2026-02-17 11:00:00'),
    (u_amber,     v_gc_id, 'Perfect timing, I''ll be at Opera',                          'TEXT', false, '2026-02-17 11:30:00'),
    (u_alexander, v_gc_id, 'Joining too! Love that we''re taking the tram',              'TEXT', false, '2026-02-17 12:00:00'),
    (u_amber,     v_gc_id, 'Great session today',                                         'TEXT', false, '2026-02-18 15:30:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_amber, u_julie, 5, 'TRAVELLER', v_tg_id),
    (u_alexander, u_julie, 4, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Mortsel ➡️ UX', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('CAR', 0.12, 15.0, 'HYBRID', 'QUIET', 4, '2026-03-10T08:15', 'Hybrid car, picking up in Mortsel', e_ux, v_gc_id, NULL, true, '2026-03-09 07:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_robbe, 'Mortsel, Antwerp', 51.1647, 4.4542) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_sofie), (v_tg_id, u_dries), (v_tg_id, u_julie);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_robbe, true,  false, '2026-03-09 07:00:00', '2026-03-10 12:00:00'),
    (v_gc_id, u_sofie, false, false, '2026-03-09 07:30:00', '2026-03-10 12:00:00'),
    (v_gc_id, u_dries, false, false, '2026-03-09 08:00:00', '2026-03-10 12:00:00'),
    (v_gc_id, u_julie, false, false, '2026-03-09 08:00:00', '2026-03-10 12:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_robbe, v_gc_id, 'Got my hybrid out for the UX workshop trip, 3 seats free!', 'TEXT', false, '2026-03-09 07:00:00'),
    (u_sofie, v_gc_id, 'I''m in! Where are you picking up from?',                   'TEXT', false, '2026-03-09 07:30:00'),
    (u_robbe, v_gc_id, 'Mortsel town centre at 08:15',                              'TEXT', false, '2026-03-09 07:35:00'),
    (u_dries, v_gc_id, 'Joining! This is great for CO2',                            'TEXT', false, '2026-03-09 08:00:00'),
    (u_julie, v_gc_id, 'Me too please!',                                             'TEXT', false, '2026-03-09 08:02:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_sofie, u_robbe, 5, 'TRAVELLER', v_tg_id),
    (u_dries, u_robbe, 5, 'TRAVELLER', v_tg_id),
    (u_julie, u_robbe, 4, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Hoboken ➡️ KdG', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('BICYCLE', 0.0, 8.0, 'ELECTRIC', 'QUIET', NULL, '2026-02-28T08:00', 'Cycling from Hoboken, easy pace', e_sports_day, v_gc_id, NULL, true, '2026-02-27 07:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_lucas, 'Hoboken, Antwerp', 51.1769, 4.3662) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_sofie), (v_tg_id, u_kobe);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_lucas, true,  false, '2026-02-27 07:00:00', '2026-02-28 18:00:00'),
    (v_gc_id, u_sofie, false, false, '2026-02-27 07:30:00', '2026-02-28 18:00:00'),
    (v_gc_id, u_kobe,  false, false, '2026-02-27 08:00:00', '2026-02-28 18:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_lucas, v_gc_id, 'Anyone want to cycle to the sports day? Leaving from Hoboken at 8am', 'TEXT', false, '2026-02-27 07:00:00'),
    (u_sofie, v_gc_id, 'Yes! I cycle from Hoboken too',                                        'TEXT', false, '2026-02-27 07:30:00'),
    (u_kobe,  v_gc_id, 'I''ll join! Is it a fast pace?',                                       'TEXT', false, '2026-02-27 08:00:00'),
    (u_lucas, v_gc_id, 'Easy pace, don''t worry',                                              'TEXT', false, '2026-02-27 08:05:00'),
    (u_kobe,  v_gc_id, 'Great group. Zero emissions too!',                                     'TEXT', false, '2026-02-28 17:30:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_sofie, u_lucas, 5, 'TRAVELLER', v_tg_id),
    (u_kobe,  u_lucas, 5, 'TRAVELLER', v_tg_id),
    (u_lucas, u_sofie, 4, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Deurne ➡️ Spring', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('CAR', 0.05, 11.0, 'ELECTRIC', 'AVERAGE', 4, '2026-03-22T20:30', 'Tesla Model 3, leaving from Deurne', e_spring_bash, v_gc_id, NULL, true, '2026-03-21 08:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_maxim, 'Deurne, Antwerp', 51.2133, 4.4617) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_lena), (v_tg_id, u_dries), (v_tg_id, u_amber);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_maxim, true,  false, '2026-03-21 08:00:00', '2026-03-23 02:00:00'),
    (v_gc_id, u_lena,  false, false, '2026-03-21 08:30:00', '2026-03-23 02:00:00'),
    (v_gc_id, u_dries, false, false, '2026-03-21 09:00:00', '2026-03-23 02:00:00'),
    (v_gc_id, u_amber, false, false, '2026-03-21 09:00:00', '2026-03-23 02:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_maxim, v_gc_id, 'Party tonight! Taking the Tesla, 3 spots free — leaving Deurne at 20:30', 'TEXT', false, '2026-03-21 08:00:00'),
    (u_lena,  v_gc_id, 'Yes please! I''m in',                                                      'TEXT', false, '2026-03-21 08:30:00'),
    (u_dries, v_gc_id, 'Same, see you there',                                                      'TEXT', false, '2026-03-21 09:00:00'),
    (u_amber, v_gc_id, 'Count me in!',                                                             'TEXT', false, '2026-03-21 09:05:00'),
    (u_lena,  v_gc_id, 'Best party of the year so far',                                            'TEXT', false, '2026-03-23 01:45:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_lena,  u_maxim, 5, 'TRAVELLER', v_tg_id),
    (u_dries, u_maxim, 5, 'TRAVELLER', v_tg_id),
    (u_amber, u_maxim, 5, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Meir ➡️ Algorithm', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('WALK', 0.0, 1.8, 'ELECTRIC', 'QUIET', NULL, '2026-03-15T13:40', 'Meeting at Meir, then walking together', e_algo_study, v_gc_id, NULL, true, '2026-03-14 13:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_emma, 'Meir, Antwerp', 51.2172, 4.4083) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_robbe), (v_tg_id, u_julie), (v_tg_id, u_thomas);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_emma,   true,  false, '2026-03-14 13:00:00', '2026-03-15 17:00:00'),
    (v_gc_id, u_robbe,  false, false, '2026-03-14 13:15:00', '2026-03-15 17:00:00'),
    (v_gc_id, u_julie,  false, false, '2026-03-14 13:30:00', '2026-03-15 17:00:00'),
    (v_gc_id, u_thomas, false, false, '2026-03-14 13:30:00', '2026-03-15 17:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_emma,   v_gc_id, 'Walking to the library study group tomorrow — who''s joining?', 'TEXT', false, '2026-03-14 13:00:00'),
    (u_robbe,  v_gc_id, 'I am! The weather looks nice',                                   'TEXT', false, '2026-03-14 13:15:00'),
    (u_julie,  v_gc_id, 'Me too, it''s only 10 min from Meir',                           'TEXT', false, '2026-03-14 13:30:00'),
    (u_thomas, v_gc_id, 'Adding myself. See you all at 13:40',                           'TEXT', false, '2026-03-14 13:35:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_robbe,  u_emma, 5, 'TRAVELLER', v_tg_id),
    (u_julie,  u_emma, 5, 'TRAVELLER', v_tg_id),
    (u_thomas, u_emma, 4, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Wijnegem ➡️ Easter', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('TRAM', 0.05, 4.5, 'ELECTRIC', 'AVERAGE', NULL, '2026-04-05T17:30', 'Tram 6 from Wijnegem direction', e_easter, v_gc_id, NULL, true, '2026-04-04 16:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_sofie, 'Wijnegem, Antwerp', 51.2256, 4.5060) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_lena), (v_tg_id, u_alexander);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_sofie,     true,  false, '2026-04-04 16:00:00', '2026-04-05 23:00:00'),
    (v_gc_id, u_lena,      false, false, '2026-04-04 16:30:00', '2026-04-05 23:00:00'),
    (v_gc_id, u_alexander, false, false, '2026-04-04 17:00:00', '2026-04-05 23:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_sofie,     v_gc_id, 'Tram 6 to the Easter drinks! Meeting at 17:30', 'TEXT', false, '2026-04-04 16:00:00'),
    (u_lena,      v_gc_id, 'I''ll be there!',                               'TEXT', false, '2026-04-04 16:30:00'),
    (u_alexander, v_gc_id, 'Same! Easter celebrations with colleagues',     'TEXT', false, '2026-04-04 17:00:00'),
    (u_lena,      v_gc_id, 'What a fun evening!',                           'TEXT', false, '2026-04-05 22:30:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_lena,      u_sofie, 4, 'TRAVELLER', v_tg_id),
    (u_alexander, u_sofie, 5, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Zurenborg ➡️ City', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('BICYCLE', 0.0, 6.5, 'ELECTRIC', 'QUIET', NULL, '2026-04-18T09:30', 'Cycling from Zurenborg, bring your camera', e_photo_walk, v_gc_id, NULL, true, '2026-04-17 09:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_kobe, 'Zurenborg, Antwerp', 51.2069, 4.4283) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_amber), (v_tg_id, u_hannah), (v_tg_id, u_finn);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_kobe,   true,  false, '2026-04-17 09:00:00', '2026-04-18 14:00:00'),
    (v_gc_id, u_amber,  false, false, '2026-04-17 09:30:00', '2026-04-18 14:00:00'),
    (v_gc_id, u_hannah, false, false, '2026-04-17 10:00:00', '2026-04-18 13:00:00'),
    (v_gc_id, u_finn,   false, false, '2026-04-17 10:00:00', '2026-04-18 14:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_kobe,   v_gc_id, 'Cycling to the photo walk, departing Zurenborg at 09:30', 'TEXT', false, '2026-04-17 09:00:00'),
    (u_amber,  v_gc_id, 'Perfect! I live nearby, see you there',                   'TEXT', false, '2026-04-17 09:30:00'),
    (u_hannah, v_gc_id, 'Joining! So excited for the city walk',                   'TEXT', false, '2026-04-17 10:00:00'),
    (u_finn,   v_gc_id, 'Me too, I have my camera ready',                          'TEXT', false, '2026-04-17 10:05:00'),
    (u_amber,  v_gc_id, 'This was such a nice group ride',                         'TEXT', false, '2026-04-18 13:45:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_amber,  u_kobe, 5, 'TRAVELLER', v_tg_id),
    (u_hannah, u_kobe, 4, 'TRAVELLER', v_tg_id),
    (u_finn,   u_kobe, 5, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Oud-Berchem ➡️ Winter', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('CAR', 0.21, 9.0, 'PETROL_DIESEL', 'PACKED', 3, '2026-01-25T19:45', 'Full car, tight fit but fun!', e_winter_party, v_gc_id, NULL, true, '2026-01-24 19:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_alexander, 'Oud-Berchem, Antwerp', 51.1956, 4.4308) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_emma), (v_tg_id, u_nina), (v_tg_id, u_thomas);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, true,  false, '2026-01-24 19:00:00', '2026-01-26 01:00:00'),
    (v_gc_id, u_emma,      false, false, '2026-01-24 19:15:00', '2026-01-26 01:00:00'),
    (v_gc_id, u_nina,      false, false, '2026-01-24 19:30:00', '2026-01-26 01:00:00'),
    (v_gc_id, u_thomas,    false, false, '2026-01-24 19:30:00', '2026-01-26 01:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Driving to the winter party tonight, who needs a ride?', 'TEXT', false, '2026-01-24 19:00:00'),
    (u_emma,      v_gc_id, 'Me! Leaving from Berchem area?',                         'TEXT', false, '2026-01-24 19:15:00'),
    (u_alexander, v_gc_id, 'Yes, 19:45 from Berchem metro',                          'TEXT', false, '2026-01-24 19:20:00'),
    (u_nina,      v_gc_id, 'I''m close to there, adding myself!',                    'TEXT', false, '2026-01-24 19:30:00'),
    (u_emma,      v_gc_id, 'Great party! Thanks for driving Alex',                   'TEXT', false, '2026-01-26 00:45:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_emma,   u_alexander, 5, 'TRAVELLER', v_tg_id),
    (u_nina,   u_alexander, 4, 'TRAVELLER', v_tg_id),
    (u_thomas, u_alexander, 5, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Linkeroever ➡️ DevOps', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('BUS', 0.089, 13.0, 'PETROL_DIESEL', 'AVERAGE', NULL, '2026-04-07T13:10', 'Bus 17 from Linkeroever', e_devops, v_gc_id, NULL, true, '2026-04-06 12:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_dries, 'Linkeroever, Antwerp', 51.2211, 4.3839) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_finn), (v_tg_id, u_robbe), (v_tg_id, u_kobe);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_dries, true,  false, '2026-04-06 12:00:00', '2026-04-07 18:00:00'),
    (v_gc_id, u_finn,  false, false, '2026-04-06 12:30:00', '2026-04-07 18:00:00'),
    (v_gc_id, u_robbe, false, false, '2026-04-06 13:00:00', '2026-04-07 18:00:00'),
    (v_gc_id, u_kobe,  false, false, '2026-04-06 13:00:00', '2026-04-07 18:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_dries, v_gc_id, 'Bus 17 to DevOps workshop from Linkeroever at 13:10', 'TEXT', false, '2026-04-06 12:00:00'),
    (u_finn,  v_gc_id, 'Nice! I''ll join from there',                         'TEXT', false, '2026-04-06 12:30:00'),
    (u_robbe, v_gc_id, 'Same, see you at the stop',                           'TEXT', false, '2026-04-06 13:00:00'),
    (u_kobe,  v_gc_id, 'Adding myself too',                                   'TEXT', false, '2026-04-06 13:05:00'),
    (u_finn,  v_gc_id, 'Totally. Good group!',                                'TEXT', false, '2026-04-07 17:45:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_finn,  u_dries, 4, 'TRAVELLER', v_tg_id),
    (u_robbe, u_dries, 5, 'TRAVELLER', v_tg_id),
    (u_kobe,  u_dries, 4, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Ekeren ➡️ Valentine', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('CAR', 0.12, 7.0, 'HYBRID', 'QUIET', 2, '2026-02-14T18:45', 'Picking up in Ekeren', e_valentine, v_gc_id, NULL, true, '2026-02-13 18:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_lucas, 'Ekeren, Antwerp', 51.2750, 4.4133) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_julie), (v_tg_id, u_amber);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_lucas, true,  false, '2026-02-13 18:00:00', '2026-02-14 23:00:00'),
    (v_gc_id, u_julie, false, false, '2026-02-13 18:30:00', '2026-02-14 23:00:00'),
    (v_gc_id, u_amber, false, false, '2026-02-13 19:00:00', '2026-02-14 23:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_lucas, v_gc_id, 'Anyone need a ride to the Valentine social? Leaving from Ekeren', 'TEXT', false, '2026-02-13 18:00:00'),
    (u_julie, v_gc_id, 'Yes! Thank you',                                                   'TEXT', false, '2026-02-13 18:30:00'),
    (u_amber, v_gc_id, 'Me too please!',                                                   'TEXT', false, '2026-02-13 19:00:00'),
    (u_julie, v_gc_id, 'Such a lovely evening, thanks for the lift Lucas',                 'TEXT', false, '2026-02-14 22:30:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_julie, u_lucas, 5, 'TRAVELLER', v_tg_id),
    (u_amber, u_lucas, 5, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Groenplaats ➡️ Student', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, available_seats, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('WALK', 0.0, 1.2, 'ELECTRIC', 'QUIET', NULL, '2026-01-15T09:45', 'Short walk from Groenplaats', e_council_q1, v_gc_id, NULL, true, '2026-01-14 09:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id, address, latitude, longitude) VALUES (v_tg_id, u_nina, 'Groenplaats, Antwerp', 51.2208, 4.4006) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_maxim), (v_tg_id, u_alexander);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_nina,      true,  false, '2026-01-14 09:00:00', '2026-01-15 13:00:00'),
    (v_gc_id, u_maxim,     false, false, '2026-01-14 09:10:00', '2026-01-15 13:00:00'),
    (v_gc_id, u_alexander, false, false, '2026-01-14 09:15:00', '2026-01-15 13:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_nina,      v_gc_id, 'Walking to the council meeting from Groenplaats. 5 min stroll!', 'TEXT', false, '2026-01-14 09:00:00'),
    (u_maxim,     v_gc_id, 'Count me in!',                                                    'TEXT', false, '2026-01-14 09:10:00'),
    (u_alexander, v_gc_id, 'Same here. Nice to walk when it''s close',                       'TEXT', false, '2026-01-14 09:15:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES
    (u_maxim,     u_nina, 5, 'TRAVELLER', v_tg_id),
    (u_alexander, u_nina, 5, 'TRAVELLER', v_tg_id);

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Oud-Berchem ➡️ Spring', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('BUS', 0.089, 8.0, 'ELECTRIC', 'AVERAGE', '2026-01-20T13:00', 'Bus 8 from Centraal', e_ai_seminar, v_gc_id, NULL, true, '2026-01-20 06:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_alexander) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_thomas);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, true,  false, '2026-01-19 18:00:00', '2026-01-20 16:00:00'),
    (v_gc_id, u_thomas,    false, false, '2026-01-19 18:30:00', '2026-01-20 16:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Taking bus 8 to the seminar, join me!', 'TEXT', false, '2026-01-19 18:00:00'),
    (u_thomas,    v_gc_id, 'I am in, see you at Centraal',          'TEXT', false, '2026-01-19 18:15:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Oud-Berchem ➡️ Cloud', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('BUS', 0.089, 12.0, 'ELECTRIC', 'PACKED', '2026-02-18T12:00', 'Bus 23, very packed today', e_cloud, v_gc_id, NULL, true, '2026-02-18 06:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_alexander) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_emma), (v_tg_id, u_lena);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, true,  false, '2026-02-17 09:00:00', '2026-02-18 15:30:00'),
    (v_gc_id, u_emma,      false, false, '2026-02-17 09:30:00', '2026-02-18 15:30:00'),
    (v_gc_id, u_lena,      false, false, '2026-02-17 10:00:00', '2026-02-18 15:30:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Bus 23 to the cloud masterclass tomorrow, 2 spots free', 'TEXT', false, '2026-02-17 09:00:00'),
    (u_emma,      v_gc_id, 'Perfect, I will join!',                                   'TEXT', false, '2026-02-17 09:30:00'),
    (u_lena,      v_gc_id, 'Same!',                                                   'TEXT', false, '2026-02-17 10:00:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Oud-Berchem ➡️ Student', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('BUS', 0.089, 6.5, 'ELECTRIC', 'QUIET', '2026-03-05T09:30', 'Bus 16 from Linkeroever', e_council_q1, v_gc_id, NULL, true, '2026-03-05 06:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_alexander) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_robbe);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, true,  false, '2026-03-04 17:00:00', '2026-03-05 12:00:00'),
    (v_gc_id, u_robbe,     false, false, '2026-03-04 17:30:00', '2026-03-05 12:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Bus 16 tomorrow for the council meeting, join me',  'TEXT', false, '2026-03-04 17:00:00'),
    (u_robbe,     v_gc_id, 'Great, I take that bus too normally',               'TEXT', false, '2026-03-04 17:30:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Oud-Berchem ➡️ Budget', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('BUS', 0.089, 10.0, 'ELECTRIC', 'AVERAGE', '2026-04-10T10:30', 'Bus 4 from Merksem', e_budget, v_gc_id, NULL, true, '2026-04-10 06:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_alexander) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_finn), (v_tg_id, u_dries);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, true,  false, '2026-04-09 14:00:00', '2026-04-10 13:00:00'),
    (v_gc_id, u_finn,      false, false, '2026-04-09 14:30:00', '2026-04-10 13:00:00'),
    (v_gc_id, u_dries,     false, false, '2026-04-09 15:00:00', '2026-04-10 13:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Bus 4 from Merksem to the budget session, 2 spots', 'TEXT', false, '2026-04-09 14:00:00'),
    (u_finn,      v_gc_id, 'Adding myself!',                                     'TEXT', false, '2026-04-09 14:30:00'),
    (u_dries,     v_gc_id, 'Me too',                                             'TEXT', false, '2026-04-09 15:00:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Oud-Berchem ➡️ KdG', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('BUS', 0.089, 9.0, 'ELECTRIC', 'AVERAGE', '2026-05-15T08:45', 'Bus 17 direct to Sportpaleis', e_sports_day, v_gc_id, NULL, true, '2026-05-15 06:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_alexander) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_kobe);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, true,  false, '2026-05-14 19:00:00', '2026-05-15 18:00:00'),
    (v_gc_id, u_kobe,      false, false, '2026-05-14 19:30:00', '2026-05-15 18:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Bus 17 to Sportpaleis tomorrow morning', 'TEXT', false, '2026-05-14 19:00:00'),
    (u_kobe,      v_gc_id, 'Joining! See you at the stop',           'TEXT', false, '2026-05-14 19:30:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Oud-Berchem ➡️ Spring', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('WALK', 0.0, 2.0, 'ELECTRIC', 'QUIET', '2026-01-10T13:30', 'Short walk from Meir', e_ai_seminar, v_gc_id, NULL, true, '2026-01-10 06:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_alexander) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_nina);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, true,  false, '2026-01-09 12:00:00', '2026-01-10 16:00:00'),
    (v_gc_id, u_nina,      false, false, '2026-01-09 12:30:00', '2026-01-10 16:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Walking from Meir to the seminar, only 20 min', 'TEXT', false, '2026-01-09 12:00:00'),
    (u_nina,      v_gc_id, 'Love it, will join you',                         'TEXT', false, '2026-01-09 12:30:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Oud-Berchem ➡️ Student', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('WALK', 0.0, 1.5, 'ELECTRIC', 'QUIET', '2026-02-20T10:30', 'Stroll from Groenplaats', e_council_q1, v_gc_id, NULL, true, '2026-02-20 06:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_alexander) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_sofie), (v_tg_id, u_kobe);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, true,  false, '2026-02-19 16:00:00', '2026-02-20 13:00:00'),
    (v_gc_id, u_sofie,     false, false, '2026-02-19 16:30:00', '2026-02-20 13:00:00'),
    (v_gc_id, u_kobe,      false, false, '2026-02-19 17:00:00', '2026-02-20 13:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Anyone want to walk to the council meeting? Only 15 min', 'TEXT', false, '2026-02-19 16:00:00'),
    (u_sofie,     v_gc_id, 'Yes! Weather looks good',                                  'TEXT', false, '2026-02-19 16:30:00'),
    (u_kobe,      v_gc_id, 'Count me in',                                              'TEXT', false, '2026-02-19 17:00:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Oud-Berchem ➡️ Cloud', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('WALK', 0.0, 3.0, 'ELECTRIC', 'QUIET', '2026-03-20T13:30', 'Walk through the park', e_cloud, v_gc_id, NULL, true, '2026-03-20 06:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_alexander) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_amber);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, true,  false, '2026-03-19 11:00:00', '2026-03-20 15:30:00'),
    (v_gc_id, u_amber,     false, false, '2026-03-19 11:30:00', '2026-03-20 15:30:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Walking through the park to the lecture, nice route', 'TEXT', false, '2026-03-19 11:00:00'),
    (u_amber,     v_gc_id, 'That sounds great, I will join!',                      'TEXT', false, '2026-03-19 11:30:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Oud-Berchem ➡️ Budget', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('WALK', 0.0, 2.5, 'ELECTRIC', 'QUIET', '2026-04-20T10:00', 'Walk along the Schelde', e_budget, v_gc_id, NULL, true, '2026-04-20 06:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_alexander) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_lucas);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, true,  false, '2026-04-19 17:00:00', '2026-04-20 12:00:00'),
    (v_gc_id, u_lucas,     false, false, '2026-04-19 17:30:00', '2026-04-20 12:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Walking along the Schelde to the budget meeting', 'TEXT', false, '2026-04-19 17:00:00'),
    (u_lucas,     v_gc_id, 'Beautiful route, I am in!',                       'TEXT', false, '2026-04-19 17:30:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Oud-Berchem ➡️ KdG', false) RETURNING group_chat_id INTO v_gc_id;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level, departure_time, notes, dest_event_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES ('WALK', 0.0, 1.8, 'ELECTRIC', 'QUIET', '2026-05-22T08:30', 'Morning walk, good weather', e_sports_day, v_gc_id, NULL, true, '2026-05-22 06:00:00+00')
    RETURNING travel_group_id INTO v_tg_id;
  UPDATE group_chats SET travel_group_travel_group_id = v_tg_id WHERE group_chat_id = v_gc_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_alexander) RETURNING travel_group_member_id INTO v_mem_id;
  UPDATE travel_groups SET host_id = v_mem_id WHERE travel_group_id = v_tg_id;
  INSERT INTO travel_group_members (travel_group_travel_group_id, user_id) VALUES (v_tg_id, u_thomas), (v_tg_id, u_emma);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc_id, u_alexander, true,  false, '2026-05-21 20:00:00', '2026-05-22 09:30:00'),
    (v_gc_id, u_thomas,    false, false, '2026-05-21 20:30:00', '2026-05-22 09:30:00'),
    (v_gc_id, u_emma,      false, false, '2026-05-21 21:00:00', '2026-05-22 09:30:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc_id, 'Morning walk to KdG tomorrow, 08:30, who is joining?', 'TEXT', false, '2026-05-21 20:00:00'),
    (u_thomas,    v_gc_id, 'I will! Good way to start the day',                     'TEXT', false, '2026-05-21 20:30:00'),
    (u_emma,      v_gc_id, 'Me too, see you there',                                 'TEXT', false, '2026-05-21 21:00:00');

  INSERT INTO reports (description, status, reported_by, reported_user, message_message_id)
  SELECT 'Offensive remark during trip coordination', 'PENDING', u_emma, u_thomas, message_id
  FROM messages WHERE content = 'Pick-up at Berchem Station' LIMIT 1;

END $$;

INSERT INTO reports (description, status, reported_by, reported_user)
SELECT 'User repeatedly cancels group travel at last minute', 'PENDING',
       (SELECT user_id FROM users WHERE email = 'nina.bouchez@student.kdg.be'),
       (SELECT user_id FROM users WHERE email = 'lucas.willems@student.kdg.be');

INSERT INTO reports (description, status, reported_by, reported_user)
SELECT 'User shared personal contact details of other members without consent', 'REVIEWED',
       (SELECT user_id FROM users WHERE email = 'sofie.janssens@student.kdg.be'),
       (SELECT user_id FROM users WHERE email = 'finn.hermans@student.kdg.be');

INSERT INTO reports (description, status, reported_by, reported_user)
SELECT 'Aggressive behaviour during trip, made other members uncomfortable', 'RESOLVED',
       (SELECT user_id FROM users WHERE email = 'robbe.claes@student.kdg.be'),
       (SELECT user_id FROM users WHERE email = 'hannah.pieters@student.kdg.be');

INSERT INTO reports (description, status, reported_by, reported_user)
SELECT 'Fake reviews left for other users after disagreement', 'REJECTED',
       (SELECT user_id FROM users WHERE email = 'thomas.declercq@student.kdg.be'),
       (SELECT user_id FROM users WHERE email = 'amber.dewolf@student.kdg.be');
