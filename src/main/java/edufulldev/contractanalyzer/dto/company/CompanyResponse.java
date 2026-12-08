package edufulldev.contractanalyzer.dto.company;

import java.time.Instant;
import java.util.UUID;

public record CompanyResponse(

        UUID id,
        String name,
        String document,
        String email,
        Instant createdAt
) {
}
