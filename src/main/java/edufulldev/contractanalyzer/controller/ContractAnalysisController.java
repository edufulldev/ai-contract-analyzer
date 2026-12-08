package edufulldev.contractanalyzer.controller;

import edufulldev.contractanalyzer.domain.enums.RiskLevel;
import edufulldev.contractanalyzer.dto.analysis.ContractAnalysisResponse;
import edufulldev.contractanalyzer.service.ContractAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/analyses")
@RequiredArgsConstructor
public class ContractAnalysisController {

    private final ContractAnalysisService analysisService;

    @GetMapping("/{id}")
    public ResponseEntity<ContractAnalysisResponse> findById(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                analysisService.findById(id)
        );
    }

    @GetMapping
    public ResponseEntity<Page<ContractAnalysisResponse>> findAll(
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {

        return ResponseEntity.ok(
                analysisService.findAll(pageable)
        );
    }

    @GetMapping("/contract/{contractId}")
    public ResponseEntity<Page<ContractAnalysisResponse>> findByContract(
            @PathVariable UUID contractId,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {

        return ResponseEntity.ok(
                analysisService.findByContract(contractId, pageable)
        );
    }

    @GetMapping("/contract/{contractId}/latest")
    public ResponseEntity<ContractAnalysisResponse> findLatestByContract(
            @PathVariable UUID contractId
    ) {

        return ResponseEntity.ok(
                analysisService.findLatestByContract(contractId)
        );
    }

    @GetMapping("/risk/{riskLevel}")
    public ResponseEntity<Page<ContractAnalysisResponse>> findByRiskLevel(
            @PathVariable RiskLevel riskLevel,
            @PageableDefault(size = 10) Pageable pageable
    ) {

        return ResponseEntity.ok(
                analysisService.findByRiskLevel(riskLevel, pageable)
        );
    }

    @GetMapping("/company/{companyId}/risk/{riskLevel}")
    public ResponseEntity<List<ContractAnalysisResponse>> findByCompanyAndRiskLevel(
            @PathVariable UUID companyId,
            @PathVariable RiskLevel riskLevel
    ) {

        return ResponseEntity.ok(
                analysisService.findByCompanyAndRiskLevel(
                        companyId,
                        riskLevel
                )
        );
    }

    @GetMapping("/statistics/count")
    public ResponseEntity<Long> countByRiskLevel(
            @RequestParam RiskLevel riskLevel
    ) {

        return ResponseEntity.ok(
                analysisService.countByRiskLevel(riskLevel)
        );
    }

    @GetMapping("/contract/{contractId}/count")
    public ResponseEntity<Long> countByContract(
            @PathVariable UUID contractId
    ) {

        return ResponseEntity.ok(
                analysisService.countByContract(contractId)
        );
    }

    @GetMapping("/contract/{contractId}/exists")
    public ResponseEntity<Boolean> existsByContract(
            @PathVariable UUID contractId
    ) {

        return ResponseEntity.ok(
                analysisService.existsByContract(contractId)
        );
    }
}