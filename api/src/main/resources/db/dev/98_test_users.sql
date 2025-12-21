-- =========== ACCOUNTS ===========
INSERT INTO accounts (id, username, password, first_name, last_name, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, is_enabled)
VALUES ('425a1323-1353-4c73-8d14-a6d6720bfee6', 'johndoe@email.com', '$2a$10$WFBFe5zcKg9epdX18P2cvOkbCt3oCycI8jw.FhOhwnMbY2wdlr7.2', 'John', 'Doe', true, true, true, true);

-- =========== ALIASES ===========
INSERT INTO aliases (id, alias_name, alias_type)
VALUES (1, 'johndoe', 'PERSON');

-- =========== PERSONS ===========
INSERT INTO persons (id, name, description, photo_url, alias_id, account_id, created_at, expires_at)
VALUES ('21bb4747-d716-45da-951f-a950c1270414', 'John Doe', 'Default developer account profile', null, 1, '425a1323-1353-4c73-8d14-a6d6720bfee6', '2025-10-08', '2035-10-08');

-- =========== ACCOUNT SECURITY DETAILS ===========
INSERT INTO account_security_details (id, account_id, date_of_birth, gender, nationality_id, pin_code)
VALUES (1, '425a1323-1353-4c73-8d14-a6d6720bfee6', '1990-05-15', 0, 'f07044bc-526b-4f6d-bbdc-da025f792251', null);

-- =========== ACCOUNT PREFERENCES ===========
INSERT INTO account_preferences (id, account_id, language_id)
VALUES (1, '425a1323-1353-4c73-8d14-a6d6720bfee6', 'en-US');

-- =========== ACCOUNT ROLES ===========
INSERT INTO account_roles (account_id, roles)
VALUES ('425a1323-1353-4c73-8d14-a6d6720bfee6', 'ROLE_USER');