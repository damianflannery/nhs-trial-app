-- Person table — stores trial participant personal details.
-- nhs_number is stored as CHAR(10) (always exactly 10 digits) and must be unique.
-- Gender is constrained to Male / Female per study requirements.
CREATE TABLE person (
    id         SERIAL PRIMARY KEY,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    nhs_number CHAR(10)  NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(255) NOT NULL,
    dob        DATE         NOT NULL,
    gender     VARCHAR(6)   NOT NULL CHECK (gender IN ('Male', 'Female'))
);
