-- Demo seed data: 50 participants with two built-in trends:
--   1. Drug group has lower BP than Placebo group (~15 mmHg systolic)
--   2. Older participants have higher BP than younger ones (~30 mmHg systolic across age bands)
--
-- Run with:
--   docker exec -i nhs-trial-app-postgres-1 psql -U nhsuser -d nhstrial < scripts/seed-demo-data.sql

BEGIN;

INSERT INTO person (nhs_number, first_name, last_name, email, dob, gender) VALUES
-- Young adults (born 1995–2001, age ~25–31)
('2000000001', 'James',       'Smith',     'james.smith.01@trial.nhs.uk',        '1998-03-15', 'Male'),
('2000000002', 'Emily',       'Jones',     'emily.jones.02@trial.nhs.uk',        '1999-07-22', 'Female'),
('2000000003', 'Oliver',      'Williams',  'oliver.williams.03@trial.nhs.uk',    '1997-11-08', 'Male'),
('2000000004', 'Sophie',      'Taylor',    'sophie.taylor.04@trial.nhs.uk',      '2000-01-30', 'Female'),
('2000000005', 'Harry',       'Brown',     'harry.brown.05@trial.nhs.uk',        '1996-05-14', 'Male'),
('2000000006', 'Alice',       'Davies',    'alice.davies.06@trial.nhs.uk',       '2001-09-03', 'Female'),
('2000000007', 'Charlie',     'Evans',     'charlie.evans.07@trial.nhs.uk',      '1995-12-19', 'Male'),
('2000000008', 'Grace',       'Wilson',    'grace.wilson.08@trial.nhs.uk',       '1998-06-27', 'Female'),
('2000000009', 'William',     'Thomas',    'william.thomas.09@trial.nhs.uk',     '1997-02-11', 'Male'),
('2000000010', 'Emma',        'Roberts',   'emma.roberts.10@trial.nhs.uk',       '1999-04-05', 'Female'),
('2000000011', 'Noah',        'Johnson',   'noah.johnson.11@trial.nhs.uk',       '2000-08-19', 'Male'),
('2000000012', 'Isla',        'Lewis',     'isla.lewis.12@trial.nhs.uk',         '1996-11-02', 'Female'),
('2000000013', 'Alfie',       'Walker',    'alfie.walker.13@trial.nhs.uk',       '1998-01-25', 'Male'),
('2000000014', 'Poppy',       'Robinson',  'poppy.robinson.14@trial.nhs.uk',     '2001-05-14', 'Female'),
('2000000015', 'Freddie',     'Wood',      'freddie.wood.15@trial.nhs.uk',       '1999-09-08', 'Male'),
('2000000016', 'Daisy',       'Thompson',  'daisy.thompson.16@trial.nhs.uk',     '1997-03-21', 'Female'),
('2000000017', 'Archie',      'White',     'archie.white.17@trial.nhs.uk',       '2000-12-06', 'Male'),
-- Middle-aged adults (born 1971–1988, age ~38–55)
('2000000018', 'Robert',      'Watson',    'robert.watson.18@trial.nhs.uk',      '1982-08-20', 'Male'),
('2000000019', 'Laura',       'Jackson',   'laura.jackson.19@trial.nhs.uk',      '1978-03-14', 'Female'),
('2000000020', 'Daniel',      'Harris',    'daniel.harris.20@trial.nhs.uk',      '1980-11-07', 'Male'),
('2000000021', 'Claire',      'Martin',    'claire.martin.21@trial.nhs.uk',      '1984-06-25', 'Female'),
('2000000022', 'Matthew',     'Clarke',    'matthew.clarke.22@trial.nhs.uk',     '1975-09-18', 'Male'),
('2000000023', 'Rachel',      'Turner',    'rachel.turner.23@trial.nhs.uk',      '1983-01-31', 'Female'),
('2000000024', 'Andrew',      'Hall',      'andrew.hall.24@trial.nhs.uk',        '1977-07-12', 'Male'),
('2000000025', 'Kate',        'Phillips',  'kate.phillips.25@trial.nhs.uk',      '1986-04-09', 'Female'),
('2000000026', 'Christopher', 'Watson',    'christopher.watson.26@trial.nhs.uk', '1972-12-03', 'Male'),
('2000000027', 'Sarah',       'Jackson',   'sarah.jackson.27@trial.nhs.uk',      '1981-10-16', 'Female'),
('2000000028', 'David',       'Smith',     'david.smith.28@trial.nhs.uk',        '1979-06-08', 'Male'),
('2000000029', 'Anna',        'Jones',     'anna.jones.29@trial.nhs.uk',         '1985-03-22', 'Female'),
('2000000030', 'Richard',     'Williams',  'richard.williams.30@trial.nhs.uk',   '1976-11-15', 'Male'),
('2000000031', 'Lucy',        'Taylor',    'lucy.taylor.31@trial.nhs.uk',        '1983-07-29', 'Female'),
('2000000032', 'Jonathan',    'Brown',     'jonathan.brown.32@trial.nhs.uk',     '1971-04-17', 'Male'),
('2000000033', 'Fiona',       'Davies',    'fiona.davies.33@trial.nhs.uk',       '1980-02-28', 'Female'),
('2000000034', 'Benjamin',    'Evans',     'benjamin.evans.34@trial.nhs.uk',     '1988-09-05', 'Male'),
-- Older adults (born 1954–1970, age ~56–72)
('2000000035', 'Peter',       'Martin',    'peter.martin.35@trial.nhs.uk',       '1960-05-22', 'Male'),
('2000000036', 'Victoria',    'Clarke',    'victoria.clarke.36@trial.nhs.uk',    '1963-08-17', 'Female'),
('2000000037', 'John',        'Turner',    'john.turner.37@trial.nhs.uk',        '1958-02-14', 'Male'),
('2000000038', 'Elizabeth',   'Hall',      'elizabeth.hall.38@trial.nhs.uk',     '1965-11-30', 'Female'),
('2000000039', 'Michael',     'Phillips',  'michael.phillips.39@trial.nhs.uk',   '1956-07-09', 'Male'),
('2000000040', 'Alexander',   'Watson',    'alexander.watson.40@trial.nhs.uk',   '1961-09-14', 'Male'),
('2000000041', 'Eleanor',     'Jackson',   'eleanor.jackson.41@trial.nhs.uk',    '1964-12-07', 'Female'),
('2000000042', 'Catherine',   'Harris',    'catherine.harris.42@trial.nhs.uk',   '1959-03-25', 'Female'),
('2000000043', 'Geoffrey',    'Martin',    'geoffrey.martin.43@trial.nhs.uk',    '1954-06-30', 'Male'),
('2000000044', 'Margaret',    'Clarke',    'margaret.clarke.44@trial.nhs.uk',    '1962-01-18', 'Female'),
('2000000045', 'Patricia',    'Turner',    'patricia.turner.45@trial.nhs.uk',    '1967-08-12', 'Female'),
('2000000046', 'Kenneth',     'Hall',      'kenneth.hall.46@trial.nhs.uk',       '1969-05-03', 'Male'),
('2000000047', 'Susan',       'Phillips',  'susan.phillips.47@trial.nhs.uk',     '1970-01-26', 'Female'),
('2000000048', 'Anthony',     'Watson',    'anthony.watson.48@trial.nhs.uk',     '1968-10-19', 'Male'),
('2000000049', 'Dorothy',     'Brown',     'dorothy.brown.49@trial.nhs.uk',      '1966-07-08', 'Female'),
('2000000050', 'Harold',      'Davies',    'harold.davies.50@trial.nhs.uk',      '1957-11-23', 'Male');

