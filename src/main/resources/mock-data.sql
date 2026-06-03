
INSERT INTO users (original_id, first_name, last_name, birthday, program, email, role, is_active, is_suspended, is_blocked, created_at)
VALUES
  ('mock-maxim',  'Maxim',  'Cepoi',      '2005-05-10', 'Applied Informatics', 'maxim.cepoi@student.kdg.be',     'ADMIN',     true,  false, false, '2025-03-18 09:00:00+00'),
  ('mock-emma',   'Emma',   'Peeters',    '2002-08-22', 'Business IT',         'emma.peeters@student.kdg.be',    'USER',      true,  false, false, '2025-06-01 08:00:00+00'),
  ('mock-lucas',  'Lucas',  'Willems',    '2003-01-05', 'Applied Informatics', 'lucas.willems@student.kdg.be',   'USER',      true,  false, false, '2025-07-10 08:00:00+00'),
  ('mock-sofie',  'Sofie',  'Janssens',   '2002-11-11', 'Multimedia',          'sofie.janssens@student.kdg.be',  'USER',      true,  false, false, '2025-08-20 08:00:00+00'),
  ('mock-nina',   'Nina',   'Bouchez',    '2002-03-14', 'Applied Informatics', 'nina.bouchez@student.kdg.be',    'MODERATOR', true,  false, false, '2026-01-05 09:00:00+00'),
  ('mock-thomas', 'Thomas', 'Declercq',   '2003-07-22', 'Applied Informatics', 'thomas.declercq@student.kdg.be', 'USER',      true,  false, false, '2026-01-08 10:00:00+00'),
  ('mock-julie',  'Julie',  'Martens',    '2002-11-30', 'Business IT',         'julie.martens@student.kdg.be',   'USER',      true,  false, false, '2026-01-10 11:00:00+00'),
  ('mock-robbe',  'Robbe',  'Claes',      '2003-04-18', 'Applied Informatics', 'robbe.claes@student.kdg.be',     'USER',      true,  false, false, '2026-01-12 09:30:00+00'),
  ('mock-amber',  'Amber',  'De Wolf',    '2002-09-05', 'Multimedia',          'amber.dewolf@student.kdg.be',    'USER',      true,  false, false, '2026-01-15 14:00:00+00'),
  ('mock-finn',   'Finn',   'Hermans',    '2003-12-01', 'Applied Informatics', 'finn.hermans@student.kdg.be',    'USER',      true,  false, false, '2026-02-01 09:00:00+00'),
  ('mock-lena',   'Lena',   'Vos',        '2002-06-17', 'Business IT',         'lena.vos@student.kdg.be',        'USER',      true,  false, false, '2026-02-10 10:00:00+00'),
  ('mock-dries',  'Dries',  'Baerts',     '2003-02-28', 'Applied Informatics', 'dries.baerts@student.kdg.be',    'USER',      true,  false, false, '2026-02-15 08:30:00+00'),
  ('mock-hannah', 'Hannah', 'Pieters',    '2002-08-09', 'Multimedia',          'hannah.pieters@student.kdg.be',  'USER',      false, true,  false, '2026-03-01 11:00:00+00'),
  ('mock-kobe',   'Kobe',   'Vanderberg', '2003-05-25', 'Applied Informatics', 'kobe.vanderberg@student.kdg.be', 'ADMIN',     true,  false, false, '2026-03-05 09:00:00+00');

