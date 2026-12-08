package edufulldev.contractanalyzer.controller;

import edufulldev.contractanalyzer.dto.company.CompanyRequest;
import edufulldev.contractanalyzer.dto.company.CompanyResponse;
import edufulldev.contractanalyzer.dto.company.CompanyUpdateRequest;
import edufulldev.contractanalyzer.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @PostMapping
    public ResponseEntity<CompanyResponse> create(@Valid @RequestBody CompanyRequest request) {

        CompanyResponse response = companyService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<CompanyResponse> findById(@PathVariable UUID id) {

        return ResponseEntity.ok(companyService.findById(id));
    }
    @GetMapping
    public ResponseEntity<Page<CompanyResponse>> findAll(
            @PageableDefault(size = 10, sort = "name")
            Pageable pageable
    ) {

        return ResponseEntity.ok(companyService.findAll(pageable));
    }
    @GetMapping("/document/{document}")
    public ResponseEntity<CompanyResponse> findByDocument(@PathVariable String document) {

        return ResponseEntity.ok(companyService.findByDocument(document));
    }
    @GetMapping("/search")
    public ResponseEntity<Page<CompanyResponse>> searchByName(
            @RequestParam String name,
            @PageableDefault(size = 10, sort = "name")
            Pageable pageable
    ) {

        return ResponseEntity.ok(companyService.searchByName(name, pageable));
    }
    @PutMapping("/{id}")
    public ResponseEntity<CompanyResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody CompanyUpdateRequest request
    ) {

        return ResponseEntity.ok(companyService.update(id, request));
    }
}
