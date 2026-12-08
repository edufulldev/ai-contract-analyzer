

CREATE TABLE contract_analyzer.companies (
                                             id UNIQUEIDENTIFIER NOT NULL
                                                 DEFAULT NEWSEQUENTIALID(),

                                             name NVARCHAR(150) NOT NULL,
                                             document VARCHAR(18) NOT NULL,
                                             email NVARCHAR(150) NOT NULL,

                                             created_at DATETIME2(3) NOT NULL
        DEFAULT SYSUTCDATETIME(),

                                             CONSTRAINT pk_companies
                                                 PRIMARY KEY CLUSTERED (id),

                                             CONSTRAINT uk_companies_document
                                                 UNIQUE (document)
);

CREATE TABLE contract_analyzer.contracts (
                                             id UNIQUEIDENTIFIER NOT NULL
                                                 DEFAULT NEWSEQUENTIALID(),

                                             company_id UNIQUEIDENTIFIER NOT NULL,

                                             title NVARCHAR(200) NOT NULL,
                                             description NVARCHAR(500),
                                             content NVARCHAR(MAX) NOT NULL,

                                             contract_value DECIMAL(19,2) NOT NULL,

                                             start_date DATE NOT NULL,
                                             end_date DATE NOT NULL,

                                             status VARCHAR(20) NOT NULL
                                                 DEFAULT 'DRAFT',

                                             created_at DATETIME2(3) NOT NULL
        DEFAULT SYSUTCDATETIME(),

                                             updated_at DATETIME2(3) NOT NULL
        DEFAULT SYSUTCDATETIME(),

                                             CONSTRAINT pk_contracts
                                                 PRIMARY KEY CLUSTERED (id),

                                             CONSTRAINT fk_contracts_company
                                                 FOREIGN KEY (company_id)
                                                     REFERENCES contract_analyzer.companies(id),

                                             CONSTRAINT ck_contracts_value
                                                 CHECK (contract_value >= 0),

                                             CONSTRAINT ck_contracts_dates
                                                 CHECK (end_date >= start_date),

                                             CONSTRAINT ck_contracts_status
                                                 CHECK (
                                                     status IN (
                                                                'DRAFT',
                                                                'ACTIVE',
                                                                'EXPIRED',
                                                                'CANCELLED'
                                                         )
                                                     )
);

CREATE TABLE contract_analyzer.contract_analyses (
                                                     id UNIQUEIDENTIFIER NOT NULL
                                                         DEFAULT NEWSEQUENTIALID(),

                                                     contract_id UNIQUEIDENTIFIER NOT NULL,

                                                     summary NVARCHAR(MAX) NOT NULL,
                                                     risk_level VARCHAR(10) NOT NULL,
                                                     identified_risks NVARCHAR(MAX),
                                                     recommendations NVARCHAR(MAX),

                                                     model_name VARCHAR(100) NOT NULL,

                                                     created_at DATETIME2(3) NOT NULL
        DEFAULT SYSUTCDATETIME(),

                                                     CONSTRAINT pk_contract_analyses
                                                         PRIMARY KEY CLUSTERED (id),

                                                     CONSTRAINT fk_analyses_contract
                                                         FOREIGN KEY (contract_id)
                                                             REFERENCES contract_analyzer.contracts(id),

                                                     CONSTRAINT ck_analyses_risk_level
                                                         CHECK (
                                                             risk_level IN (
                                                                            'LOW',
                                                                            'MEDIUM',
                                                                            'HIGH'
                                                                 )
                                                             )
);

CREATE NONCLUSTERED INDEX ix_contracts_company_id
    ON contract_analyzer.contracts(company_id);

CREATE NONCLUSTERED INDEX ix_contracts_status_end_date
    ON contract_analyzer.contracts(status, end_date);

CREATE NONCLUSTERED INDEX ix_analyses_contract_created_at
    ON contract_analyzer.contract_analyses(
        contract_id,
        created_at DESC
    );