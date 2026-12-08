package edufulldev.contractanalyzer.dto.contract;

import edufulldev.contractanalyzer.domain.enums.ContractStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ContractResponse(

        UUID id,
        UUID companyId,
        String companyName,
        String title,
        String description,
        String content,
        BigDecimal contractValue,
        LocalDate startDate,
        LocalDate endDate,
        ContractStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
