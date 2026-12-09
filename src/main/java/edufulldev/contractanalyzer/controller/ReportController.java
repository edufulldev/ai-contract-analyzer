package edufulldev.contractanalyzer.controller;

import edufulldev.contractanalyzer.dto.report.ExpirationResultResponse;
import edufulldev.contractanalyzer.repository.projection.*;
import edufulldev.contractanalyzer.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(
        value = "/api/reports",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@Tag(
        name = "Reports",
        description = """
                Advanced SQL Server reporting, financial analysis,
                contract ranking, risk statistics and batch processing
                using T-SQL views and stored procedures.
                """
)
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/contracts/details")
    @Operation(
            summary = "Get detailed contract report",
            description = """
                    Returns detailed contract information,
                    including company data, contract value,
                    lifecycle status and days until expiration.

                    Uses the SQL Server view vw_contract_details.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Contract details successfully retrieved"
    )
    public ResponseEntity<List<ContractDetailsProjection>>
    findContractDetails() {

        return ResponseEntity.ok(
                reportService.findContractDetails()
        );
    }

    @GetMapping("/companies/summary")
    @Operation(
            summary = "Get company contract summary",
            description = """
                    Returns aggregated contract information by company,
                    including contract counts by status, total contract
                    value and active contract value.

                    Uses the SQL Server view vw_company_contract_summary.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Company contract summary successfully retrieved"
    )
    public ResponseEntity<List<CompanyContractSummaryProjection>>
    findCompanyContractSummary() {

        return ResponseEntity.ok(
                reportService.findCompanyContractSummary()
        );
    }

    @GetMapping("/contracts/risks")
    @Operation(
            summary = "Get contract risk summary",
            description = """
                    Returns aggregated AI-generated risk classifications
                    for each contract, including total analyses,
                    LOW, MEDIUM and HIGH risk counts and the date
                    of the latest analysis.

                    Uses the SQL Server view vw_contract_risk_summary.

                    AI-generated classifications require human review.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Contract risk summary successfully retrieved"
    )
    public ResponseEntity<List<ContractRiskSummaryProjection>>
    findContractRiskSummary() {

        return ResponseEntity.ok(
                reportService.findContractRiskSummary()
        );
    }

    @GetMapping("/companies/financial")
    @Operation(
            summary = "Get company financial analysis",
            description = """
                    Returns financial indicators by company,
                    including total contract value, active contract
                    value and percentage participation.

                    Uses Common Table Expressions (CTEs),
                    aggregate functions and CROSS JOIN.

                    Uses the SQL Server view
                    vw_company_financial_analysis.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Company financial analysis successfully retrieved"
    )
    public ResponseEntity<List<CompanyFinancialAnalysisProjection>>
    findCompanyFinancialAnalysis() {

        return ResponseEntity.ok(
                reportService.findCompanyFinancialAnalysis()
        );
    }

    @GetMapping("/contracts/ranking")
    @Operation(
            summary = "Get contract ranking",
            description = """
                    Returns contract rankings based on financial value,
                    including global ranking, company ranking,
                    accumulated value and average contract value.

                    Includes contracts from all lifecycle statuses.

                    Uses SQL Server window functions:
                    ROW_NUMBER, RANK, DENSE_RANK,
                    SUM OVER and AVG OVER.

                    Uses the SQL Server view vw_contract_ranking.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Contract ranking successfully retrieved"
    )
    public ResponseEntity<List<ContractRankingProjection>>
    findContractRanking() {

        return ResponseEntity.ok(
                reportService.findContractRanking()
        );
    }

    @PostMapping("/contracts/expire")
    @Operation(
            summary = "Process expired contracts",
            description = """
                    Executes batch processing of overdue active contracts.

                    Changes eligible contracts from ACTIVE to EXPIRED
                    when their expiration date is earlier than
                    the current UTC date.

                    Uses the SQL Server stored procedure
                    sp_expire_contracts with transaction management
                    and error handling.

                    Returns the number of processed contracts
                    and the processing timestamp.

                    Returns zero processed contracts when no
                    eligible contracts are found.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Contract expiration processing completed",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ExpirationResultResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal error during contract expiration processing",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            )
    })
    public ResponseEntity<ExpirationResultResponse>
    expireContracts() {

        return ResponseEntity.ok(
                reportService.expireContracts()
        );
    }
}