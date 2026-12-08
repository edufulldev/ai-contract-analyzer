package edufulldev.contractanalyzer.dto.analysis;

import edufulldev.contractanalyzer.domain.enums.RiskLevel;

import java.time.Instant;
import java.util.UUID;

public record ContractAnalysisResponse(

        UUID id,
        UUID contractId,
        String summary,
        RiskLevel riskLevel,
        String identifiedRisks,
        String recommendations,
        String modelName,
        Instant createdAt
) {
}
