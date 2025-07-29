-- Texts
INSERT INTO texts (id, default_text)
VALUES (1, 'United States'),
       (2, 'Brazil'),
       (3, 'Spain'),
       (4, 'Argentina'),
       (5, 'California'),
       (6, 'Coolsville'),
       (7, 'Coool'),
       (8, 'American'),
       (9, 'Agriculture'),
       (10, 'Water'),
       (11, 'Hospitality'),
       (12, 'Food and Drinks'),
       (13, 'Rental'),
       (14, 'Arts'),
       (15, 'Public Admin'),
       (16, 'Real Estate'),
       (17, 'Electricity'),
       (18, 'Employment'),
       (19, 'Office'),
       (20, 'Manufacturing'),
       (21, 'Communication'),
       (22, 'Mining'),
       (23, 'Organizations'),
       (24, 'International'),
       (25, 'Wholesale Retail'),
       (26, 'Vehicle Repair'),
       (27, 'Construction'),
       (28, 'Education'),
       (29, 'Building Services'),
       (30, 'General Services'),
       (31, 'Farming'),
       (32, 'Professions'),
       (33, 'Health'),
       (34, 'Security'),
       (35, 'Finance'),
       (36, 'Transport'),
       (37, 'Tourism'),
       (38, 'Agriculture'),
       (39, 'Water');

-- Languages
INSERT INTO languages (language_id, language_name)
VALUES ('en-US', 'English (America)'),
       ('pt-BR', 'Português Brasileiro');

-- Translations
INSERT INTO translations(id, text_id, language_id)
VALUES (1, 1, 'pt-BR'),
       (2, 2, 'pt-BR'),
       (3, 3, 'pt-BR'),
       (4, 4, 'pt-BR'),
       (5, 5, 'pt-BR'),
       (6, 6, 'pt-BR'),
       (7, 7, 'pt-BR'),
       (8, 8, 'pt-BR'),
       (9, 9, 'pt-BR'),
       (10, 10, 'pt-BR'),
       (11, 11, 'pt-BR'),
       (12, 12, 'pt-BR'),
       (13, 13, 'pt-BR'),
       (14, 14, 'pt-BR'),
       (15, 15, 'pt-BR'),
       (16, 16, 'pt-BR'),
       (17, 17, 'pt-BR'),
       (18, 18, 'pt-BR'),
       (19, 19, 'pt-BR'),
       (20, 20, 'pt-BR'),
       (21, 21, 'pt-BR'),
       (22, 22, 'pt-BR'),
       (23, 23, 'pt-BR'),
       (24, 24, 'pt-BR'),
       (25, 25, 'pt-BR'),
       (26, 26, 'pt-BR'),
       (27, 27, 'pt-BR'),
       (28, 28, 'pt-BR'),
       (29, 29, 'pt-BR'),
       (30, 30, 'pt-BR'),
       (31, 31, 'pt-BR'),
       (32, 32, 'pt-BR'),
       (33, 33, 'pt-BR'),
       (34, 34, 'pt-BR'),
       (35, 35, 'pt-BR');

-- Timezones
INSERT INTO timezones (id, name)
VALUES (1, 'America/Los_Angeles');

-- Countries
INSERT INTO countries (id, country_code_alpha2, country_code_alpha3, text_id)
VALUES (1, 'US', 'USA', 1),
       (2, 'BR', 'BRA', 2),
       (3, 'ES', 'ESP', 3),
       (4, 'AR', 'ARG', 4);

-- States
INSERT INTO states (id, country_id, initial_postal_code_range, final_postal_code_range, text_id)
VALUES (1, 1, 0, 0, 5);

-- Cities
INSERT INTO cities (id, state_id, time_zone_id, text_id)
VALUES (1, 1, 1, 6);

-- Districts
INSERT INTO districts (id, city_id, text_id)
VALUES (1, 1, 7);

-- Nationalities
INSERT INTO nationalities (id, country_id, text_id)
VALUES (1, 1, 8);

-- Sections
INSERT INTO section_categories (id, text_id)
VALUES (1, 9),
       (2, 10),
       (3, 11),
       (4, 12),
       (5, 13),
       (6, 14),
       (7, 15),
       (8, 16),
       (9, 17),
       (10, 18),
       (11, 19),
       (12, 20),
       (13, 21),
       (14, 22),
       (15, 23),
       (16, 24),
       (17, 25),
       (18, 26),
       (19, 27),
       (20, 28),
       (21, 29),
       (22, 30),
       (23, 31),
       (24, 32),
       (25, 33),
       (26, 34),
       (27, 35),
       (28, 36),
       (29, 37);

-- Categories
INSERT INTO categories (id, section_category_id, text_id)
VALUES (1, 1, 38),
       (2, 2, 39);