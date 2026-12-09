package edufulldev.contractanalyzer.controller;

import edufulldev.contractanalyzer.domain.enums.ContractStatus;
import edufulldev.contractanalyzer.dto.analysis.ContractAnalysisResponse;
import edufulldev.contractanalyzer.dto.contract.ContractRequest;
import edufulldev.contractanalyzer.dto.contract.ContractResponse;
import edufulldev.contractanalyzer.dto.contract.ContractUpdateRequest;
import edufulldev.contractanalyzer.service.ContractAnalysisService;
import edufulldev.contractanalyzer.service.ContractService;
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
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(
        value = "/api/contracts",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(
        name = "Contracts",
        description = "Contract management, lifecycle, statistics and AI-powered risk analysis"
)
public class ContractController {

    private final ContractService contractService;
    private final ContractAnalysisService contractAnalysisService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Create contract",
            description = "Registers a new contract associated with an existing company"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Contract successfully created",
                    headers = @Header(
                            name = "Location",
                            description = "URI of the created contract",
                            schema = @Schema(type = "string")
                    ),
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ContractResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data or business rule violation",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Company not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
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
    @Operation(
            summary = "Find contract by ID",
            description = "Retrieves a contract using its UUID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Contract successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid contract UUID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Contract not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<ContractResponse> findById(
            @Parameter(
                    description = "Unique contract identifier",
                    example = "1b702229-fe85-43c6-a307-dfed3b63a45f"
            )
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(contractService.findById(id));
    }

    @GetMapping
    @Operation(
            summary = "List contracts",
            description = "Returns a paginated list of registered contracts"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Contracts successfully retrieved"
    )
    public ResponseEntity<Page<ContractResponse>> findAll(
            @ParameterObject
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        return ResponseEntity.ok(contractService.findAll(pageable));
    }

    @GetMapping("/company/{companyId}")
    @Operation(
            summary = "Find contracts by company",
            description = "Returns a paginated list of contracts associated with a company"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Contracts successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid company UUID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<Page<ContractResponse>> findByCompany(
            @Parameter(
                    description = "Unique company identifier",
                    example = "5c9aa5c8-143c-4634-983a-6feca0ed384e"
            )
            @PathVariable UUID companyId,

            @ParameterObject
            @PageableDefault(size = 10)
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                contractService.findByCompany(companyId, pageable)
        );
    }

    @GetMapping("/status/{status}")
    @Operation(
            summary = "Find contracts by status",
            description = "Returns contracts filtered by their lifecycle status"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Contracts successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid contract status",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<Page<ContractResponse>> findByStatus(
            @Parameter(
                    description = "Contract lifecycle status",
                    example = "ACTIVE"
            )
            @PathVariable ContractStatus status,

            @ParameterObject
            @PageableDefault(size = 10)
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                contractService.findByStatus(status, pageable)
        );
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search contracts by title",
            description = "Searches contracts by partial title with pagination"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Search successfully completed"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Missing required search parameter",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<Page<ContractResponse>> searchByTitle(
            @Parameter(
                    description = "Full or partial contract title",
                    example = "Software"
            )
            @RequestParam String title,

            @ParameterObject
            @PageableDefault(size = 10)
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                contractService.searchByTitle(title, pageable)
        );
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Update contract",
            description = """
                    Updates contract information.
                    Cancelled and expired contracts cannot be updated.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Contract successfully updated"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data or business rule violation",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Contract not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Contract cannot be updated in its current status",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<ContractResponse> update(
            @Parameter(description = "Unique contract identifier")
            @PathVariable UUID id,

            @Valid @RequestBody ContractUpdateRequest request
    ) {

        return ResponseEntity.ok(
                contractService.update(id, request)
        );
    }

    @PatchMapping("/{id}/activate")
    @Operation(
            summary = "Activate contract",
            description = """
                    Changes the contract status from DRAFT to ACTIVE.
                    The contract must not be past its expiration date.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Contract successfully activated"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid contract UUID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Contract not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Invalid contract status transition",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<ContractResponse> activate(
            @Parameter(description = "Unique contract identifier")
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(contractService.activate(id));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(
            summary = "Cancel contract",
            description = "Changes the contract status from DRAFT or ACTIVE to CANCELLED"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Contract successfully cancelled"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid contract UUID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Contract not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Invalid contract status transition",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<ContractResponse> cancel(
            @Parameter(description = "Unique contract identifier")
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(contractService.cancel(id));
    }

    @PatchMapping("/{id}/expire")
    @Operation(
            summary = "Expire contract",
            description = """
                    Changes the contract status from ACTIVE to EXPIRED
                    when its expiration date has passed.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Contract successfully expired"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid contract UUID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Contract not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Contract is not eligible for expiration",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<ContractResponse> expire(
            @Parameter(description = "Unique contract identifier")
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(contractService.expire(id));
    }

    @GetMapping("/expired")
    @Operation(
            summary = "Find overdue active contracts",
            description = """
                    Returns active contracts whose expiration date
                    has already passed and whose status has not yet
                    been updated to EXPIRED.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Overdue contracts successfully retrieved"
    )
    public ResponseEntity<List<ContractResponse>> findExpiredContracts() {

        return ResponseEntity.ok(
                contractService.findExpiredContracts()
        );
    }

    @GetMapping("/expiring")
    @Operation(
            summary = "Find contracts approaching expiration",
            description = "Returns active contracts expiring within the specified number of days"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Expiring contracts successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid number of days",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<List<ContractResponse>> findExpiringInDays(
            @Parameter(
                    description = "Number of days until expiration",
                    example = "30",
                    schema = @Schema(
                            minimum = "0",
                            defaultValue = "30"
                    )
            )
            @RequestParam(defaultValue = "30") int days
    ) {

        return ResponseEntity.ok(
                contractService.findExpiringInDays(days)
        );
    }

    @GetMapping("/statistics/count")
    @Operation(
            summary = "Count contracts by status",
            description = "Returns the total number of contracts with the specified status"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Contract count successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Missing or invalid contract status",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<Long> countByStatus(
            @Parameter(
                    description = "Contract lifecycle status",
                    example = "ACTIVE"
            )
            @RequestParam ContractStatus status
    ) {

        return ResponseEntity.ok(
                contractService.countByStatus(status)
        );
    }

    @GetMapping("/statistics/total-value")
    @Operation(
            summary = "Calculate total contract value by status",
            description = "Returns the sum of contract values for the specified status"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Total contract value successfully calculated"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Missing or invalid contract status",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<BigDecimal> sumValueByStatus(
            @Parameter(
                    description = "Contract lifecycle status",
                    example = "ACTIVE"
            )
            @RequestParam ContractStatus status
    ) {

        return ResponseEntity.ok(
                contractService.sumValueByStatus(status)
        );
    }

    @PostMapping("/{id}/analyze")
    @Operation(
            summary = "Analyze contract using Generative AI",
            description = """
                    Performs automated contract risk analysis using
                    Spring AI and Ollama.

                    Generates a contract summary, risk classification,
                    identified risks and mitigation recommendations.

                    Each successful analysis is persisted in SQL Server.

                    AI-generated results require human review and
                    do not replace professional legal assessment.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Contract analysis successfully generated",
                    headers = @Header(
                            name = "Location",
                            description = "URI of the generated analysis",
                            schema = @Schema(type = "string")
                    ),
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ContractAnalysisResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid contract UUID or unsupported contract content",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Contract not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "502",
                    description = "AI provider communication failure or invalid AI response",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<ContractAnalysisResponse> analyzeContract(
            @Parameter(
                    description = "Unique identifier of the contract to analyze",
                    example = "8db95474-0bf7-407a-af32-8554793e5fa6"
            )
            @PathVariable UUID id
    ) {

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