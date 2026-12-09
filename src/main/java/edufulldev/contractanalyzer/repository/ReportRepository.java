package edufulldev.contractanalyzer.repository;

import edufulldev.contractanalyzer.domain.entity.Contract;
import edufulldev.contractanalyzer.repository.projection.CompanyContractSummaryProjection;
import edufulldev.contractanalyzer.repository.projection.CompanyFinancialAnalysisProjection;
import edufulldev.contractanalyzer.repository.projection.ContractDetailsProjection;
import edufulldev.contractanalyzer.repository.projection.ContractRankingProjection;
import edufulldev.contractanalyzer.repository.projection.ContractRiskSummaryProjection;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.UUID;

public interface ReportRepository extends Repository<Contract, UUID> {

    @Query(value = """
            SELECT
                contract_id AS contractId,
                title,
                description,
                contract_value AS contractValue,
                status,
                start_date AS startDate,
                end_date AS endDate,
                company_id AS companyId,
                company_name AS companyName,
                company_document AS companyDocument,
                days_until_expiration AS daysUntilExpiration,
                CONVERT(VARCHAR(33), created_at, 126) + 'Z'
                    AS createdAtUtc,
                CONVERT(VARCHAR(33), updated_at, 126) + 'Z'
                    AS updatedAtUtc
            FROM contract_analyzer.vw_contract_details
            ORDER BY created_at DESC
            """, nativeQuery = true)
    List<ContractDetailsProjection> findContractDetails();

    @Query(value = """
            SELECT
                company_id AS companyId,
                company_name AS companyName,
                company_document AS companyDocument,
                total_contracts AS totalContracts,
                draft_contracts AS draftContracts,
                active_contracts AS activeContracts,
                expired_contracts AS expiredContracts,
                cancelled_contracts AS cancelledContracts,
                total_contract_value AS totalContractValue,
                active_contract_value AS activeContractValue
            FROM contract_analyzer.vw_company_contract_summary
            ORDER BY total_contract_value DESC
            """, nativeQuery = true)
    List<CompanyContractSummaryProjection> findCompanyContractSummary();

    @Query(value = """
            SELECT
                contract_id AS contractId,
                contract_title AS contractTitle,
                contract_status AS contractStatus,
                company_name AS companyName,
                total_analyses AS totalAnalyses,
                low_risk_analyses AS lowRiskAnalyses,
                medium_risk_analyses AS mediumRiskAnalyses,
                high_risk_analyses AS highRiskAnalyses,
                CASE
                    WHEN last_analysis_at IS NULL THEN NULL
                    ELSE CONVERT(
                        VARCHAR(33),
                        last_analysis_at,
                        126
                    ) + 'Z'
                END AS lastAnalysisAtUtc
            FROM contract_analyzer.vw_contract_risk_summary
            ORDER BY high_risk_analyses DESC, contract_title
            """, nativeQuery = true)
    List<ContractRiskSummaryProjection> findContractRiskSummary();

    @Query(value = """
            SELECT
                company_id AS companyId,
                company_name AS companyName,
                total_contracts AS totalContracts,
                total_value AS totalValue,
                active_value AS activeValue,
                total_value_percentage AS totalValuePercentage,
                active_value_percentage AS activeValuePercentage
            FROM contract_analyzer.vw_company_financial_analysis
            ORDER BY total_value DESC
            """, nativeQuery = true)
    List<CompanyFinancialAnalysisProjection> findCompanyFinancialAnalysis();

    @Query(value = """
            SELECT
                contract_id AS contractId,
                contract_title AS contractTitle,
                company_id AS companyId,
                company_name AS companyName,
                contract_value AS contractValue,
                status,
                row_number AS rowNumber,
                global_rank AS globalRank,
                dense_rank AS denseRank,
                company_rank AS companyRank,
                company_total_value AS companyTotalValue,
                company_average_value AS companyAverageValue,
                accumulated_value AS accumulatedValue
            FROM contract_analyzer.vw_contract_ranking
            ORDER BY row_number
            """, nativeQuery = true)
    List<ContractRankingProjection> findContractRanking();
}