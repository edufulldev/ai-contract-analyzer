package edufulldev.contractanalyzer.dto.contract;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContractRequest(

        @NotNull(message = "Company ID is required")
        UUID companyId,

        @NotBlank(message = "Title is required")
        @Size(max = 200)
        String title,

        @Size(max = 500)
        String description,

        @NotBlank(message = "Contract content is required")
        String content,

        @NotNull(message = "Contract value is required")
        @DecimalMin(value = "0.00")
        @Digits(integer = 17, fraction = 2)
        BigDecimal contractValue,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate

) {
}
