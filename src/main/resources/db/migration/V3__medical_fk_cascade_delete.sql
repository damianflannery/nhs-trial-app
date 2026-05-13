ALTER TABLE medical
    DROP CONSTRAINT medical_person_id_fkey,
    ADD  CONSTRAINT medical_person_id_fkey
         FOREIGN KEY (person_id) REFERENCES person(id) ON DELETE CASCADE;