INSERT INTO events (event_type, hosted_by, description, address, latitude, longitude, verified, start_time, end_time, finished)
VALUES
  ('LECTURE', 'KdG AI Department',      'Spring Seminar: AI in Healthcare',       'Nationalestraat 5, Antwerp',               51.2194, 4.4025, true,  '2026-06-10 14:00:00', '2026-06-10 16:00:00', false),
  ('LECTURE', 'KdG IT Faculty',         'Blockchain & Distributed Systems Talk',  'Nationalestraat 5, Antwerp',               51.2194, 4.4025, true,  '2026-06-15 10:00:00', '2026-06-15 12:00:00', false),
  ('LECTURE', 'AWS Belgium',            'Cloud Architecture Masterclass',         'Lange Gasthuisstraat 21, Antwerp',         51.2150, 4.4020, true,  '2026-06-20 13:00:00', '2026-06-20 15:00:00', false),
  ('LECTURE', 'KdG UX Lab',             'UX Research Methods Workshop',           'Groenplaats 20, Antwerp',                  51.2208, 4.4006, true,  '2026-06-25 09:00:00', '2026-06-25 11:00:00', false),
  ('LECTURE', 'KdG DevOps Team',        'DevOps & CI/CD Pipeline Workshop',       'Jezusstraat 28, Antwerp',                  51.2183, 4.3962, true,  '2026-07-02 14:00:00', '2026-07-02 17:00:00', false),
  ('COUNCIL', 'Student Council',        'Student Council Q1 Planning',            'Grote Markt 1, Antwerp',                   51.2211, 4.3997, true,  '2026-07-05 10:00:00', '2026-07-05 12:00:00', false),
  ('COUNCIL', 'Student Council',        'Budget Planning Session',                'Meir 50, Antwerp',                         51.2172, 4.4083, true,  '2026-07-10 11:00:00', '2026-07-10 13:00:00', false),
  ('COUNCIL', 'Student Council',        'End of Year Review Meeting',             'Stadspark, Antwerp',                       51.2131, 4.4178, true,  '2026-07-15 10:00:00', '2026-07-15 12:00:00', false),
  ('PARTY',   'Social Committee',       'Winter Warmup Party',                    'Groenplaats 20, Antwerp',                  51.2208, 4.4006, true,  '2026-07-19 20:00:00', '2026-07-20 00:00:00', false),
  ('PARTY',   'Social Committee',       'Valentine Social Night',                 'Vlaamse Kaai 81, Antwerp',                 51.2100, 4.3925, true,  '2026-07-25 19:00:00', '2026-07-25 22:00:00', false),
  ('PARTY',   'Social Committee',       'Spring Bash',                            'Petrol Club, Desguinlei 25, Antwerp',      51.2097, 4.4172, true,  '2026-08-01 21:00:00', '2026-08-02 01:00:00', false),
  ('PARTY',   'Social Committee',       'Easter Celebration Drinks',              'Wapper 17, Antwerp',                       51.2196, 4.4051, false, '2026-08-08 18:00:00', '2026-08-08 22:00:00', false),
  ('OTHER',   'KdG Sports Office',      'KdG Sports Day',                         'Sportpaleis, Schijnpoortweg 119, Antwerp', 51.2279, 4.3877, true,  '2026-08-15 09:00:00', '2026-08-15 17:00:00', false),
  ('OTHER',   'Study Group Initiative', 'Algorithm Study Group Session',          'Jan Van Rijswijcklaan 155, Antwerp',       51.2037, 4.4124, false, '2026-08-20 14:00:00', '2026-08-20 16:00:00', false),
  ('OTHER',   'Photography Club',       'City Photography Walk',                  'Grote Markt 1, Antwerp',                   51.2211, 4.3997, false, '2026-08-25 10:00:00', '2026-08-25 13:00:00', false);

INSERT INTO bug_reports (category, title, description, user_email, created_at, resolved)
VALUES
  ('UI_UX',              'Map markers overlap at high zoom',               'When multiple events are close together, their pins overlap and are unclickable.', 'emma.peeters@student.kdg.be',    '2026-01-22 09:15:00', false),
  ('FEATURE_NOT_WORKING','Cannot join a travel group after request sent',  'After sending a join request, clicking "Join" again gives a 500 error.',          'lucas.willems@student.kdg.be',   '2026-02-03 14:30:00', true),
  ('CRASH',              'App crashes on chat open with long history',     'Opening a chat with 100+ messages causes the page to freeze in Firefox.',          'sofie.janssens@student.kdg.be',  '2026-02-10 11:00:00', false),
  ('PERFORMANCE',        'Home page loads very slowly',                    'The home page takes over 8 seconds to load when there are many events.',           'nina.bouchez@student.kdg.be',    '2026-02-18 08:45:00', true),
  ('LOCATION_MAPPING',   'Bicycle route goes through highway',             'The bicycle routing sometimes directs users onto the E19 highway.',               'thomas.declercq@student.kdg.be', '2026-03-05 16:20:00', false),
  ('DATA_SYNC',          'CO2 savings chart shows 0 for past trips',      'The 6-month chart is blank even though I completed several trips last month.',      'robbe.claes@student.kdg.be',     '2026-03-12 10:10:00', true),
  ('AUTHENTICATION',     'Cannot log in after session timeout',            'After the session expires, the login redirect fails with a 403 error.',            'amber.dewolf@student.kdg.be',    '2026-03-20 13:55:00', false),
  ('UI_UX',              'Dark mode text is invisible on profile page',    'In dark mode, the profile description text blends into the background.',           'finn.hermans@student.kdg.be',    '2026-04-02 09:30:00', true),
  ('FEATURE_NOT_WORKING','Chat notifications not appearing',               'I never receive browser notifications for new messages even with permission.',      'lena.vos@student.kdg.be',        '2026-04-08 15:00:00', false),
  ('OTHER',              'Event end time shown in wrong timezone',         'Event end times display in UTC instead of the local Belgium timezone.',            'dries.baerts@student.kdg.be',    '2026-04-15 11:30:00', false),
  ('CRASH',              'Group creation form submits twice on slow wifi', 'On slow connections, clicking Create Group twice creates two identical groups.',   'kobe.vanderberg@student.kdg.be', '2026-05-02 14:00:00', true),
  ('LOCATION_MAPPING',   'Starting location pin stuck at city center',    'The map always shows the starting pin at the city center, ignoring my location.', 'emma.peeters@student.kdg.be',    '2026-05-20 10:45:00', false);