-- Medical records joined to the persons above via nhs_number.
-- Systolic/diastolic ranges by group:
--   Young  + Drug:    ~105–113 / 65–71
--   Young  + Placebo: ~118–125 / 75–80
--   Middle + Drug:    ~116–128 / 73–82
--   Middle + Placebo: ~132–150 / 84–96
--   Older  + Drug:    ~128–140 / 81–88
--   Older  + Placebo: ~148–168 / 92–102

INSERT INTO medical (person_id, bp_systolic, bp_diastolic, treatment, side_effects)
SELECT p.id, v.sys, v.dia, v.treatment, v.side_effects
FROM (VALUES
  -- Young, Drug
  ('2000000001', 110, 68, 'Drug',    NULL),
  ('2000000002', 107, 66, 'Drug',    NULL),
  ('2000000005', 112, 70, 'Drug',    NULL),
  ('2000000006', 106, 65, 'Drug',    'Dry mouth'),
  ('2000000009', 109, 67, 'Drug',    NULL),
  ('2000000010', 105, 65, 'Drug',    'Fatigue'),
  ('2000000012', 108, 67, 'Drug',    NULL),
  ('2000000014', 111, 69, 'Drug',    NULL),
  ('2000000016', 113, 71, 'Drug',    NULL),
  -- Young, Placebo
  ('2000000003', 122, 78, 'Placebo', NULL),
  ('2000000004', 119, 76, 'Placebo', 'Headaches'),
  ('2000000007', 125, 80, 'Placebo', NULL),
  ('2000000008', 118, 75, 'Placebo', NULL),
  ('2000000011', 123, 79, 'Placebo', NULL),
  ('2000000013', 121, 77, 'Placebo', 'Nausea'),
  ('2000000015', 124, 79, 'Placebo', NULL),
  ('2000000017', 120, 76, 'Placebo', NULL),
  -- Middle, Drug
  ('2000000018', 122, 78, 'Drug',    'Dizziness'),
  ('2000000020', 125, 80, 'Drug',    NULL),
  ('2000000021', 120, 76, 'Drug',    NULL),
  ('2000000024', 128, 82, 'Drug',    NULL),
  ('2000000025', 118, 74, 'Drug',    'Fatigue'),
  ('2000000028', 124, 79, 'Drug',    NULL),
  ('2000000031', 121, 77, 'Drug',    NULL),
  ('2000000033', 126, 81, 'Drug',    NULL),
  ('2000000034', 116, 73, 'Drug',    NULL),
  -- Middle, Placebo
  ('2000000019', 138, 88, 'Placebo', NULL),
  ('2000000022', 142, 91, 'Placebo', 'Headaches'),
  ('2000000023', 136, 86, 'Placebo', NULL),
  ('2000000026', 148, 94, 'Placebo', NULL),
  ('2000000027', 132, 84, 'Placebo', 'Insomnia'),
  ('2000000029', 134, 85, 'Placebo', NULL),
  ('2000000030', 145, 93, 'Placebo', NULL),
  ('2000000032', 150, 96, 'Placebo', 'Blurry vision'),
  -- Older, Drug
  ('2000000035', 135, 84, 'Drug',    'Fatigue'),
  ('2000000038', 138, 86, 'Drug',    NULL),
  ('2000000039', 140, 88, 'Drug',    'Dry mouth'),
  ('2000000040', 136, 85, 'Drug',    NULL),
  ('2000000042', 139, 87, 'Drug',    NULL),
  ('2000000044', 133, 83, 'Drug',    NULL),
  ('2000000046', 131, 83, 'Drug',    'Fatigue'),
  ('2000000048', 128, 81, 'Drug',    NULL),
  -- Older, Placebo
  ('2000000036', 158, 97, 'Placebo', NULL),
  ('2000000037', 163, 100,'Placebo', 'Dizziness'),
  ('2000000041', 155, 96, 'Placebo', NULL),
  ('2000000043', 168, 102,'Placebo', 'Headaches'),
  ('2000000045', 152, 95, 'Placebo', NULL),
  ('2000000047', 148, 92, 'Placebo', NULL),
  ('2000000049', 156, 98, 'Placebo', 'Blurry vision'),
  ('2000000050', 165, 101,'Placebo', NULL)
) AS v(nhs_number, sys, dia, treatment, side_effects)
JOIN person p ON p.nhs_number = v.nhs_number;

COMMIT;
