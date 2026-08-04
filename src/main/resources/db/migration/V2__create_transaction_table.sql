CREATE TABLE transaction (
                             id         BIGSERIAL PRIMARY KEY,
                             amount     NUMERIC(15,2) NOT NULL,
                             type       VARCHAR(20)   NOT NULL
                                 CHECK (type IN ('DEPOSIT','WITHDRAWAL','TED_SENT','TED_RECEIVED')),
                             created_at TIMESTAMP     NOT NULL,
                             account_id BIGINT        NOT NULL,
                             CONSTRAINT fk_transaction_account FOREIGN KEY (account_id) REFERENCES account(id)
);