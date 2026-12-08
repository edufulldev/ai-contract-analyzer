package edufulldev.contractanalyzer.dto.report;

import java.time.Instant;

public record ExpirationResultResponse(
        Integer processedContracts,
        Instant processedAt
) {
}
