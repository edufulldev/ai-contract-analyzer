CREATE VIEW contract_analyzer.vw_company_financial_analysis
AS

WITH company_totals AS (

    SELECT
        co.id AS company_id,
        co.name AS company_name,
        COUNT(c.id) AS total_contracts,
        COALESCE(SUM(c.contract_value), 0) AS total_value,

        COALESCE(
                SUM(CASE
                        WHEN c.status = 'ACTIVE'
                            THEN c.contract_value
                        ELSE 0
                    END), 0
        ) AS active_value

    FROM contract_analyzer.companies co

             LEFT JOIN contract_analyzer.contracts c
                       ON c.company_id = co.id

    GROUP BY
        co.id,
        co.name

),

     global_totals AS (

         SELECT
             SUM(total_value) AS global_value,
             SUM(active_value) AS global_active_value

         FROM company_totals

     )

SELECT
    ct.company_id,
    ct.company_name,
    ct.total_contracts,
    ct.total_value,
    ct.active_value,

    CAST(
            COALESCE(
                    (ct.total_value / NULLIF(gt.global_value, 0)) * 100,
                    0
            ) AS DECIMAL(10,2)
    ) AS total_value_percentage,

    CAST(
            COALESCE(
                    (ct.active_value / NULLIF(gt.global_active_value, 0)) * 100,
                    0
            ) AS DECIMAL(10,2)
    ) AS active_value_percentage

FROM company_totals ct
         CROSS JOIN global_totals gt;
GO