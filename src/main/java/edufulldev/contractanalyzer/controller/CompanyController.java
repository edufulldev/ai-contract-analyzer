package edufulldev.contractanalyzer.controller;

import edufulldev.contractanalyzer.dto.company.CompanyRequest;
import edufulldev.contractanalyzer.dto.company.CompanyResponse;
import edufulldev.contractanalyzer.dto.company.CompanyUpdateRequest;
import edufulldev.contractanalyzer.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/companies", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(
        name = "Companies",
        description = "Company registration, consultation and management"
)
public class CompanyController {

    private final CompanyService companyService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create company", description = "Registers a new company with a unique document")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Company successfully created",
                    headers = @Header(
                            name = "Location",
                            description = "URI of the created company",
                            schema = @Schema(type = "string")
                    ),
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = CompanyResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Company document already registered",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            )
    })
    public ResponseEntity<CompanyResponse> create(
            @Valid @RequestBody CompanyRequest request
    ) {

        CompanyResponse response = companyService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Find company by ID",
            description = "Retrieves a company using its UUID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Company successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid company UUID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Company not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            )
    })
    public ResponseEntity<CompanyResponse> findById(
            @Parameter(
                    description = "Unique company identifier",
                    example = "5c9aa5c8-143c-4634-983a-6feca0ed384e"
            )
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(companyService.findById(id));
    }

    @GetMapping
    @Operation(
            summary = "List companies",
            description = "Returns a paginated list of registered companies"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Companies successfully retrieved"
    )
    public ResponseEntity<Page<CompanyResponse>> findAll(
            @ParameterObject
            @PageableDefault(size = 10, sort = "name")
            Pageable pageable
    ) {

        return ResponseEntity.ok(companyService.findAll(pageable));
    }

    @GetMapping("/document/{document}")
    @Operation(
            summary = "Find company by document",
            description = "Retrieves a company using its registered document"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Company successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Company not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            )
    })
    public ResponseEntity<CompanyResponse> findByDocument(
            @Parameter(
                    description = "Registered company document",
                    example = "12345678000190"
            )
            @PathVariable String document
    ) {

        return ResponseEntity.ok(
                companyService.findByDocument(document)
        );
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search companies by name",
            description = "Searches companies by partial name with pagination"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Search successfully completed"
    )
    public ResponseEntity<Page<CompanyResponse>> searchByName(
            @Parameter(
                    description = "Full or partial company name",
                    example = "Tech"
            )
            @RequestParam String name,

            @ParameterObject
            @PageableDefault(size = 10, sort = "name")
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                companyService.searchByName(name, pageable)
        );
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Update company",
            description = "Updates company name and email while preserving its document"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Company successfully updated"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data or company UUID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Company not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ProblemDetail.class
                            )
                    )
            )
    })
    public ResponseEntity<CompanyResponse> update(
            @Parameter(
                    description = "Unique company identifier",
                    example = "5c9aa5c8-143c-4634-983a-6feca0ed384e"
            )
            @PathVariable UUID id,

            @Valid @RequestBody CompanyUpdateRequest request
    ) {

        return ResponseEntity.ok(
                companyService.update(id, request)
        );
    }
}