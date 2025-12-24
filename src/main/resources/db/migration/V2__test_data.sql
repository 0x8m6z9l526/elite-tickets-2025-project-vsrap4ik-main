INSERT INTO "event_address" ("address_name", "city", "street", "building", "floor", "room")
VALUES
    ('Концертный зал "Олимпийский"', 'Москва', 'Олимпийский проспект', '16', '1', 'Главный зал'),
    ('Стадион "Лужники"', 'Москва', 'Лужники', '24', '1', 'Арена'),
    ('БКЗ "Октябрьский"', 'Санкт-Петербург', 'Лиговский проспект', '6', '1', 'Большой зал');

INSERT INTO "ticket_tiers" ("tier_title", "img_template")
VALUES
    ('Стандарт', 'standard_template.png'),
    ('VIP', 'vip_template.png'),
    ('Фан-зона', 'fan_template.png');

INSERT INTO "events" ("title", "description", "address_id", "start_time", "end_time", "age_restriction", "document_required", "ticket_limit")
VALUES
    ('Рок-фестиваль 2026', 'Главный рок-фестиваль года с участием лучших групп', 1, '2026-07-15 18:00:00', '2026-07-15 23:00:00', 'TEEN', false, 5000),
    ('Футбольный матч: Спартак - Зенит', 'Чемпионат России по футболу', 2, '2026-03-20 19:00:00', '2026-03-20 21:00:00', 'ANYONE', false, 80000),
    ('Симфонический оркестр', 'Классическая музыка в исполнении Санкт-Петербургского оркестра', 3, '2026-02-14 19:00:00', '2026-02-14 22:00:00', 'ANYONE', false, 2000),
    ('Stand-Up вечер 18+', 'Юмористическое шоу для взрослых', 1, '2026-04-01 20:00:00', '2026-04-01 23:00:00', 'ADULT', true, 500);

INSERT INTO "event_tier_info" ("event_id", "ticket_tier_id", "price", "tier_desc")
VALUES
    (1, 1, 3000, 'Стандартный билет на рок-фестиваль'),
    (1, 2, 10000, 'VIP-билет с доступом в лаунж-зону'),
    (1, 3, 5000, 'Билет в фан-зону у сцены'),
    (2, 1, 1500, 'Стандартный билет на футбол'),
    (2, 2, 8000, 'VIP-ложа'),
    (3, 1, 2000, 'Стандартный билет'),
    (3, 2, 6000, 'VIP-места в партере'),
    (4, 1, 2500, 'Входной билет');

INSERT INTO "account" ("id", "email", "password")
VALUES
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'test@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqFVP1XGNHfIiCX.jFCN1Y5xSiJ1q');

INSERT INTO "user_authority" ("account_id", "authority_id")
VALUES
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 1);

INSERT INTO "customer" ("account_id", "last_name", "first_name", "birthday", "gender")
VALUES
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Иванов', 'Иван', '1990-05-15', 'MALE');
