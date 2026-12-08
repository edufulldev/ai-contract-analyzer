CREATE VIEW contract_analyzer.vw_contract_details
AS
SELECT
    c.id AS contract_id,
    c.title,
    c.description,
    c.contract_value,
    c.status,
    c.start_date,
    c.end_date,
    co.id AS company_id,
    co.name AS company_name,
    co.document AS company_document,
    DATEDIFF(
        DAY,
            CAST(SYSUTCDATETIME() AS DATE),
            c.end_date
    ) AS days_until_expiration,
    c.created_at,
    c.updated_at
FROM contract_analyzer.contracts c
         INNER JOIN contract_analyzer.companies co
                    ON co.id = c.company_id;
GO


CREATE VIEW contract_analyzer.vw_company_contract_summary
AS
SELECT
    co.id AS company_id,
    co.name AS company_name,
    co.document AS company_document,

    COUNT(c.id) AS total_contracts,

    SUM(CASE
            WHEN c.status = 'DRAFT' THEN 1
            ELSE 0
        END) AS draft_contracts,

    SUM(CASE
            WHEN c.status = 'ACTIVE' THEN 1
            ELSE 0
        END) AS active_contracts,

    SUM(CASE
            WHEN c.status = 'EXPIRED' THEN 1
            ELSE 0
        END) AS expired_contracts,

    SUM(CASE
            WHEN c.status = 'CANCELLED' THEN 1
            ELSE 0
        END) AS cancelled_contracts,

    COALESCE(
            SUM(c.contract_value), 0
    ) AS total_contract_value,

    COALESCE(
            SUM(CASE
                    WHEN c.status = 'ACTIVE'
                        THEN c.contract_value
                    ELSE 0
                END), 0
    ) AS active_contract_value

FROM contract_analyzer.companies co
         LEFT JOIN contract_analyzer.contracts c
                   ON c.company_id = co.id
GROUP BY
    co.id,
    co.name,
    co.document;
GO


CREATE VIEW contract_analyzer.vw_contract_risk_summary
AS
SELECT
    c.id AS contract_id,
    c.title AS contract_title,
    c.status AS contract_status,
    co.name AS company_name,

    COUNT(a.id) AS total_analyses,

    SUM(CASE
            WHEN a.risk_level = 'LOW' THEN 1
            ELSE 0
        END) AS low_risk_analyses,

    SUM(CASE
            WHEN a.risk_level = 'MEDIUM' THEN 1
            ELSE 0
        END) AS medium_risk_analyses,

    SUM(CASE
            WHEN a.risk_level = 'HIGH' THEN 1
            ELSE 0
        END) AS high_risk_analyses,

    MAX(a.created_at) AS last_analysis_at

FROM contract_analyzer.contracts c
         INNER JOIN contract_analyzer.companies co
                    ON co.id = c.company_id
         LEFT JOIN contract_analyzer.contract_analyses a
                   ON a.contract_id = c.id
GROUP BY
    c.id,
    c.title,
    c.status,
    co.name;
GO