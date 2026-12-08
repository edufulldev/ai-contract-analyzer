CREATE VIEW contract_analyzer.vw_contract_ranking
AS

SELECT
    c.id AS contract_id,
    c.title AS contract_title,
    co.id AS company_id,
    co.name AS company_name,
    c.contract_value,
    c.status,

    ROW_NUMBER() OVER (
        ORDER BY c.contract_value DESC, c.id
    ) AS row_number,

    RANK() OVER (
        ORDER BY c.contract_value DESC
    ) AS global_rank,

    DENSE_RANK() OVER (
        ORDER BY c.contract_value DESC
    ) AS dense_rank,

    RANK() OVER (
        PARTITION BY c.company_id
        ORDER BY c.contract_value DESC
    ) AS company_rank,

    SUM(c.contract_value) OVER (
        PARTITION BY c.company_id
    ) AS company_total_value,

    AVG(c.contract_value) OVER (
        PARTITION BY c.company_id
    ) AS company_average_value,

    SUM(c.contract_value) OVER (
        ORDER BY c.contract_value DESC, c.id
        ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW
    ) AS accumulated_value

FROM contract_analyzer.contracts c

         INNER JOIN contract_analyzer.companies co
                    ON co.id = c.company_id;
GO