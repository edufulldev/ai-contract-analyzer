package edufulldev.contractanalyzer.controller;

import edufulldev.contractanalyzer.domain.enums.RiskLevel;
import edufulldev.contractanalyzer.dto.analysis.ContractAnalysisResponse;
import edufulldev.contractanalyzer.service.ContractAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(
        value = "/api/analyses",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(
        name = "Contract Analyses",
        description = """
                AI-generated contract analyses, risk classification,
                analysis history and statistics
                """
)
public class ContractAnalysisController {

    private final ContractAnalysisService analysisService;

    @GetMapping("/{id}")
    @Operation(
            summary = "Find analysis by ID",
            description = "Retrieves a contract analysis using its UUID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Analysis successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid analysis UUID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Analysis not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<ContractAnalysisResponse> findById(
            @Parameter(
                    description = "Unique analysis identifier",
                    example = "a0674a04-455c-4d10-81e9-c8a222e363f2"
            )
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                analysisService.findById(id)
        );
    }

    @GetMapping
    @Operation(
            summary = "List contract analyses",
            description = """
                    Returns a paginated list of AI-generated contract
                    analyses, ordered by creation date descending by default.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Analyses successfully retrieved"
    )
    public ResponseEntity<Page<ContractAnalysisResponse>> findAll(
            @ParameterObject
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                analysisService.findAll(pageable)
        );
    }

    @GetMapping("/contract/{contractId}")
    @Operation(
            summary = "Find analyses by contract",
            description = """
                    Returns the paginated analysis history
                    associated with a specific contract.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Contract analyses successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid contract UUID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<Page<ContractAnalysisResponse>> findByContract(
            @Parameter(
                    description = "Unique contract identifier",
                    example = "8db95474-0bf7-407a-af32-8554793e5fa6"
            )
            @PathVariable UUID contractId,

            @ParameterObject
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                analysisService.findByContract(contractId, pageable)
        );
    }

    @GetMapping("/contract/{contractId}/latest")
    @Operation(
            summary = "Find latest analysis by contract",
            description = """
                    Retrieves the most recent AI-generated
                    analysis associated with a contract.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Latest analysis successfully retrieved"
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
                    description = "No analysis found for the specified contract",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<ContractAnalysisResponse> findLatestByContract(
            @Parameter(
                    description = "Unique contract identifier",
                    example = "8db95474-0bf7-407a-af32-8554793e5fa6"
            )
            @PathVariable UUID contractId
    ) {

        return ResponseEntity.ok(
                analysisService.findLatestByContract(contractId)
        );
    }

    @GetMapping("/risk/{riskLevel}")
    @Operation(
            summary = "Find analyses by risk level",
            description = """
                    Returns a paginated list of analyses filtered
                    by their AI-generated risk classification.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Analyses successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid risk level",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<Page<ContractAnalysisResponse>> findByRiskLevel(
            @Parameter(
                    description = "Risk classification: LOW, MEDIUM or HIGH",
                    example = "HIGH"
            )
            @PathVariable RiskLevel riskLevel,

            @ParameterObject
            @PageableDefault(size = 10)
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                analysisService.findByRiskLevel(riskLevel, pageable)
        );
    }

    @GetMapping("/company/{companyId}/risk/{riskLevel}")
    @Operation(
            summary = "Find analyses by company and risk level",
            description = """
                    Retrieves contract analyses associated with a
                    specific company and risk classification.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Analyses successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid company UUID or risk level",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<List<ContractAnalysisResponse>> findByCompanyAndRiskLevel(
            @Parameter(
                    description = "Unique company identifier",
                    example = "5c9aa5c8-143c-4634-983a-6feca0ed384e"
            )
            @PathVariable UUID companyId,

            @Parameter(
                    description = "Risk classification: LOW, MEDIUM or HIGH",
                    example = "HIGH"
            )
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
    @Operation(
            summary = "Count analyses by risk level",
            description = """
                    Returns the total number of persisted analyses
                    associated with the specified risk classification.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Analysis count successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Missing or invalid risk level",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<Long> countByRiskLevel(
            @Parameter(
                    description = "Risk classification: LOW, MEDIUM or HIGH",
                    example = "HIGH"
            )
            @RequestParam RiskLevel riskLevel
    ) {

        return ResponseEntity.ok(
                analysisService.countByRiskLevel(riskLevel)
        );
    }

    @GetMapping("/contract/{contractId}/count")
    @Operation(
            summary = "Count analyses by contract",
            description = """
                    Returns the total number of AI-generated
                    analyses associated with a specific contract.
                    Returns zero when no analyses are found.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Analysis count successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid contract UUID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<Long> countByContract(
            @Parameter(
                    description = "Unique contract identifier",
                    example = "8db95474-0bf7-407a-af32-8554793e5fa6"
            )
            @PathVariable UUID contractId
    ) {

        return ResponseEntity.ok(
                analysisService.countByContract(contractId)
        );
    }

    @GetMapping("/contract/{contractId}/exists")
    @Operation(
            summary = "Check if contract analyses exist",
            description = """
                    Returns true when at least one analysis exists
                    for the specified contract, otherwise false.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Analysis existence successfully verified"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid contract UUID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<Boolean> existsByContract(
            @Parameter(
                    description = "Unique contract identifier",
                    example = "8db95474-0bf7-407a-af32-8554793e5fa6"
            )
            @PathVariable UUID contractId
    ) {

        return ResponseEntity.ok(
                analysisService.existsByContract(contractId)
        );
    }
}