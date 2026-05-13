-- Medical table — stores clinical measurements for each trial participant.
-- BP values are SMALLINT (fits in 16 bits) with physiologically plausible ranges.
-- side_effects is nullable — participants may report none.
CREATE TABLE medical (
    id           SERIAL PRIMARY KEY,
    person_id    INTEGER  NOT NULL REFERENCES person(id),
    created_at   TIMESTAMP NOT NULL DEFAULT NOW(),
    bp_systolic  SMALLINT  NOT NULL CHECK (bp_systolic  BETWEEN 50 AND 300),
    bp_diastolic SMALLINT  NOT NULL CHECK (bp_diastolic BETWEEN 50 AND 300),
    treatment    VARCHAR(7) NOT NULL CHECK (treatment IN ('Drug', 'Placebo')),
    side_effects TEXT
);
