-- =========== SECTION CATEGORIES ===========
INSERT INTO section_categories (id, text_id)
VALUES ('d3a89ff9-18a1-4b26-9720-ffd40298a64c', '858e2ea0-0aa6-478a-b183-a80dabba24c5'),
       ('051cb9f2-c1dd-448a-9148-699a78848dab', 'df5a0ba4-e703-4ba5-afbb-f8f03f830b0e'),
       ('b7136adc-571e-4fa9-bd40-4d2d4027adb6', '7bd2950a-d96d-49db-8cbb-248880cdfe3e'),
       ('22140db4-a5fb-4260-842f-caf8cc9095d5', '1501bb05-621f-486e-9cd7-256126cbf342'),
       ('8d502358-5b43-4f7c-aca3-fb85bd86ee45', 'de9b3c05-1caa-4e9d-b66c-6360e8d0bc21'),
       ('4835f15d-da0b-44e0-963b-e6bb3432dd49', '37254755-9d92-4b64-80c6-e433a060a1d5'),
       ('f6a98422-e5d8-458b-83ec-ac1fe8e71269', 'c6bea1d1-9443-4666-b209-6e280faa3b3c'),
       ('fb176981-8353-4375-8ed1-2da233e41600', '73a91f47-8c00-44e1-ba62-374d93f76610'),
       ('07021718-bf9f-4a4c-889d-90728fe58b07', '1e62fdc7-182e-4eb8-a916-65a48a1f4a0a'),
       ('3d7b814e-e673-4a1f-9a4a-ce7196ec669c', '6c13a038-78b8-4894-b68a-79136d37af65'),
       ('d0756ed9-2816-4cc1-ae35-2395f94fe3a2', '775686b5-f049-4cac-a950-a563c899d484'),
       ('2dedbf06-7c96-49bf-b4d4-03b1eec29e2f', 'b0ab1fe7-d60a-4a24-aa69-819dd015c751'),
       ('fd26a621-19ad-4ee2-8709-b83ec2756cb6', '21aeab60-2fd3-4539-b711-23210c83c618'),
       ('db9e8468-2567-4093-9779-00e57f025984', '59d58eec-cd74-4505-97b5-043d66f0813b'),
       ('60faf23d-f65b-4453-8de7-478cf02848a9', '2d40e83b-b967-47cc-97f1-1dd21a2b8e8e'),
       ('d1ea9613-0da1-4baa-ba47-244d49164d4a', '5b6ddcbc-b6b8-4b11-a64e-2ffcf675e726'),
       ('9c729420-8267-4080-a32a-819bc59d5a5a', 'f18434bc-d381-467c-8f14-da77a88be31a'),
       ('696f71b0-a0fa-4037-97fb-6811ad839478', 'ada1cd2e-3e1c-47de-8bd0-5b1e4875c31a'),
       ('51504c7b-08b6-411b-b134-d607323b72b6', 'e6a1da39-9baf-4c71-ac40-28108bc9363e'),
       ('6504148f-16f1-4147-b0c9-0855f2348001', 'ae97d0ab-e7d4-414e-811f-4e37c44cffa8'),
       ('265eb1e6-511b-43ea-afea-bc5dd1a68eab', '58efba3a-cb87-4e88-ba9f-6f9308ad0bf9'),
       ('0ed880ff-5962-4086-901f-efa12615f044', '2e37971f-acea-48f0-a1c1-f40bff450847'),
       ('4c05ecbc-2a3e-4aed-8836-042440ce83ac', '6d5dc676-c8fa-48fa-82fd-84071f4ffc12'),
       ('e6c18cd9-97d6-4da3-afa4-b280516bd97d', '92e37fe8-39bf-43c7-8f29-f47094f4436c'),
       ('05d7c35d-e046-4201-9f60-ea3e1ee97965', 'bdfc6e3f-b592-4991-add2-b8c4d0e10822'),
       ('cddb252c-d948-45f1-bc05-f190c73bfb23', '3bb7d45f-c57e-40ab-81fa-453b44cef542'),
       ('c5d993a6-7a15-47e6-aaba-b28c00dd0226', '0372df52-227f-47c6-9717-85d4231c7f17'),
       ('af230cd9-0bd7-4e0e-8118-31cc89445d90', 'fc8efe08-dc11-4266-b7c3-3cd5d38f35cd'),
       ('00345d7c-4e4c-481c-a134-aaebaf7222cc', '4feef796-e6af-43ee-8dee-0be8e3096840');

-- =========== CATEGORIES ===========
INSERT INTO categories (id, section_category_id, text_id)
VALUES ('7e33b0db-17f9-4efd-8434-a97f41350f80', 'd3a89ff9-18a1-4b26-9720-ffd40298a64c','2dd6ea4f-76ba-4cf9-98e5-168a75896d29'),
       ('4f7d01b1-bb2d-4629-bde4-75d634deb7ce', '051cb9f2-c1dd-448a-9148-699a78848dab','e02d95c6-853a-4fe9-8ed2-55284549b91b'),
       ('1a2b3c4d-5e6f-7a8b-9c0d-1e2f3a4b5c6d', 'd0756ed9-2816-4cc1-ae35-2395f94fe3a2','a1b2c3d4-e5f6-4a5b-8c9d-0e1f2a3b4c5d'),
       ('2b3c4d5e-6f7a-8b9c-0d1e-2f3a4b5c6d7e', '22140db4-a5fb-4260-842f-caf8cc9095d5','b2c3d4e5-f6a7-5b6c-9d0e-1f2a3b4c5d6e'),
       ('3c4d5e6f-7a8b-9c0d-1e2f-3a4b5c6d7e8f', 'fb176981-8353-4375-8ed1-2da233e41600','c3d4e5f6-a7b8-6c7d-0e1f-2a3b4c5d6e7f');
