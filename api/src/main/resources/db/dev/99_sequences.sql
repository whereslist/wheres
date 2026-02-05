-- Reset sequences for tables with manual ID inserts
ALTER TABLE cities ALTER COLUMN id RESTART WITH 2;