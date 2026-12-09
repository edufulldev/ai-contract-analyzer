package edufulldev.contractanalyzer.dto.ia;

import edufulldev.contractanalyzer.domain.enums.RiskLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AiContractAnalysisResponse(

        @NotBlank
        String summary,

        @NotNull
        RiskLevel riskLevel,

        @NotBlank
        String identifiedRisks,

        @NotBlank
        String recommendations
) {
}
