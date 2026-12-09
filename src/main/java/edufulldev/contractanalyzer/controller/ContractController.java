package edufulldev.contractanalyzer.controller;

import edufulldev.contractanalyzer.domain.enums.ContractStatus;
import edufulldev.contractanalyzer.dto.contract.ContractRequest;
import edufulldev.contractanalyzer.dto.contract.ContractResponse;
import edufulldev.contractanalyzer.dto.contract.ContractUpdateRequest;
import edufulldev.contractanalyzer.service.ContractService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import edufulldev.contractanalyzer.dto.analysis.ContractAnalysisResponse;
import edufulldev.contractanalyzer.service.ContractAnalysisService;
import java.net.URI;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/contracts")
@RequiredArgsConstructor
public class ContractController {


    private final ContractService contractService;
    private final ContractAnalysisService contractAnalysisService;

    @PostMapping
    public ResponseEntity<ContractResponse> create(
            @Valid @RequestBody ContractRequest request
    ) {

        ContractResponse response = contractService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContractResponse> findById(@PathVariable UUID id) {

        return ResponseEntity.ok(contractService.findById(id));
    }
    @GetMapping
    public ResponseEntity<Page<ContractResponse>> findAll(
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {

        return ResponseEntity.ok(contractService.findAll(pageable));
    }
    @GetMapping("/company/{companyId}")
    public ResponseEntity<Page<ContractResponse>> findByCompany(
            @PathVariable UUID companyId,
            @PageableDefault(size = 10) Pageable pageable
    ) {

        return ResponseEntity.ok(contractService.findByCompany(companyId, pageable)
        );
    }
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<ContractResponse>> findByStatus(
            @PathVariable ContractStatus status,
            @PageableDefault(size = 10) Pageable pageable
    ) {

        return ResponseEntity.ok(contractService.findByStatus(status, pageable));
    }
    @GetMapping("/search")
    public ResponseEntity<Page<ContractResponse>> searchByTitle(
            @RequestParam String title,
            @PageableDefault(size = 10) Pageable pageable
    ) {

        return ResponseEntity.ok(contractService.searchByTitle(title, pageable));
    }
    @PutMapping("/{id}")
    public ResponseEntity<ContractResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody ContractUpdateRequest request
    ) {

        return ResponseEntity.ok(contractService.update(id, request));
    }
    @PatchMapping("/{id}/activate")
    public ResponseEntity<ContractResponse> activate(@PathVariable UUID id) {

        return ResponseEntity.ok(contractService.activate(id));
    }
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ContractResponse> cancel(@PathVariable UUID id) {

        return ResponseEntity.ok(contractService.cancel(id));
    }
    @PatchMapping("/{id}/expire")
    public ResponseEntity<ContractResponse> expire(@PathVariable UUID id) {

        return ResponseEntity.ok(contractService.expire(id));
    }
    @GetMapping("/expired")
    public ResponseEntity<List<ContractResponse>> findExpiredContracts() {

        return ResponseEntity.ok(contractService.findExpiredContracts());
    }
    @GetMapping("/expiring")
    public ResponseEntity<List<ContractResponse>> findExpiringInDays(
            @RequestParam(defaultValue = "30") int days
    ) {

        return ResponseEntity.ok(contractService.findExpiringInDays(days));
    }
    @GetMapping("/statistics/count")
    public ResponseEntity<Long> countByStatus(@RequestParam ContractStatus status) {

        return ResponseEntity.ok(contractService.countByStatus(status));
    }
    @GetMapping("/statistics/total-value")
    public ResponseEntity<BigDecimal> sumValueByStatus(
            @RequestParam ContractStatus status
    ) {

        return ResponseEntity.ok(contractService.sumValueByStatus(status));
    }
    @PostMapping("/{id}/analyze")
    public ResponseEntity<ContractAnalysisResponse> analyzeContract(
            @PathVariable UUID id) {

        ContractAnalysisResponse response =
                contractAnalysisService.analyzeContract(id);

        URI location = URI.create(
                "/api/analyses/" + response.id()
        );

        return ResponseEntity
                .created(location)
                .body(response);
    }
}