-- Helper: creates a travel group chat, travel group, and host member in one call.
-- Returns the new group_chat_id (gc) and travel_group_id (tg).
CREATE OR REPLACE FUNCTION mk_tg(
  p_title text, p_transport text, p_co2 float, p_dist float,
  p_vehicle text, p_occupancy text, p_seats integer,
  p_depart text, p_notes text, p_dest bigint, p_created timestamptz,
  p_host bigint, p_addr text DEFAULT NULL, p_lat float DEFAULT NULL, p_lon float DEFAULT NULL,
  OUT gc bigint, OUT tg bigint
) LANGUAGE plpgsql AS $$
DECLARE mem bigint;
BEGIN
  INSERT INTO group_chats (group_title, is_direct) VALUES (p_title, false) RETURNING group_chat_id INTO gc;
  INSERT INTO travel_groups (transport_type, co2_usage, distance_km, vehicle_type, occupancy_level,
      available_seats, departure_time, notes, dest_event_id, group_chat_group_chat_id, host_id, finished, created_at)
    VALUES (p_transport, p_co2, p_dist, p_vehicle, p_occupancy, p_seats, p_depart, p_notes, p_dest, gc, NULL, true, p_created)
    RETURNING travel_group_id INTO tg;
  UPDATE group_chats SET travel_group_travel_group_id = tg WHERE group_chat_id = gc;
  INSERT INTO travel_group_members (travel_group_id, user_id, address, latitude, longitude)
    VALUES (tg, p_host, p_addr, p_lat, p_lon) RETURNING travel_group_member_id INTO mem;
  UPDATE travel_groups SET host_id = mem WHERE travel_group_id = tg;
END;
$$;

