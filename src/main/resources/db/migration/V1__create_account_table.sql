CREATE TABLE account (
                         id             BIGSERIAL PRIMARY KEY,
                         holder         VARCHAR(255) NOT NULL,
                         account_number VARCHAR(50)  NOT NULL UNIQUE,
                         balance        NUMERIC(15,2) NOT NULL
);