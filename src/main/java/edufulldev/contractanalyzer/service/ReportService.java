package edufulldev.contractanalyzer.service;

import edufulldev.contractanalyzer.dto.report.ExpirationResultResponse;
import edufulldev.contractanalyzer.repository.ReportRepository;
import edufulldev.contractanalyzer.repository.projection.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final JdbcTemplate jdbcTemplate;

    @Transactional(readOnly = true)
    public List<ContractDetailsProjection> findContractDetails() {
        return reportRepository.findContractDetails();
    }

    @Transactional(readOnly = true)
    public List<CompanyContractSummaryProjection> findCompanyContractSummary() {
        return reportRepository.findCompanyContractSummary();
    }
    @Transactional(readOnly = true)
    public List<ContractRiskSummaryProjection> findContractRiskSummary() {
        return reportRepository.findContractRiskSummary();
    }

    @Transactional(readOnly = true)
    public List<CompanyFinancialAnalysisProjection> findCompanyFinancialAnalysis() {
        return reportRepository.findCompanyFinancialAnalysis();
    }

    @Transactional(readOnly = true)
    public List<ContractRankingProjection> findContractRanking() {
        return reportRepository.findContractRanking();
    }

    public ExpirationResultResponse expireContracts() {

        log.info("Starting expired contracts processing");
        ExpirationResultResponse result = jdbcTemplate.queryForObject(
                "EXEC contract_analyzer.sp_expire_contracts",
                (rs, rowNum) -> new ExpirationResultResponse(
                        rs.getInt("processed_contracts"),
                        rs.getObject(
                                "processed_at",
                                LocalDateTime.class
                        ).toInstant(ZoneOffset.UTC)
                )
        );
        log.info(
                "Expired contracts processing completed. Result: {}",
                result
        );

        return result;
    }
}
