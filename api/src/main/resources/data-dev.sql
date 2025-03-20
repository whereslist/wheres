-- Texts
INSERT INTO texts (id)
VALUES (1),
       (2),
       (3),
       (4),
       (5),
       (6),
       (7),
       (8),
       (9),
       (10),
       (11),
       (12),
       (13),
       (14),
       (15),
       (16),
       (17),
       (18),
       (19),
       (20),
       (21),
       (22),
       (23),
       (24),
       (25),
       (26),
       (27),
       (28),
       (29),
       (30),
       (31),
       (32),
       (33),
       (34),
       (35),
       (36),
       (37);

-- Languages
INSERT INTO languages (language_id, language_name)
VALUES ('en-US', 'English (America)'),
       ('pt-BR', 'Português Brasileiro');

-- Translations
INSERT INTO translations(id, text_id, name, language_id)
VALUES (1, 1, 'Estados Unidos', 'pt-BR'),
       (2, 2, 'Califórnia', 'pt-BR'),
       (3, 3, 'Vilalegal', 'pt-BR'),
       (4, 4, 'Legaaal', 'pt-BR'),
       (5, 5, 'Americano', 'pt-BR'),
       (6, 6, 'Agricultura', 'pt-BR'),
       (7, 7, 'Água', 'pt-BR'),
       (8, 8, 'Hospitalidade', 'pt-BR'),
       (9, 9, 'Alimentos e Bebidas', 'pt-BR'),
       (10, 10, 'Aluguel', 'pt-BR'),
       (11, 11, 'Artes', 'pt-BR'),
       (12, 12, 'Administração Pública', 'pt-BR'),
       (13, 13, 'Imóveis', 'pt-BR'),
       (14, 14, 'Eletricidade', 'pt-BR'),
       (15, 15, 'Emprego', 'pt-BR'),
       (16, 16, 'Escritório', 'pt-BR'),
       (17, 17, 'Manufatura', 'pt-BR'),
       (18, 18, 'Comunicação', 'pt-BR'),
       (19, 19, 'Mineração', 'pt-BR'),
       (20, 20, 'Organizações', 'pt-BR'),
       (21, 21, 'Internacional', 'pt-BR'),
       (22, 22, 'Atacado e Varejo', 'pt-BR'),
       (23, 23, 'Reparo de Veículos', 'pt-BR'),
       (24, 24, 'Construção', 'pt-BR'),
       (25, 25, 'Educação', 'pt-BR'),
       (26, 26, 'Serviços de Construção', 'pt-BR'),
       (27, 27, 'Serviços Gerais', 'pt-BR'),
       (28, 28, 'Pecuária', 'pt-BR'),
       (29, 29, 'Profissões', 'pt-BR'),
       (30, 30, 'Saúde', 'pt-BR'),
       (31, 31, 'Segurança', 'pt-BR'),
       (32, 32, 'Finanças', 'pt-BR'),
       (33, 33, 'Transporte', 'pt-BR'),
       (34, 34, 'Turismo', 'pt-BR'),
       (35, 35, 'Divisão', 'pt-BR'),
       (36, 36, 'Agricultura', 'pt-BR'),
       (37, 37, 'Água', 'pt-BR');

-- Timezones
INSERT INTO timezones (id, name)
VALUES (1, 'America/Los_Angeles');

-- Countries
INSERT INTO countries (id, name, country_code_alpha2, country_code_alpha3, text_id)
VALUES (1, 'United States', 'US', 'USA', 1),
       (2, 'Brazil', 'BR', 'BRA', null),
       (3, 'Spain', 'ES', 'ESP', null),
       (4, 'Argentina', 'AR', 'ARG', null);

-- States
INSERT INTO states (id, name, country_id, initial_postal_code_range, final_postal_code_range, text_id)
VALUES (1, 'California', 1, 0, 0, 2);

-- Cities
INSERT INTO cities (id, name, state_id, time_zone_id, text_id)
VALUES (1, 'Coolsville', 1, 1, 3);

-- Districts
INSERT INTO districts (id, name, city_id, text_id)
VALUES (1, 'Coool', 1, 4);

-- Nationalities
INSERT INTO nationalities (id, name, country_id, text_id)
VALUES (1, 'American', 1, 5);

-- Sections
INSERT INTO category_sections (id, name, text_id)
VALUES (1, 'Agriculture', 6),
       (2, 'Water', 7),
       (3, 'Hospitality', 8),
       (4, 'Food and Drinks', 9),
       (5, 'Rental', 10),
       (6, 'Arts', 11),
       (7, 'Public Admin', 12),
       (8, 'Real Estate', 13),
       (9, 'Electricity', 14),
       (10, 'Employment', 15),
       (11, 'Office', 16),
       (12, 'Manufacturing', 17),
       (13, 'Communication', 18),
       (14, 'Mining', 19),
       (15, 'Organizations', 20),
       (16, 'International', 21),
       (17, 'Wholesale Retail', 22),
       (18, 'Vehicle Repair', 23),
       (19, 'Construction', 24),
       (20, 'Education', 25),
       (21, 'Building Services', 26),
       (22, 'General Services', 27),
       (23, 'Farming', 28),
       (24, 'Professions', 29),
       (25, 'Health', 30),
       (26, 'Security', 31),
       (27, 'Finance', 32),
       (28, 'Transport', 33),
       (29, 'Tourism', 34);

-- Divisions
INSERT INTO category_divisions (id, name, category_section_id, text_id)
VALUES (1, 'Division', 1, 35);

-- Categories
INSERT INTO categories (id, name, category_division_id, text_id)
VALUES (1, 'Agriculture', 1, 36),
       (2, 'Water', 1, 37);