DO $$
DECLARE
  u_alexander bigint; u_maxim bigint; u_emma bigint; u_lucas bigint; u_sofie bigint;
  u_nina bigint; u_thomas bigint; u_julie bigint; u_robbe bigint; u_amber bigint;
  u_finn bigint; u_lena bigint; u_dries bigint; u_hannah bigint; u_kobe bigint;
  e_ai bigint; e_chain bigint; e_cloud bigint; e_ux bigint; e_devops bigint;
  e_cq1 bigint; e_budget bigint; e_ceoy bigint;
  e_winter bigint; e_val bigint; e_spring bigint; e_easter bigint;
  e_sports bigint; e_algo bigint; e_photo bigint;
  v_gc bigint; v_tg bigint;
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

  SELECT event_id INTO e_ai     FROM events WHERE description = 'Spring Seminar: AI in Healthcare';
  SELECT event_id INTO e_chain  FROM events WHERE description = 'Blockchain & Distributed Systems Talk';
  SELECT event_id INTO e_cloud  FROM events WHERE description = 'Cloud Architecture Masterclass';
  SELECT event_id INTO e_ux     FROM events WHERE description = 'UX Research Methods Workshop';
  SELECT event_id INTO e_devops FROM events WHERE description = 'DevOps & CI/CD Pipeline Workshop';
  SELECT event_id INTO e_cq1    FROM events WHERE description = 'Student Council Q1 Planning';
  SELECT event_id INTO e_budget FROM events WHERE description = 'Budget Planning Session';
  SELECT event_id INTO e_ceoy   FROM events WHERE description = 'End of Year Review Meeting';
  SELECT event_id INTO e_winter FROM events WHERE description = 'Winter Warmup Party';
  SELECT event_id INTO e_val    FROM events WHERE description = 'Valentine Social Night';
  SELECT event_id INTO e_spring FROM events WHERE description = 'Spring Bash';
  SELECT event_id INTO e_easter FROM events WHERE description = 'Easter Celebration Drinks';
  SELECT event_id INTO e_sports FROM events WHERE description = 'KdG Sports Day';
  SELECT event_id INTO e_algo   FROM events WHERE description = 'Algorithm Study Group Session';
  SELECT event_id INTO e_photo  FROM events WHERE description = 'City Photography Walk';

  -- Direct chats
  INSERT INTO group_chats (group_title, is_direct) VALUES ('', true) RETURNING group_chat_id INTO v_gc;
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, false, false, '2026-02-01 09:00:00', '2026-03-10 12:00:00'),
    (v_gc, u_emma,      false, false, '2026-02-01 09:00:00', '2026-03-10 11:45:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Hey Emma, going to the cloud lecture next week?', 'TEXT', false, '2026-02-10 14:00:00'),
    (u_emma,      v_gc, 'Yes! I was thinking tram. You?',                  'TEXT', false, '2026-02-10 14:05:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('', true) RETURNING group_chat_id INTO v_gc;
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_thomas, false, false, '2026-01-10 10:00:00', '2026-04-01 09:00:00'),
    (v_gc, u_nina,   false, false, '2026-01-10 10:00:00', '2026-04-01 08:55:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_nina,   v_gc, 'Thomas, did you see the new event on the app?', 'TEXT', false, '2026-01-12 08:30:00'),
    (u_thomas, v_gc, 'Yes! Already signed up for the AI seminar.',    'TEXT', false, '2026-01-12 08:45:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('', true) RETURNING group_chat_id INTO v_gc;
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_lucas, false, false, '2026-03-01 11:00:00', '2026-04-20 17:00:00'),
    (v_gc, u_sofie, false, false, '2026-03-01 11:00:00', '2026-04-20 17:30:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_lucas, v_gc, 'Sofie, are you cycling to the sports day?',             'TEXT', false, '2026-02-25 10:00:00'),
    (u_sofie, v_gc, 'Yes! Only 8 km from my place, perfect for a bike ride', 'TEXT', false, '2026-02-25 10:15:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Applied Informatics 2026', false) RETURNING group_chat_id INTO v_gc;
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, true,  false, '2026-01-05 09:00:00', '2026-05-01 10:00:00'),
    (v_gc, u_thomas,    false, false, '2026-01-05 09:05:00', '2026-05-01 09:55:00'),
    (v_gc, u_robbe,     false, false, '2026-01-05 09:10:00', '2026-05-01 09:50:00'),
    (v_gc, u_dries,     false, false, '2026-01-05 09:15:00', '2026-04-30 18:00:00'),
    (v_gc, u_finn,      false, false, '2026-01-05 09:20:00', '2026-04-30 17:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Welcome everyone to the Applied Informatics 2026 group!', 'TEXT', false, '2026-01-05 09:00:00'),
    (u_dries,     v_gc, 'Nice app, the CO2 tracker is a cool feature.',            'TEXT', false, '2026-02-01 11:00:00');

  INSERT INTO group_chats (group_title, is_direct) VALUES ('Media & Business Squad', false) RETURNING group_chat_id INTO v_gc;
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_julie,  true,  false, '2026-02-15 10:00:00', '2026-04-25 16:00:00'),
    (v_gc, u_lena,   false, false, '2026-02-15 10:05:00', '2026-04-25 15:55:00'),
    (v_gc, u_sofie,  false, false, '2026-02-15 10:10:00', '2026-04-25 15:50:00'),
    (v_gc, u_amber,  false, false, '2026-02-15 10:15:00', '2026-04-20 12:00:00'),
    (v_gc, u_hannah, false, false, '2026-02-15 10:20:00', '2026-03-01 09:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_julie, v_gc, 'Hey all! Made this group for us to chat about KdG events.', 'TEXT', false, '2026-02-15 10:00:00'),
    (u_lena,  v_gc, 'Love it! Are we going to the Valentine social?',            'TEXT', false, '2026-02-15 10:05:00');

  -- Travel groups
  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Berchem ➡️ AI Seminar',      'CAR',     0.21,  12.5, 'PETROL_DIESEL', 'AVERAGE', 3,    '2026-01-20T13:30', 'Pick-up at Berchem Station',        e_ai,     '2026-01-19 09:00:00+00', u_thomas,    'Berchem, Antwerp',          51.1978, 4.4278);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_emma), (v_tg, u_robbe);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_thomas, true, false, '2026-01-19 09:00:00', '2026-01-20 17:00:00'),
    (v_gc, u_emma,  false, false, '2026-01-19 09:30:00', '2026-01-20 17:00:00'),
    (v_gc, u_robbe, false, false, '2026-01-19 10:00:00', '2026-01-20 17:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_thomas, v_gc, 'Driving to the AI seminar, room for 2 more!', 'TEXT', false, '2026-01-19 09:00:00'),
    (u_emma,   v_gc, 'I''d love a ride, thanks Thomas!',            'TEXT', false, '2026-01-19 09:20:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES (u_emma, u_thomas, 5, 'TRAVELLER', v_tg);

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Centraal ➡️ Blockchain',     'BUS',     0.089,  8.2, 'PETROL_DIESEL', 'PACKED',  NULL, '2026-02-05T09:15', 'Bus 23 from Centraal Station',      e_chain,  '2026-02-04 08:00:00+00', u_nina,      'Centraal Station, Antwerp', 51.2172, 4.4212);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_finn), (v_tg, u_lena);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_nina, true, false, '2026-02-04 08:00:00', '2026-02-05 13:00:00'),
    (v_gc, u_finn, false, false, '2026-02-04 08:30:00', '2026-02-05 13:00:00'),
    (v_gc, u_lena, false, false, '2026-02-04 09:00:00', '2026-02-05 13:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_nina, v_gc, 'Bus 23 to the blockchain talk, join me!', 'TEXT', false, '2026-02-04 08:00:00'),
    (u_finn, v_gc, 'I''m in, meet at Centraal?',             'TEXT', false, '2026-02-04 08:30:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES (u_finn, u_nina, 5, 'TRAVELLER', v_tg);

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Opera ➡️ Cloud Masterclass',  'TRAM',    0.05,   5.8, 'ELECTRIC',      'AVERAGE', NULL, '2026-02-18T12:20', 'Tram 10 from Opera, departs 12:20', e_cloud,  '2026-02-17 11:00:00+00', u_julie,     'Opera, Antwerp',            51.2167, 4.4071);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_amber), (v_tg, u_alexander);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_julie,     true,  false, '2026-02-17 11:00:00', '2026-02-18 16:00:00'),
    (v_gc, u_amber,     false, false, '2026-02-17 11:30:00', '2026-02-18 16:00:00'),
    (v_gc, u_alexander, false, false, '2026-02-17 12:00:00', '2026-02-18 16:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_julie,     v_gc, 'Tram 10 from Opera tomorrow at 12:20 to the cloud lecture', 'TEXT', false, '2026-02-17 11:00:00'),
    (u_alexander, v_gc, 'Joining too! Love that we''re taking the tram.',            'TEXT', false, '2026-02-17 12:00:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES (u_amber, u_julie, 5, 'TRAVELLER', v_tg);

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Mortsel ➡️ UX Workshop',     'CAR',     0.12,  15.0, 'HYBRID',        'QUIET',   4,    '2026-03-10T08:15', 'Hybrid car, picking up in Mortsel', e_ux,     '2026-03-09 07:00:00+00', u_robbe,     'Mortsel, Antwerp',          51.1647, 4.4542);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_sofie), (v_tg, u_dries), (v_tg, u_julie);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_robbe, true,  false, '2026-03-09 07:00:00', '2026-03-10 12:00:00'),
    (v_gc, u_sofie, false, false, '2026-03-09 07:30:00', '2026-03-10 12:00:00'),
    (v_gc, u_dries, false, false, '2026-03-09 08:00:00', '2026-03-10 12:00:00'),
    (v_gc, u_julie, false, false, '2026-03-09 08:00:00', '2026-03-10 12:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_robbe, v_gc, 'Got my hybrid out for the UX workshop, 3 seats free!', 'TEXT', false, '2026-03-09 07:00:00'),
    (u_dries, v_gc, 'Joining! Great for CO2.',                              'TEXT', false, '2026-03-09 08:00:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES (u_sofie, u_robbe, 5, 'TRAVELLER', v_tg);

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Hoboken ➡️ Sports Day',      'BICYCLE', 0.0,    8.0, 'ELECTRIC',      'QUIET',   NULL, '2026-02-28T08:00', 'Cycling from Hoboken, easy pace',   e_sports, '2026-02-27 07:00:00+00', u_lucas,     'Hoboken, Antwerp',          51.1769, 4.3662);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_sofie), (v_tg, u_kobe);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_lucas, true,  false, '2026-02-27 07:00:00', '2026-02-28 18:00:00'),
    (v_gc, u_sofie, false, false, '2026-02-27 07:30:00', '2026-02-28 18:00:00'),
    (v_gc, u_kobe,  false, false, '2026-02-27 08:00:00', '2026-02-28 18:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_lucas, v_gc, 'Anyone want to cycle to the sports day? Leaving Hoboken at 8am', 'TEXT', false, '2026-02-27 07:00:00'),
    (u_kobe,  v_gc, 'Great group. Zero emissions too!',                                'TEXT', false, '2026-02-28 17:30:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES (u_sofie, u_lucas, 5, 'TRAVELLER', v_tg);

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Deurne ➡️ Spring Bash',      'CAR',     0.05,  11.0, 'ELECTRIC',      'AVERAGE', 4,    '2026-03-22T20:30', 'Tesla Model 3, leaving from Deurne',e_spring, '2026-03-21 08:00:00+00', u_maxim,     'Deurne, Antwerp',           51.2133, 4.4617);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_lena), (v_tg, u_dries), (v_tg, u_amber);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_maxim, true,  false, '2026-03-21 08:00:00', '2026-03-23 02:00:00'),
    (v_gc, u_lena,  false, false, '2026-03-21 08:30:00', '2026-03-23 02:00:00'),
    (v_gc, u_dries, false, false, '2026-03-21 09:00:00', '2026-03-23 02:00:00'),
    (v_gc, u_amber, false, false, '2026-03-21 09:00:00', '2026-03-23 02:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_maxim, v_gc, 'Party tonight! Taking the Tesla, 3 spots free — leaving Deurne at 20:30', 'TEXT', false, '2026-03-21 08:00:00'),
    (u_lena,  v_gc, 'Best party of the year so far.',                                           'TEXT', false, '2026-03-23 01:45:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES (u_lena, u_maxim, 5, 'TRAVELLER', v_tg);

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Meir ➡️ Algorithm Study',    'WALK',    0.0,    1.8, 'ELECTRIC',      'QUIET',   NULL, '2026-03-15T13:40', 'Meeting at Meir, then walking',     e_algo,   '2026-03-14 13:00:00+00', u_emma,      'Meir, Antwerp',             51.2172, 4.4083);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_robbe), (v_tg, u_julie), (v_tg, u_thomas);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_emma,   true,  false, '2026-03-14 13:00:00', '2026-03-15 17:00:00'),
    (v_gc, u_robbe,  false, false, '2026-03-14 13:15:00', '2026-03-15 17:00:00'),
    (v_gc, u_julie,  false, false, '2026-03-14 13:30:00', '2026-03-15 17:00:00'),
    (v_gc, u_thomas, false, false, '2026-03-14 13:30:00', '2026-03-15 17:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_emma,  v_gc, 'Walking to the library study group, who''s joining?', 'TEXT', false, '2026-03-14 13:00:00'),
    (u_robbe, v_gc, 'I am! The weather looks nice.',                        'TEXT', false, '2026-03-14 13:15:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Wijnegem ➡️ Easter Drinks',  'TRAM',    0.05,   4.5, 'ELECTRIC',      'AVERAGE', NULL, '2026-04-05T17:30', 'Tram 6 from Wijnegem',              e_easter, '2026-04-04 16:00:00+00', u_sofie,     'Wijnegem, Antwerp',         51.2256, 4.5060);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_lena), (v_tg, u_alexander);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_sofie,     true,  false, '2026-04-04 16:00:00', '2026-04-05 23:00:00'),
    (v_gc, u_lena,      false, false, '2026-04-04 16:30:00', '2026-04-05 23:00:00'),
    (v_gc, u_alexander, false, false, '2026-04-04 17:00:00', '2026-04-05 23:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_sofie, v_gc, 'Tram 6 to the Easter drinks! Meeting at 17:30', 'TEXT', false, '2026-04-04 16:00:00'),
    (u_lena,  v_gc, 'What a fun evening!',                           'TEXT', false, '2026-04-05 22:30:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Zurenborg ➡️ Photo Walk',    'BICYCLE', 0.0,    6.5, 'ELECTRIC',      'QUIET',   NULL, '2026-04-18T09:30', 'Cycling from Zurenborg, bring cam', e_photo,  '2026-04-17 09:00:00+00', u_kobe,      'Zurenborg, Antwerp',        51.2069, 4.4283);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_amber), (v_tg, u_hannah), (v_tg, u_finn);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_kobe,   true,  false, '2026-04-17 09:00:00', '2026-04-18 14:00:00'),
    (v_gc, u_amber,  false, false, '2026-04-17 09:30:00', '2026-04-18 14:00:00'),
    (v_gc, u_hannah, false, false, '2026-04-17 10:00:00', '2026-04-18 13:00:00'),
    (v_gc, u_finn,   false, false, '2026-04-17 10:00:00', '2026-04-18 14:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_kobe,  v_gc, 'Cycling to the photo walk, departing Zurenborg at 09:30', 'TEXT', false, '2026-04-17 09:00:00'),
    (u_amber, v_gc, 'This was such a nice group ride.',                         'TEXT', false, '2026-04-18 13:45:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Berchem ➡️ Winter Party',    'CAR',     0.21,   9.0, 'PETROL_DIESEL', 'PACKED',  3,    '2026-01-25T19:45', 'Full car, tight fit but fun!',      e_winter, '2026-01-24 19:00:00+00', u_alexander, 'Oud-Berchem, Antwerp',      51.1956, 4.4308);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_emma), (v_tg, u_nina), (v_tg, u_thomas);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, true,  false, '2026-01-24 19:00:00', '2026-01-26 01:00:00'),
    (v_gc, u_emma,      false, false, '2026-01-24 19:15:00', '2026-01-26 01:00:00'),
    (v_gc, u_nina,      false, false, '2026-01-24 19:30:00', '2026-01-26 01:00:00'),
    (v_gc, u_thomas,    false, false, '2026-01-24 19:30:00', '2026-01-26 01:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Driving to the winter party tonight, who needs a ride?', 'TEXT', false, '2026-01-24 19:00:00'),
    (u_emma,      v_gc, 'Great party! Thanks for driving Alex.',                   'TEXT', false, '2026-01-26 00:45:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES (u_emma, u_alexander, 5, 'TRAVELLER', v_tg);

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Linkeroever ➡️ DevOps',      'BUS',     0.089, 13.0, 'PETROL_DIESEL', 'AVERAGE', NULL, '2026-04-07T13:10', 'Bus 17 from Linkeroever',           e_devops, '2026-04-06 12:00:00+00', u_dries,     'Linkeroever, Antwerp',      51.2211, 4.3839);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_finn), (v_tg, u_robbe), (v_tg, u_kobe);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_dries, true,  false, '2026-04-06 12:00:00', '2026-04-07 18:00:00'),
    (v_gc, u_finn,  false, false, '2026-04-06 12:30:00', '2026-04-07 18:00:00'),
    (v_gc, u_robbe, false, false, '2026-04-06 13:00:00', '2026-04-07 18:00:00'),
    (v_gc, u_kobe,  false, false, '2026-04-06 13:00:00', '2026-04-07 18:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_dries, v_gc, 'Bus 17 to DevOps workshop from Linkeroever at 13:10', 'TEXT', false, '2026-04-06 12:00:00'),
    (u_finn,  v_gc, 'Nice! I''ll join from there.',                        'TEXT', false, '2026-04-06 12:30:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Ekeren ➡️ Valentine',        'CAR',     0.12,   7.0, 'HYBRID',        'QUIET',   2,    '2026-02-14T18:45', 'Picking up in Ekeren',              e_val,    '2026-02-13 18:00:00+00', u_lucas,     'Ekeren, Antwerp',           51.2750, 4.4133);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_julie), (v_tg, u_amber);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_lucas, true,  false, '2026-02-13 18:00:00', '2026-02-14 23:00:00'),
    (v_gc, u_julie, false, false, '2026-02-13 18:30:00', '2026-02-14 23:00:00'),
    (v_gc, u_amber, false, false, '2026-02-13 19:00:00', '2026-02-14 23:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_lucas, v_gc, 'Anyone need a ride to the Valentine social? Leaving from Ekeren', 'TEXT', false, '2026-02-13 18:00:00'),
    (u_julie, v_gc, 'Such a lovely evening, thanks for the lift Lucas.',                'TEXT', false, '2026-02-14 22:30:00');
  INSERT INTO reviews (reviewer_id, reviewee_id, rating, review_type, travel_group_id) VALUES (u_julie, u_lucas, 5, 'TRAVELLER', v_tg);

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Groenplaats ➡️ Council',     'WALK',    0.0,    1.2, 'ELECTRIC',      'QUIET',   NULL, '2026-01-15T09:45', 'Short walk from Groenplaats',       e_cq1,    '2026-01-14 09:00:00+00', u_nina,      'Groenplaats, Antwerp',      51.2208, 4.4006);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_maxim), (v_tg, u_alexander);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_nina,      true,  false, '2026-01-14 09:00:00', '2026-01-15 13:00:00'),
    (v_gc, u_maxim,     false, false, '2026-01-14 09:10:00', '2026-01-15 13:00:00'),
    (v_gc, u_alexander, false, false, '2026-01-14 09:15:00', '2026-01-15 13:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_nina,  v_gc, 'Walking to the council meeting from Groenplaats. 5 min stroll!', 'TEXT', false, '2026-01-14 09:00:00'),
    (u_maxim, v_gc, 'Count me in!',                                                    'TEXT', false, '2026-01-14 09:10:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Centraal ➡️ AI Seminar',     'BUS',     0.089,  8.0, 'ELECTRIC',      'AVERAGE', NULL, '2026-01-20T13:00', 'Bus 8 from Centraal',               e_ai,     '2026-01-20 06:00:00+00', u_alexander, NULL, NULL, NULL);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_thomas);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, true,  false, '2026-01-19 18:00:00', '2026-01-20 16:00:00'),
    (v_gc, u_thomas,    false, false, '2026-01-19 18:30:00', '2026-01-20 16:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Taking bus 8 to the seminar, join me!', 'TEXT', false, '2026-01-19 18:00:00'),
    (u_thomas,    v_gc, 'I''m in, see you at Centraal.',         'TEXT', false, '2026-01-19 18:15:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Centraal ➡️ Cloud',          'BUS',     0.089, 12.0, 'ELECTRIC',      'PACKED',  NULL, '2026-02-18T12:00', 'Bus 23, very packed today',         e_cloud,  '2026-02-18 06:00:00+00', u_alexander, NULL, NULL, NULL);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_emma), (v_tg, u_lena);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, true,  false, '2026-02-17 09:00:00', '2026-02-18 15:30:00'),
    (v_gc, u_emma,      false, false, '2026-02-17 09:30:00', '2026-02-18 15:30:00'),
    (v_gc, u_lena,      false, false, '2026-02-17 10:00:00', '2026-02-18 15:30:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Bus 23 to the cloud masterclass tomorrow, 2 spots free', 'TEXT', false, '2026-02-17 09:00:00'),
    (u_emma,      v_gc, 'Perfect, I will join!',                                   'TEXT', false, '2026-02-17 09:30:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Linkeroever ➡️ Council',     'BUS',     0.089,  6.5, 'ELECTRIC',      'QUIET',   NULL, '2026-03-05T09:30', 'Bus 16 from Linkeroever',           e_cq1,    '2026-03-05 06:00:00+00', u_alexander, NULL, NULL, NULL);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_robbe);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, true,  false, '2026-03-04 17:00:00', '2026-03-05 12:00:00'),
    (v_gc, u_robbe,     false, false, '2026-03-04 17:30:00', '2026-03-05 12:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Bus 16 tomorrow for the council meeting, join me',  'TEXT', false, '2026-03-04 17:00:00'),
    (u_robbe,     v_gc, 'Great, I take that bus too normally.',               'TEXT', false, '2026-03-04 17:30:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Merksem ➡️ Budget Session',  'BUS',     0.089, 10.0, 'ELECTRIC',      'AVERAGE', NULL, '2026-04-10T10:30', 'Bus 4 from Merksem',                e_budget, '2026-04-10 06:00:00+00', u_alexander, NULL, NULL, NULL);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_finn), (v_tg, u_dries);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, true,  false, '2026-04-09 14:00:00', '2026-04-10 13:00:00'),
    (v_gc, u_finn,      false, false, '2026-04-09 14:30:00', '2026-04-10 13:00:00'),
    (v_gc, u_dries,     false, false, '2026-04-09 15:00:00', '2026-04-10 13:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Bus 4 from Merksem to the budget session, 2 spots', 'TEXT', false, '2026-04-09 14:00:00'),
    (u_finn,      v_gc, 'Adding myself!',                                     'TEXT', false, '2026-04-09 14:30:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Centraal ➡️ Sports Day',     'BUS',     0.089,  9.0, 'ELECTRIC',      'AVERAGE', NULL, '2026-05-15T08:45', 'Bus 17 direct to Sportpaleis',      e_sports, '2026-05-15 06:00:00+00', u_alexander, NULL, NULL, NULL);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_kobe);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, true,  false, '2026-05-14 19:00:00', '2026-05-15 18:00:00'),
    (v_gc, u_kobe,      false, false, '2026-05-14 19:30:00', '2026-05-15 18:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Bus 17 to Sportpaleis tomorrow morning', 'TEXT', false, '2026-05-14 19:00:00'),
    (u_kobe,      v_gc, 'Joining! See you at the stop.',           'TEXT', false, '2026-05-14 19:30:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Meir ➡️ AI Seminar',         'WALK',    0.0,    2.0, 'ELECTRIC',      'QUIET',   NULL, '2026-01-10T13:30', 'Short walk from Meir',              e_ai,     '2026-01-10 06:00:00+00', u_alexander, NULL, NULL, NULL);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_nina);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, true,  false, '2026-01-09 12:00:00', '2026-01-10 16:00:00'),
    (v_gc, u_nina,      false, false, '2026-01-09 12:30:00', '2026-01-10 16:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Walking from Meir to the seminar, only 20 min', 'TEXT', false, '2026-01-09 12:00:00'),
    (u_nina,      v_gc, 'Love it, will join you.',                        'TEXT', false, '2026-01-09 12:30:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Groenplaats ➡️ Council',     'WALK',    0.0,    1.5, 'ELECTRIC',      'QUIET',   NULL, '2026-02-20T10:30', 'Stroll from Groenplaats',           e_cq1,    '2026-02-20 06:00:00+00', u_alexander, NULL, NULL, NULL);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_sofie), (v_tg, u_kobe);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, true,  false, '2026-02-19 16:00:00', '2026-02-20 13:00:00'),
    (v_gc, u_sofie,     false, false, '2026-02-19 16:30:00', '2026-02-20 13:00:00'),
    (v_gc, u_kobe,      false, false, '2026-02-19 17:00:00', '2026-02-20 13:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Anyone want to walk to the council meeting? Only 15 min', 'TEXT', false, '2026-02-19 16:00:00'),
    (u_sofie,     v_gc, 'Yes! Weather looks good.',                                 'TEXT', false, '2026-02-19 16:30:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Park ➡️ Cloud',              'WALK',    0.0,    3.0, 'ELECTRIC',      'QUIET',   NULL, '2026-03-20T13:30', 'Walk through the park',             e_cloud,  '2026-03-20 06:00:00+00', u_alexander, NULL, NULL, NULL);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_amber);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, true,  false, '2026-03-19 11:00:00', '2026-03-20 15:30:00'),
    (v_gc, u_amber,     false, false, '2026-03-19 11:30:00', '2026-03-20 15:30:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Walking through the park to the lecture, nice route', 'TEXT', false, '2026-03-19 11:00:00'),
    (u_amber,     v_gc, 'That sounds great, I will join!',                      'TEXT', false, '2026-03-19 11:30:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('Schelde ➡️ Budget Session',  'WALK',    0.0,    2.5, 'ELECTRIC',      'QUIET',   NULL, '2026-04-20T10:00', 'Walk along the Schelde',            e_budget, '2026-04-20 06:00:00+00', u_alexander, NULL, NULL, NULL);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_lucas);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, true,  false, '2026-04-19 17:00:00', '2026-04-20 12:00:00'),
    (v_gc, u_lucas,     false, false, '2026-04-19 17:30:00', '2026-04-20 12:00:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Walking along the Schelde to the budget meeting', 'TEXT', false, '2026-04-19 17:00:00'),
    (u_lucas,     v_gc, 'Beautiful route, I am in!',                       'TEXT', false, '2026-04-19 17:30:00');

  SELECT gc, tg INTO v_gc, v_tg FROM mk_tg('KdG Morning Walk',          'WALK',    0.0,    1.8, 'ELECTRIC',      'QUIET',   NULL, '2026-05-22T08:30', 'Morning walk, good weather',        e_sports, '2026-05-22 06:00:00+00', u_alexander, NULL, NULL, NULL);
  INSERT INTO travel_group_members (travel_group_id, user_id) VALUES (v_tg, u_thomas), (v_tg, u_emma);
  INSERT INTO group_chat_members (group_chat_id, user_id, is_admin, is_hidden, joined_at, last_read_at) VALUES
    (v_gc, u_alexander, true,  false, '2026-05-21 20:00:00', '2026-05-22 09:30:00'),
    (v_gc, u_thomas,    false, false, '2026-05-21 20:30:00', '2026-05-22 09:30:00'),
    (v_gc, u_emma,      false, false, '2026-05-21 21:00:00', '2026-05-22 09:30:00');
  INSERT INTO messages (sender_id, group_chat_group_chat_id, content, message_type, deleted, sent_at) VALUES
    (u_alexander, v_gc, 'Morning walk to KdG tomorrow, 08:30, who is joining?', 'TEXT', false, '2026-05-21 20:00:00'),
    (u_emma,      v_gc, 'Me too, see you there.',                                'TEXT', false, '2026-05-21 21:00:00');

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
