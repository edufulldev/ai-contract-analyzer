package edufulldev.contractanalyzer.controller;

import edufulldev.contractanalyzer.dto.report.ExpirationResultResponse;
import edufulldev.contractanalyzer.repository.projection.*;
import edufulldev.contractanalyzer.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/contracts/details")
    public ResponseEntity<List<ContractDetailsProjection>>
    findContractDetails() {

        return ResponseEntity.ok(
                reportService.findContractDetails()
        );
    }

    @GetMapping("/companies/summary")
    public ResponseEntity<List<CompanyContractSummaryProjection>>
    findCompanyContractSummary() {

        return ResponseEntity.ok(
                reportService.findCompanyContractSummary()
        );
    }

    @GetMapping("/contracts/risks")
    public ResponseEntity<List<ContractRiskSummaryProjection>>
    findContractRiskSummary() {

        return ResponseEntity.ok(
                reportService.findContractRiskSummary()
        );
    }

    @GetMapping("/companies/financial")
    public ResponseEntity<List<CompanyFinancialAnalysisProjection>>
    findCompanyFinancialAnalysis() {

        return ResponseEntity.ok(
                reportService.findCompanyFinancialAnalysis()
        );
    }

    @GetMapping("/contracts/ranking")
    public ResponseEntity<List<ContractRankingProjection>>
    findContractRanking() {

        return ResponseEntity.ok(
                reportService.findContractRanking()
        );
    }

    @PostMapping("/contracts/expire")
    public ResponseEntity<ExpirationResultResponse>
    expireContracts() {

        return ResponseEntity.ok(
                reportService.expireContracts()
        );
    }
}