-- =========== TEXTS FOR SECTION CATEGORIES ===========
INSERT INTO texts (id, default_text)
VALUES ('858e2ea0-0aa6-478a-b183-a80dabba24c5', 'Agriculture'),
       ('df5a0ba4-e703-4ba5-afbb-f8f03f830b0e', 'Water'),
       ('7bd2950a-d96d-49db-8cbb-248880cdfe3e', 'Hospitality'),
       ('1501bb05-621f-486e-9cd7-256126cbf342', 'Food and Drinks'),
       ('de9b3c05-1caa-4e9d-b66c-6360e8d0bc21', 'Rental'),
       ('37254755-9d92-4b64-80c6-e433a060a1d5', 'Arts'),
       ('c6bea1d1-9443-4666-b209-6e280faa3b3c', 'Public Admin'),
       ('73a91f47-8c00-44e1-ba62-374d93f76610', 'Real Estate'),
       ('1e62fdc7-182e-4eb8-a916-65a48a1f4a0a', 'Electricity'),
       ('6c13a038-78b8-4894-b68a-79136d37af65', 'Employment'),
       ('775686b5-f049-4cac-a950-a563c899d484', 'Office'),
       ('b0ab1fe7-d60a-4a24-aa69-819dd015c751', 'Manufacturing'),
       ('21aeab60-2fd3-4539-b711-23210c83c618', 'Communication'),
       ('59d58eec-cd74-4505-97b5-043d66f0813b', 'Mining'),
       ('2d40e83b-b967-47cc-97f1-1dd21a2b8e8e', 'Organizations'),
       ('5b6ddcbc-b6b8-4b11-a64e-2ffcf675e726', 'International'),
       ('f18434bc-d381-467c-8f14-da77a88be31a', 'Wholesale Retail'),
       ('ada1cd2e-3e1c-47de-8bd0-5b1e4875c31a', 'Vehicle Repair'),
       ('e6a1da39-9baf-4c71-ac40-28108bc9363e', 'Construction'),
       ('ae97d0ab-e7d4-414e-811f-4e37c44cffa8', 'Education'),
       ('58efba3a-cb87-4e88-ba9f-6f9308ad0bf9', 'Building Services'),
       ('2e37971f-acea-48f0-a1c1-f40bff450847', 'General Services'),
       ('6d5dc676-c8fa-48fa-82fd-84071f4ffc12', 'Farming'),
       ('92e37fe8-39bf-43c7-8f29-f47094f4436c', 'Professions'),
       ('bdfc6e3f-b592-4991-add2-b8c4d0e10822', 'Health'),
       ('3bb7d45f-c57e-40ab-81fa-453b44cef542', 'Security'),
       ('0372df52-227f-47c6-9717-85d4231c7f17', 'Finance'),
       ('fc8efe08-dc11-4266-b7c3-3cd5d38f35cd', 'Transport'),
       ('4feef796-e6af-43ee-8dee-0be8e3096840', 'Tourism');

