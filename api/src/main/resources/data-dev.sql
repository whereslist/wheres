-- Linguagens
INSERT INTO languages (language_id, language_name)
VALUES ('en-US', 'English (America)'),
       ('es-es', 'Español (España)'),
       ('es-la', 'Español'),
       ('pt-BR', 'Português Brasileiro');

-- País: United States
INSERT INTO countries (id, name, country_code_alpha2, country_code_alpha3)
VALUES (1, 'United States', 'US', 'USA'),
       (2, 'Brazil', 'BR', 'BRA'),
       (3, 'Spain', 'ES', 'ESP'),
       (4, 'Argentina', 'AR', 'ARG');

-- Texto relacionado ao país (Country Text)
INSERT INTO texts (id)
VALUES (1);

-- Traduções Países
INSERT INTO translations(id, text_id, name, language_id)
VALUES (1, 1, 'Estados Unidos', 'pt-BR');

UPDATE countries
SET text_id = 1
WHERE id = 1;

-- Estado: California
INSERT INTO states (id, name, country_id, initial_postal_code_range, final_postal_code_range)
VALUES (1, 'California', 1, 0, 0);

-- Texto relacionado ao estado (State Text)
INSERT INTO texts (id)
VALUES (2);

-- Traduções States
INSERT INTO translations(id, text_id, name, language_id)
VALUES (2, 2, 'Califórnia', 'pt-BR');

UPDATE states
SET text_id = 2
WHERE id = 1;

-- Fuso horário: America/Los_Angeles
INSERT INTO timezones (id, name)
VALUES (1, 'America/Los_Angeles');

-- Cidade: Coolsville
INSERT INTO cities (id, name, state_id, time_zone_id)
VALUES (1, 'Coolsville', 1, 1);

-- Texto relacionado à cidade (City Text)
INSERT INTO texts (id)
VALUES (3);

-- Traduções Cities
INSERT INTO translations(id, text_id, name, language_id)
VALUES (3, 3, 'Vilalegal', 'pt-BR');

UPDATE cities
SET text_id = 3
WHERE id = 1;

-- Distrito: Coool
INSERT INTO districts (id, name, city_id)
VALUES (1, 'Coool', 1);

-- Texto relacionado ao distrito (District Text)
INSERT INTO texts (id)
VALUES (4);

-- Traduções Cities
INSERT INTO translations(id, text_id, name, language_id)
VALUES (4, 4, 'Legaaal', 'pt-BR');

UPDATE districts
SET text_id = 4
WHERE id = 1;

-- Nacionalidade: American
INSERT INTO nationalities (id, name, country_id)
VALUES (1, 'American', 1);

-- Texto relacionado à nacionalidade (Nationality Text)
INSERT INTO texts (id)
VALUES (5);

-- Traduções Cities
INSERT INTO translations(id, text_id, name, language_id)
VALUES (5, 5, 'Americano', 'pt-BR');

UPDATE nationalities
SET text_id = 5
WHERE id = 1;

-- Seção: Section
INSERT INTO category_sections (id, name)
VALUES (1, 'Agriculture'),
       (2, 'Water'),
       (3, 'Hospitality'),
       (4, 'Food and Drinks'),
       (5, 'Rental'),
       (6, 'Arts'),
       (7, 'Public Admin'),
       (8, 'Real Estate'),
       (9, 'Electricity'),
       (10, 'Employment'),
       (11, 'Office'),
       (12, 'Manufacturing'),
       (13, 'Communication'),
       (14, 'Mining'),
       (15, 'Organizations'),
       (16, 'International'),
       (17, 'Wholesale Retail'),
       (18, 'Vehicle Repair'),
       (19, 'Construction'),
       (20, 'Education'),
       (21, 'Building Services'),
       (22, 'General Services'),
       (23, 'Farming'),
       (24, 'Professions'),
       (25, 'Health'),
       (26, 'Security'),
       (27, 'Finance'),
       (28, 'Transport'),
       (29, 'Tourism');

-- Texto relacionado à seção (Section Text)
INSERT INTO texts (id)
VALUES (6),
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
       (34);

-- Traduções Cities
INSERT INTO translations(id, text_id, name, language_id)
VALUES (6, 6, 'Agricultura', 'pt-BR'),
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
       (34, 34, 'Turismo', 'pt-BR');

UPDATE category_sections
SET text_id = 6
WHERE id = 1;

UPDATE category_sections
SET text_id = 7
WHERE id = 2;

UPDATE category_sections
SET text_id = 8
WHERE id = 3;

UPDATE category_sections
SET text_id = 9
WHERE id = 4;

UPDATE category_sections
SET text_id = 10
WHERE id = 5;

UPDATE category_sections
SET text_id = 11
WHERE id = 6;

UPDATE category_sections
SET text_id = 12
WHERE id = 7;

UPDATE category_sections
SET text_id = 13
WHERE id = 8;

UPDATE category_sections
SET text_id = 14
WHERE id = 9;

UPDATE category_sections
SET text_id = 15
WHERE id = 10;

UPDATE category_sections
SET text_id = 16
WHERE id = 11;

UPDATE category_sections
SET text_id = 17
WHERE id = 12;

UPDATE category_sections
SET text_id = 18
WHERE id = 13;

UPDATE category_sections
SET text_id = 19
WHERE id = 14;

UPDATE category_sections
SET text_id = 20
WHERE id = 15;

UPDATE category_sections
SET text_id = 21
WHERE id = 16;

UPDATE category_sections
SET text_id = 22
WHERE id = 17;

UPDATE category_sections
SET text_id = 23
WHERE id = 18;

UPDATE category_sections
SET text_id = 24
WHERE id = 19;

UPDATE category_sections
SET text_id = 25
WHERE id = 20;

UPDATE category_sections
SET text_id = 26
WHERE id = 21;

UPDATE category_sections
SET text_id = 27
WHERE id = 22;

UPDATE category_sections
SET text_id = 28
WHERE id = 23;

UPDATE category_sections
SET text_id = 29
WHERE id = 24;

UPDATE category_sections
SET text_id = 30
WHERE id = 25;

UPDATE category_sections
SET text_id = 31
WHERE id = 26;

UPDATE category_sections
SET text_id = 32
WHERE id = 27;

UPDATE category_sections
SET text_id = 33
WHERE id = 28;

UPDATE category_sections
SET text_id = 34
WHERE id = 29;

-- Divisão: Division
INSERT INTO category_divisions (id, name, category_section_id)
VALUES (1, 'Division', 1);

-- Texto relacionado à divisão (Division Text)
INSERT INTO texts (id)
VALUES (35);

-- Traduções Cities
INSERT INTO translations(id, text_id, name, language_id)
VALUES (35, 35, 'Divisão', 'pt-BR');

UPDATE category_divisions
SET text_id = 35
WHERE id = 1;

-- Categoria: Category
INSERT INTO categories (id, name, category_division_id)
VALUES (1, 'Agriculture', 1),
       (2, 'Water', 1);

-- Texto relacionado à categoria (Category Text)
INSERT INTO texts (id)
VALUES (36),
       (37);

-- Inserir traduções para o português a partir de text_id = 8
INSERT INTO translations (id, text_id, name, language_id)
VALUES (36, 36, 'Agricultura', 'pt-BR'),
       (37, 37, 'Água', 'pt-BR');

UPDATE categories
SET text_id = 36
WHERE id = 1;

UPDATE categories
SET text_id = 37
WHERE id = 2;