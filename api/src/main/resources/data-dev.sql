
-- País: United States
INSERT INTO countries (id, name, country_code_alpha2, country_code_alpha3)
VALUES (1, 'United States', 'US', 'USA');

-- Texto relacionado ao país (Country Text)
INSERT INTO texts (id)
VALUES (1);

UPDATE countries
SET text_id = 1
WHERE id = 1;

-- Estado: California
INSERT INTO states (id, name, country_id, initial_postal_code_range, final_postal_code_range)
VALUES (1, 'California', 1, 0, 0);

-- Texto relacionado ao estado (State Text)
INSERT INTO texts (id)
VALUES (2);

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

UPDATE cities
SET text_id = 3
WHERE id = 1;

-- Distrito: Coool
INSERT INTO districts (id, name, city_id)
VALUES (1, 'Coool', 1);

-- Texto relacionado ao distrito (District Text)
INSERT INTO texts (id)
VALUES (4);

UPDATE districts
SET text_id = 4
WHERE id = 1;

-- Nacionalidade: American
INSERT INTO nationalities (id, name, country_id)
VALUES (1, 'American', 1);

-- Texto relacionado à nacionalidade (Nationality Text)
INSERT INTO texts (id)
VALUES (5);

UPDATE nationalities
SET text_id = 5
WHERE id = 1;

-- Seção: Section
INSERT INTO sections (id, name)
VALUES (1, 'Section');

-- Texto relacionado à seção (Section Text)
INSERT INTO texts (id)
VALUES (6);

UPDATE sections
SET text_id = 6
WHERE id = 1;

-- Divisão: Division
INSERT INTO divisions (id, name, section_id)
VALUES (1, 'Division', 1);

-- Texto relacionado à divisão (Division Text)
INSERT INTO texts (id)
VALUES (7);

UPDATE divisions
SET text_id = 7
WHERE id = 1;

-- Categoria: Category
INSERT INTO categories (id, name, division_id)
VALUES (1, 'Category', 1);

-- Texto relacionado à categoria (Category Text)
INSERT INTO texts (id)
VALUES (8);

UPDATE categories
SET text_id = 8
WHERE id = 1;