-- =========== TRANSLATIONS FOR CATEGORY SECTIONS (pt-BR) ===========
INSERT INTO translations(id, language_id, text_id, name)
VALUES ('40ed11fb-7396-450d-bdb9-d58c1417ad58', 'pt-BR', '858e2ea0-0aa6-478a-b183-a80dabba24c5', 'Agricultura'),
       ('c7fbba64-a286-457b-8e92-bacb35af0b7e', 'pt-BR', 'df5a0ba4-e703-4ba5-afbb-f8f03f830b0e', 'Água'),
       ('5fa8d34d-9656-415e-a519-58354f3d1067', 'pt-BR', '7bd2950a-d96d-49db-8cbb-248880cdfe3e', 'Hospitalidade'),
       ('b37e09eb-00e6-4f9a-91bd-7a8e37ae972b', 'pt-BR', '1501bb05-621f-486e-9cd7-256126cbf342', 'Alimentos e Bebidas'),
       ('707f7cf6-77b2-4fd9-ab7b-61e6c5237f94', 'pt-BR', 'de9b3c05-1caa-4e9d-b66c-6360e8d0bc21', 'Aluguel'),
       ('406b43bb-3ab3-41c4-b8aa-d0d5c1fc66ab', 'pt-BR', '37254755-9d92-4b64-80c6-e433a060a1d5', 'Artes'),
       ('fa646ee5-5cad-4a32-be2b-2950a8d7cdc5', 'pt-BR', 'c6bea1d1-9443-4666-b209-6e280faa3b3c','Administração Pública'),
       ('5dc43673-9847-420a-9fbf-ee4406c87edb', 'pt-BR', '73a91f47-8c00-44e1-ba62-374d93f76610', 'Imóveis'),
       ('502f0780-1bb4-4e2d-afb6-0b1b9032c201', 'pt-BR', '1e62fdc7-182e-4eb8-a916-65a48a1f4a0a', 'Eletricidade'),
       ('40d69a36-6a92-4c4a-be2e-391df54d64d0', 'pt-BR', '6c13a038-78b8-4894-b68a-79136d37af65', 'Emprego'),
       ('f36de20b-f2a7-4760-95f6-6eceef9b2bb1', 'pt-BR', '775686b5-f049-4cac-a950-a563c899d484', 'Escritório'),
       ('4c18e53d-9bfc-4a8a-b997-ebe3fff1a805', 'pt-BR', 'b0ab1fe7-d60a-4a24-aa69-819dd015c751', 'Manufatura'),
       ('299353fc-1cf7-488c-a979-b1a92cf082c7', 'pt-BR', '21aeab60-2fd3-4539-b711-23210c83c618', 'Comunicação'),
       ('4a9b1d61-a20d-419f-bef8-e500a99e358f', 'pt-BR', '59d58eec-cd74-4505-97b5-043d66f0813b', 'Mineração'),
       ('fe9bdca0-0a8f-41f7-89b3-cf3bc16d68d7', 'pt-BR', '2d40e83b-b967-47cc-97f1-1dd21a2b8e8e', 'Organizações'),
       ('c69415fb-6b48-4cae-aa5d-202b1dbfc123', 'pt-BR', '5b6ddcbc-b6b8-4b11-a64e-2ffcf675e726', 'Internacional'),
       ('1fffc087-f203-4cdb-8495-b6d59652b718', 'pt-BR', 'f18434bc-d381-467c-8f14-da77a88be31a', 'Atacado Varejo'),
       ('af3de731-6a65-4d4a-9486-e282f3d9e0a2', 'pt-BR', 'ada1cd2e-3e1c-47de-8bd0-5b1e4875c31a', 'Reparo de Veículos'),
       ('09eebc44-fc81-44d7-839f-eef8674c13d1', 'pt-BR', 'e6a1da39-9baf-4c71-ac40-28108bc9363e', 'Construção'),
       ('c8e72c59-797d-40c0-b785-081a16068d4f', 'pt-BR', 'ae97d0ab-e7d4-414e-811f-4e37c44cffa8', 'Educação'),
       ('3b585126-2ae6-42e2-aac2-eee225afcdc9', 'pt-BR', '58efba3a-cb87-4e88-ba9f-6f9308ad0bf9','Serviços de Construção Civil'),
       ('12fb1169-8b05-4686-a1f3-b6bd364ee91c', 'pt-BR', '2e37971f-acea-48f0-a1c1-f40bff450847', 'Serviços Gerais'),
       ('3dfc9613-4658-402c-a090-92003c093ea2', 'pt-BR', '6d5dc676-c8fa-48fa-82fd-84071f4ffc12', 'Agropecuária'),
       ('5ef273c0-a49d-4957-8593-f940a261b148', 'pt-BR', '92e37fe8-39bf-43c7-8f29-f47094f4436c', 'Profissões'),
       ('032b5fa7-3b11-4848-9f72-b7d056041a24', 'pt-BR', 'bdfc6e3f-b592-4991-add2-b8c4d0e10822', 'Saúde'),
       ('d8e9ed87-bfff-41c2-85c0-e90cc275479a', 'pt-BR', '3bb7d45f-c57e-40ab-81fa-453b44cef542', 'Segurança'),
       ('faaa5566-63f6-4ff2-9d34-6f61df3cf892', 'pt-BR', '0372df52-227f-47c6-9717-85d4231c7f17', 'Finanças'),
       ('e276c8e3-5476-4b01-b07c-779bee7fb8ec', 'pt-BR', 'fc8efe08-dc11-4266-b7c3-3cd5d38f35cd', 'Transporte'),
       ('21f69102-e47e-48eb-bd27-3966f685994d', 'pt-BR', '4feef796-e6af-43ee-8dee-0be8e3096840', 'Turismo');

-- =========== TEXTS FOR CATEGORIES ===========
INSERT INTO texts (id, default_text)
VALUES ('2dd6ea4f-76ba-4cf9-98e5-168a75896d29', 'Agriculture'),
       ('e02d95c6-853a-4fe9-8ed2-55284549b91b', 'Water'),
       ('a1b2c3d4-e5f6-4a5b-8c9d-0e1f2a3b4c5d', 'Detective Agency'),
       ('b2c3d4e5-f6a7-5b6c-9d0e-1f2a3b4c5d6e', 'Restaurant'),
       ('c3d4e5f6-a7b8-6c7d-0e1f-2a3b4c5d6e7f', 'Mansion');

-- =========== TRANSLATIONS FOR CATEGORIES (pt-BR) ===========
INSERT INTO translations(id, language_id, text_id, name)
VALUES ('20189af2-9fdb-408c-986f-58fe511b0597', 'pt-BR', '2dd6ea4f-76ba-4cf9-98e5-168a75896d29', 'Agricultura'),
       ('1a2e0dc6-9fdf-4098-9da3-b9333ac17ae0', 'pt-BR', 'e02d95c6-853a-4fe9-8ed2-55284549b91b', 'Água'),
       ('d4e5f6a7-b8c9-7d8e-1f2a-3b4c5d6e7f8a', 'pt-BR', 'a1b2c3d4-e5f6-4a5b-8c9d-0e1f2a3b4c5d', 'Agência de Detetives'),
       ('e5f6a7b8-c9d0-8e9f-2a3b-4c5d6e7f8a9b', 'pt-BR', 'b2c3d4e5-f6a7-5b6c-9d0e-1f2a3b4c5d6e', 'Restaurante'),
       ('f6a7b8c9-d0e1-9f0a-3b4c-5d6e7f8a9b0c', 'pt-BR', 'c3d4e5f6-a7b8-6c7d-0e1f-2a3b4c5d6e7f', 'Mansão');